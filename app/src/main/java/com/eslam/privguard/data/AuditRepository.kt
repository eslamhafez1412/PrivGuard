package com.eslam.privguard.data

import android.content.Context
import com.eslam.privguard.AppAuditResult
import com.eslam.privguard.SecurityScanner
import com.eslam.privguard.effectiveAlertBaseline
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * طبقة البيانات: الفحص والحفظ في Room واكتشاف تغيير الصلاحيات.
 * الواجهة وMainActivity لا يلمسان قاعدة البيانات مباشرة.
 */
class AuditRepository(context: Context) {

    private val appContext = context.applicationContext
    private val scanner = SecurityScanner(appContext)
    private val dao = AppDatabase.getDatabase(appContext).auditDao()

    /** نتيجة فحص: القائمة + ما اكتُشف حديث التثبيت منذ آخر فحص. */
    data class ScanOutcome(
        val results: List<AppAuditResult>,
        val newlyInstalled: List<AppAuditResult>
    )

    /**
     * فحص كامل + حفظ لقطة في Room مع إبقاء تنبيه الجديد/المتغير.
     * مسار احتياطي: ما ثُبّت منذ آخر فحص يُعلَّم تنبيهًا جديدًا حتى لو
     * حُجب بث PACKAGE_ADDED في الخلفية، فلا يضيع التنبيه.
     */
    suspend fun scanAndPersist(): ScanOutcome = withContext(Dispatchers.IO) {
        val scanStart = System.currentTimeMillis()
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastScanTime = prefs.getLong(KEY_LAST_SCAN, 0L)
        val ownInstall = try {
            appContext.packageManager.getPackageInfo(appContext.packageName, 0).firstInstallTime
        } catch (e: Exception) { 0L }
        val baseline = effectiveAlertBaseline(lastScanTime, ownInstall)
        // اكتشاف احتياطي مستقل عن الفحص الكامل: يشمل المطلوبة غير الممنوحة
        val newlyInstalled = scanner.findNewInstallsSince(baseline)
        val newPackages = newlyInstalled.map { it.packageName }.toSet()
        val results = scanner.performFullAudit().map { app ->
            val previous = dao.getAppByPackage(app.packageName)
            val snapshot = app.permissionCodes.joinToString(", ")
            val permissionsChanged = previous != null &&
                previous.permissionsSnapshot != snapshot
            val keepAlert = (previous?.isNewAlert == true) || permissionsChanged ||
                app.packageName in newPackages
            dao.insertOrUpdate(
                AuditedAppEntity(
                    packageName = app.packageName,
                    appName = app.appName,
                    riskScore = app.riskScore,
                    permissionsSnapshot = snapshot,
                    lastScannedTime = scanStart,
                    isNewAlert = keepAlert
                )
            )
            app.copy(isNewAlert = keepAlert)
        }
        // حفظ الجديد غير الظاهر في الفحص الكامل (غير ممنوح بعد) كتنبيه
        newlyInstalled.forEach { app ->
            dao.insertOrUpdate(
                AuditedAppEntity(
                    packageName = app.packageName,
                    appName = app.appName,
                    riskScore = app.riskScore,
                    permissionsSnapshot = app.grantedPermissionCodes.joinToString(", "),
                    lastScannedTime = scanStart,
                    isNewAlert = true
                )
            )
        }
        AlertDiagnostics.record(
            appContext,
            "fallback scan: baseline=$baseline new=${newlyInstalled.size} " +
                newlyInstalled.joinToString { it.packageName }
        )
        // وقت آخر فحص = بداية الفحص لا نهايته، فلا يضيع ما ثُبّت أثناءه
        prefs.edit().putLong(KEY_LAST_SCAN, scanStart).apply()
        ScanOutcome(results, newlyInstalled)
    }

    suspend fun dismissAlert(packageName: String) = withContext(Dispatchers.IO) {
        dao.dismissAlert(packageName)
    }

    companion object {
        private const val PREFS_NAME = "audit_prefs"
        private const val KEY_LAST_SCAN = "last_scan_time"
    }
}
