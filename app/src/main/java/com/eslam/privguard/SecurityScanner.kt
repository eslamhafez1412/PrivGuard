package com.eslam.privguard

import android.Manifest
import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Process
import android.provider.Settings
import java.util.concurrent.TimeUnit

data class AppSecurityReport(
    val appName: String,
    val packageName: String,
    val dangerousPermissions: List<String>,
    val riskScore: Int, // من 0 إلى 100
    val lastTimeUsed: Long = 0L,
    val firstInstallTime: Long = 0L
)

data class AbandonedAppRisk(
    val appName: String,
    val packageName: String,
    val daysSinceLastUse: Long,
    val dangerousPermissions: List<String>,
    val updatedRiskScore: Int
)

/** نتيجة تدقيق كاملة لتطبيق واحد كما تعرضها الواجهة والتقرير. */
data class AppAuditResult(
    val appName: String,
    val packageName: String,
    /** أسماء عربية مبسطة للصلاحيات الخطرة الممنوحة فعليًا. */
    val dangerousPermissions: List<String>,
    /** أكواد الصلاحيات نفسها (android.permission.*) لحفظ اللقطة واكتشاف التغيير. */
    val permissionCodes: List<String>,
    val riskScore: Int,
    val daysUnused: Long,
    val lastTimeUsed: Long = 0L,
    val isNewAlert: Boolean = false,
    /** نوع تناقض فئة التطبيق مع صلاحياته إن وُجد: game/media/maps، والنص يترجم في الواجهة. */
    val mismatchKind: String? = null,
    /** الصلاحيات الحساسة المطلوبة في المانيفست (ممنوحة أو لا). */
    val requestedPermissionCodes: List<String> = permissionCodes,
    /** الصلاحيات الحساسة الممنوحة فعليًا فقط. */
    val grantedPermissionCodes: List<String> = permissionCodes,
    /** حالة الاستخدام: نشط/مهجور/غير معروف عند غياب سجل الاستخدام. */
    val usageState: UsageState = UsageState.UNKNOWN,
    /** وقت أول تثبيت، لاكتشاف التطبيقات الجديدة عند فتح التطبيق. */
    val firstInstallTime: Long = 0L
)


private val SENSITIVE_PERMISSIONS = listOf(
    Manifest.permission.CAMERA,
    Manifest.permission.RECORD_AUDIO,
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.READ_CONTACTS,
    Manifest.permission.READ_SMS,
    Manifest.permission.READ_CALL_LOG,
    Manifest.permission.READ_EXTERNAL_STORAGE,
    Manifest.permission.READ_MEDIA_IMAGES,
    Manifest.permission.READ_MEDIA_VIDEO,
    Manifest.permission.READ_MEDIA_AUDIO
)

/** ربط كود الصلاحية بمورد اسمها المترجم، مع بديل عام لغير المعروفة. */
fun permissionLabelRes(code: String): Int = when (code) {
    Manifest.permission.CAMERA -> R.string.perm_camera
    Manifest.permission.RECORD_AUDIO -> R.string.perm_mic
    Manifest.permission.ACCESS_FINE_LOCATION -> R.string.perm_location
    Manifest.permission.READ_CONTACTS -> R.string.perm_contacts
    Manifest.permission.READ_SMS -> R.string.perm_sms
    Manifest.permission.READ_CALL_LOG -> R.string.perm_call_log
    Manifest.permission.READ_EXTERNAL_STORAGE -> R.string.perm_storage
    Manifest.permission.READ_MEDIA_IMAGES -> R.string.perm_media_images
    Manifest.permission.READ_MEDIA_VIDEO -> R.string.perm_media_video
    Manifest.permission.READ_MEDIA_AUDIO -> R.string.perm_media_audio
    else -> R.string.perm_other
}

fun scanInstalledApps(context: Context): List<AppSecurityReport> {
    val pm = context.packageManager
    val packages = pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
    val reportList = mutableListOf<AppSecurityReport>()

    // قائمة الصلاحيات الحساسة للمراقبة
    val sensitiveList = SENSITIVE_PERMISSIONS

    for (pkg in packages) {
        val appInfo = pkg.applicationInfo ?: continue
        // تجاهل تطبيقات النظام لتقليل الضوضاء
        val isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
        if (isSystemApp) continue

        val appName = appInfo.loadLabel(pm).toString()
        // فصل المطلوبة عن الممنوحة فعليًا؛ الدرجة من الممنوحة فقط
        val (_, grantedSensitive) = splitRequestedAndGranted(
            pkg.requestedPermissions ?: emptyArray(),
            pkg.requestedPermissionsFlags,
            sensitiveList
        )
        val score = calculateRiskScore(grantedSensitive)

        if (grantedSensitive.isNotEmpty()) {
            reportList.add(
                AppSecurityReport(
                    appName, pkg.packageName, grantedSensitive, score,
                    firstInstallTime = pkg.firstInstallTime
                )
            )
        }
    }
    return reportList.sortedByDescending { it.riskScore }
}

fun calculateRiskScore(permissions: List<String>): Int {
    var score = 0
    for (perm in permissions) {
        score += when (perm) {
            Manifest.permission.READ_SMS -> 35
            Manifest.permission.RECORD_AUDIO -> 25
            Manifest.permission.READ_CALL_LOG -> 25
            Manifest.permission.CAMERA -> 20
            Manifest.permission.ACCESS_FINE_LOCATION -> 20
            Manifest.permission.READ_CONTACTS -> 15
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VIDEO,
            Manifest.permission.READ_MEDIA_AUDIO -> 10
            else -> 10
        }
    }
    return score.coerceAtMost(100)
}

fun openAppSettings(context: Context, packageName: String) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
}

fun hasUsageStatsPermission(context: Context): Boolean {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
    @Suppress("DEPRECATION")
    val mode = appOps.checkOpNoThrow(
        AppOpsManager.OPSTR_GET_USAGE_STATS,
        Process.myUid(),
        context.packageName
    )
    return mode == AppOpsManager.MODE_ALLOWED
}

fun requestUsageStatsPermission(context: Context) {
    val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
}

fun getLastUsedTimestamps(context: Context): Map<String, Long> {
    val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    val endTime = System.currentTimeMillis()
    val startTime = endTime - TimeUnit.DAYS.toMillis(90) // فحص آخر 90 يوماً

    val stats = usageStatsManager.queryUsageStats(
        UsageStatsManager.INTERVAL_DAILY,
        startTime,
        endTime
    )

    val lastUsedMap = mutableMapOf<String, Long>()
    if (stats != null) {
        for (usageStat in stats) {
            if (usageStat.lastTimeUsed > 0) {
                val currentSaved = lastUsedMap[usageStat.packageName] ?: 0L
                if (usageStat.lastTimeUsed > currentSaved) {
                    lastUsedMap[usageStat.packageName] = usageStat.lastTimeUsed
                }
            }
        }
    }
    return lastUsedMap
}

fun findAbandonedRiskyApps(
    context: Context,
    scannedApps: List<AppSecurityReport>
): List<AbandonedAppRisk> {
    val lastUsedMap = getLastUsedTimestamps(context)
    val currentTime = System.currentTimeMillis()
    val abandonedList = mutableListOf<AbandonedAppRisk>()

    val usageGranted = hasUsageStatsPermission(context)
    for (app in scannedApps) {
        val lastUsed = lastUsedMap[app.packageName] ?: 0L
        // بلا سجل استخدام أو تاريخ تثبيت: «غير معروف» لا مهجور جزافًا
        val (state, daysUnused) = classifyUsage(
            lastUsed, app.firstInstallTime, currentTime, usageGranted
        )
        if (state == UsageState.ABANDONED) {
            // رفع درجة الخطورة بمقدار 25 نقطة لأن التطبيق مهجور ويملك صلاحيات
            val boostedScore = (app.riskScore + 25).coerceAtMost(100)

            abandonedList.add(
                AbandonedAppRisk(
                    appName = app.appName,
                    packageName = app.packageName,
                    daysSinceLastUse = daysUnused,
                    dangerousPermissions = app.dangerousPermissions,
                    updatedRiskScore = boostedScore
                )
            )
        }
    }
    return abandonedList.sortedByDescending { it.updatedRiskScore }
}

/**
 * محرك الفحص الأساسي: يدمج فحص الصلاحيات مع سجل الاستخدام وكشف تناقض
 * فئة التطبيق (ApplicationInfo.category) مع صلاحياته الممنوحة.
 */
class SecurityScanner(private val context: Context) {

    fun performFullAudit(): List<AppAuditResult> {
        val scanned = scanInstalledApps(context)
        val usageGranted = hasUsageStatsPermission(context)
        val lastUsedMap = if (usageGranted) getLastUsedTimestamps(context) else emptyMap()
        val abandoned = if (usageGranted) {
            findAbandonedRiskyApps(context, scanned).associateBy { it.packageName }
        } else {
            emptyMap()
        }
        val now = System.currentTimeMillis()
        val pm = context.packageManager

        return scanned.map { app ->
            val lastUsed = lastUsedMap[app.packageName] ?: 0L
            val (usageState, daysUnused) = classifyUsage(
                lastUsed, app.firstInstallTime, now, usageGranted
            )
            val mismatch = detectCategoryMismatch(pm, app.packageName, app.dangerousPermissions)
            var score = abandoned[app.packageName]?.updatedRiskScore ?: app.riskScore
            if (mismatch != null) score = (score + MISMATCH_BONUS).coerceAtMost(100)

            AppAuditResult(
                appName = app.appName,
                packageName = app.packageName,
                // أكواد الصلاحيات نفسها؛ الترجمة تتم في الواجهة حسب لغة التطبيق
                dangerousPermissions = app.dangerousPermissions,
                permissionCodes = app.dangerousPermissions,
                riskScore = score,
                daysUnused = daysUnused,
                lastTimeUsed = lastUsed,
                mismatchKind = mismatch,
                usageState = usageState,
                firstInstallTime = app.firstInstallTime
            )
        }.sortedByDescending { it.riskScore }
    }

    /**
     * فحص تطبيق واحد بعينه (يستخدمه مستقبل التثبيت الجديد).
     * التطبيق الجديد لم تُمنح له الصلاحيات بعد، لذا نفحص الصلاحيات
     * الحساسة التي يطلبها في المانيفست، لا الممنوحة فقط، وإلا لن
     * يظهر أبدًا ولن يصل أي إشعار عند التثبيت.
     */
    fun auditSinglePackage(packageName: String): AppAuditResult? {
        val pm = context.packageManager
        val pkg = try {
            pm.getPackageInfo(packageName, PackageManager.GET_PERMISSIONS)
        } catch (e: PackageManager.NameNotFoundException) {
            return null
        }
        val appInfo = pkg.applicationInfo ?: return null
        if ((appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0) return null

        val sensitiveList = SENSITIVE_PERMISSIONS
        // فصل المطلوبة عن الممنوحة: التطبيق الجديد غالبًا لم يُمنح بعد،
        // والتنبيه يجب أن يقول ذلك صراحة لا أن يدّعي المنح
        val (requestedSensitive, grantedSensitive) = splitRequestedAndGranted(
            pkg.requestedPermissions ?: emptyArray(),
            pkg.requestedPermissionsFlags,
            sensitiveList
        )
        if (requestedSensitive.isEmpty()) return null

        val mismatch = detectCategoryMismatch(pm, packageName, requestedSensitive)
        var score = calculateRiskScore(requestedSensitive)
        if (mismatch != null) score = (score + MISMATCH_BONUS).coerceAtMost(100)

        return AppAuditResult(
            appName = appInfo.loadLabel(pm).toString(),
            packageName = packageName,
            dangerousPermissions = requestedSensitive,
            permissionCodes = requestedSensitive,
            riskScore = score,
            daysUnused = 0L,
            isNewAlert = true,
            mismatchKind = mismatch,
            requestedPermissionCodes = requestedSensitive,
            grantedPermissionCodes = grantedSensitive,
            usageState = UsageState.UNKNOWN,
            firstInstallTime = pkg.firstInstallTime
        )
    }

    /**
     * اكتشاف احتياطي عند الفتح: كل تطبيق غير نظامي ثُبّت بعد خط
     * الأساس ويطلب صلاحية حساسة، ممنوحة أو غير ممنوحة بعد.
     * (الفحص الكامل وحده كان يفوّت غير الممنوحة ثم يتقدم وقت آخر فحص.)
     */
    fun findNewInstallsSince(baseline: Long): List<AppAuditResult> {
        if (baseline <= 0L) return emptyList()
        val pm = context.packageManager
        return pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
            .filter { pkg ->
                val info = pkg.applicationInfo
                info != null &&
                    (info.flags and ApplicationInfo.FLAG_SYSTEM) == 0 &&
                    pkg.packageName != context.packageName &&
                    pkg.firstInstallTime > baseline
            }
            .mapNotNull { auditSinglePackage(it.packageName) }
            .filter {
                shouldAlertNewInstall(it.firstInstallTime, baseline, it.requestedPermissionCodes.size)
            }
    }

    private fun detectCategoryMismatch(
        pm: PackageManager,
        packageName: String,
        grantedPermissions: List<String>
    ): String? {
        val category = try {
            pm.getApplicationInfo(packageName, 0).category
        } catch (e: PackageManager.NameNotFoundException) {
            ApplicationInfo.CATEGORY_UNDEFINED
        }
        val hasSmsOrContacts = grantedPermissions.any {
            it == Manifest.permission.READ_SMS || it == Manifest.permission.READ_CONTACTS
        }
        if (!hasSmsOrContacts) return null
        return when (category) {
            ApplicationInfo.CATEGORY_GAME -> "game"
            ApplicationInfo.CATEGORY_AUDIO, ApplicationInfo.CATEGORY_VIDEO,
            ApplicationInfo.CATEGORY_IMAGE -> "media"
            ApplicationInfo.CATEGORY_MAPS -> "maps"
            else -> null
        }
    }

    companion object {
        /** نقاط إضافية عند اكتشاف تناقض منطقي بين فئة التطبيق وصلاحياته. */
        const val MISMATCH_BONUS = 15
    }
}
