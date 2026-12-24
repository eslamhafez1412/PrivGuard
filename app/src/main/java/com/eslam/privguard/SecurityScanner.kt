package com.eslam.privguard

import android.Manifest
import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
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
    val lastTimeUsed: Long = 0L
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
    val mismatchKind: String? = null
)


fun scanInstalledApps(context: Context): List<AppSecurityReport> {
    val pm = context.packageManager
    val packages = pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
    val reportList = mutableListOf<AppSecurityReport>()

    // قائمة الصلاحيات الحساسة للمراقبة
    val sensitiveList = listOf(
        Manifest.permission.CAMERA,
        Manifest.permission.RECORD_AUDIO,
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.READ_CONTACTS,
        Manifest.permission.READ_SMS,
        Manifest.permission.READ_EXTERNAL_STORAGE
    )

    for (pkg in packages) {
        val appInfo = pkg.applicationInfo ?: continue
        // تجاهل تطبيقات النظام لتقليل الضوضاء
        val isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
        if (isSystemApp) continue

        val appName = appInfo.loadLabel(pm).toString()
        val requestedPermissions = pkg.requestedPermissions ?: emptyArray()
        val requestedFlags = pkg.requestedPermissionsFlags ?: IntArray(requestedPermissions.size)

        // تصفية الصلاحيات الحساسة الممنوحة فعلياً للتطبيق
        val grantedSensitive = requestedPermissions.filterIndexed { index, perm ->
            val isGranted = index < requestedFlags.size &&
                (requestedFlags[index] and PackageInfo.REQUESTED_PERMISSION_GRANTED) != 0
            isGranted && sensitiveList.contains(perm)
        }

        // حساب درجة الخطورة المبدئية
        val score = calculateRiskScore(grantedSensitive)

        if (grantedSensitive.isNotEmpty()) {
            reportList.add(AppSecurityReport(appName, pkg.packageName, grantedSensitive, score))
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
            Manifest.permission.CAMERA -> 20
            Manifest.permission.ACCESS_FINE_LOCATION -> 20
            Manifest.permission.READ_CONTACTS -> 15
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

    for (app in scannedApps) {
        val lastUsed = lastUsedMap[app.packageName] ?: 0L

        // حساب عدد الأيام منذ آخر استخدام (إذا كان 0 فهذا يعني لم يُستخدم منذ أكثر من 90 يوماً)
        val daysUnused = if (lastUsed == 0L) {
            90L
        } else {
            TimeUnit.MILLISECONDS.toDays(currentTime - lastUsed)
        }

        // اعتبار التطبيق مهجوراً إذا مر عليه 30 يوماً فأكثر
        if (daysUnused >= 30) {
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
            val daysUnused = when {
                !usageGranted -> 0L
                lastUsed == 0L -> 90L
                else -> TimeUnit.MILLISECONDS.toDays(now - lastUsed)
            }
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
                mismatchKind = mismatch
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

        val sensitiveList = listOf(
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.READ_SMS,
            Manifest.permission.READ_EXTERNAL_STORAGE
        )
        val requestedSensitive = (pkg.requestedPermissions ?: emptyArray())
            .filter { sensitiveList.contains(it) }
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
            mismatchKind = mismatch
        )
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
