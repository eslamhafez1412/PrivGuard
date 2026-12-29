package com.eslam.privguard

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log
import com.eslam.privguard.data.AppDatabase
import com.eslam.privguard.data.AuditedAppEntity
import com.eslam.privguard.data.AlertDiagnostics
import com.eslam.privguard.data.ConsentGate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * مستقبل الخلفية لمراقبة التطبيقات المثبتة حديثاً:
 * يفحص أي تطبيق جديد فور تثبيته، يحفظه في Room مع isNewAlert = true،
 * ويرسل إشعارًا يفصل الصلاحيات المطلوبة عن الممنوحة فعليًا.
 * لا يعمل أصلًا قبل موافقة المستخدم (ConsentGate).
 *
 * ملحوظة واقعية: بعض واجهات الشركات (ColorOS مثلًا) قد تحجب البث أو
 * تقتل العملية في الخلفية، لذا يوجد مسار احتياطي عند فتح التطبيق
 * يكتشف ما ثُبّت منذ آخر فحص (AuditRepository).
 */
class NewAppInstallReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // بوابة الموافقة الموحدة أولاً: لا استخراج لاسم الحزمة ولا تسجيل ولا فحص قبل موافقة المستخدم
        if (!ConsentGate.isAccepted(context)) return
        if (intent.action != Intent.ACTION_PACKAGE_ADDED) return
        // تجاهل تحديثات التطبيقات الموجودة أصلاً
        if (intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)) return
        val packageName = intent.data?.schemeSpecificPart?.takeIf { it.isNotBlank() } ?: return
        if (packageName == context.packageName) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // التحقق من وجود الحزمة فعليًا وحداثة تثبيتها قبل أي تسجيل أو فحص أو تنبيه
                val pkg = try {
                    context.packageManager.getPackageInfo(packageName, 0)
                } catch (_: PackageManager.NameNotFoundException) {
                    null
                } ?: return@launch

                if (!isFreshInstallTime(pkg.firstInstallTime, System.currentTimeMillis())) {
                    return@launch
                }

                AlertDiagnostics.record(context, "receiver received: $packageName")
                val result = SecurityScanner(context).auditSinglePackage(packageName)
                if (result == null) {
                    AlertDiagnostics.record(context, "receiver skip audit null (system/no sensitive requested): $packageName")
                } else {
                    AppDatabase.getDatabase(context).auditDao().insertOrUpdate(
                        AuditedAppEntity(
                            packageName = result.packageName,
                            appName = result.appName,
                            riskScore = result.riskScore,
                            permissionsSnapshot = result.permissionCodes.joinToString(", "),
                            lastScannedTime = System.currentTimeMillis(),
                            isNewAlert = true
                        )
                    )
                    if (AlertDiagnostics.markNotifiedIfNew(context, result.packageName, result.firstInstallTime)) {
                        InstallNotifier.notifyNewInstall(context, result)
                    } else {
                        AlertDiagnostics.record(context, "receiver already notified: $packageName")
                    }
                }
            } catch (e: Exception) {
                // لا نبتلع الخطأ بصمت: يُسجَّل، والمسار الاحتياطي عند الفتح يغطي الفقد
                AlertDiagnostics.record(context, "receiver error: $packageName ${e.javaClass.simpleName}: ${e.message}")
                Log.e(TAG, "New install audit failed for $packageName", e)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private const val TAG = "PrivGuardReceiver"
    }
}
