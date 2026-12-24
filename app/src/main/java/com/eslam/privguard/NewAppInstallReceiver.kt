package com.eslam.privguard

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.eslam.privguard.data.AppDatabase
import com.eslam.privguard.data.AuditedAppEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * مستقبل الخلفية لمراقبة التطبيقات المثبتة حديثاً:
 * يفحص أي تطبيق جديد فور تثبيته، يحفظه في Room مع isNewAlert = true،
 * ويرسل إشعارًا تحذيريًا إن كان يملك صلاحيات حساسة ممنوحة.
 */
class NewAppInstallReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_PACKAGE_ADDED) return
        // تجاهل تحديثات التطبيقات الموجودة أصلاً
        if (intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)) return
        val packageName = intent.data?.schemeSpecificPart ?: return
        if (packageName == context.packageName) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val result = SecurityScanner(context).auditSinglePackage(packageName)
                if (result != null) {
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
                    notifyHighRiskInstall(context, result)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun notifyHighRiskInstall(baseContext: Context, result: AppAuditResult) {
        val context = AppLanguage.wrap(baseContext)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val channelId = "privguard_alerts"
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                context.getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notif_channel_desc)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            result.packageName.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val separator = if (AppLanguage.current(baseContext) == "ar") "، " else ", "
        val permLabels = result.permissionCodes.joinToString(separator) { code ->
            context.getString(
                when (code) {
                    Manifest.permission.CAMERA -> R.string.perm_camera
                    Manifest.permission.RECORD_AUDIO -> R.string.perm_mic
                    Manifest.permission.ACCESS_FINE_LOCATION -> R.string.perm_location
                    Manifest.permission.READ_CONTACTS -> R.string.perm_contacts
                    Manifest.permission.READ_SMS -> R.string.perm_sms
                    else -> R.string.perm_storage
                }
            )
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(context.getString(R.string.notif_title, result.appName))
            .setContentText(
                context.getString(R.string.notif_text, result.riskScore, permLabels)
            )
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    context.getString(R.string.notif_big, result.appName, permLabels)
                )
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context)
            .notify(result.packageName.hashCode(), notification)
    }
}
