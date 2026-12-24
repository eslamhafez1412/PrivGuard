package com.eslam.privguard

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.eslam.privguard.data.AlertDiagnostics

/**
 * إشعار التطبيق الجديد، مشترك بين مستقبل الخلفية والمسار الاحتياطي
 * عند فتح التطبيق. النص يفصل المطلوبة عن الممنوحة فعليًا.
 */
object InstallNotifier {

    fun notifyNewInstall(baseContext: Context, result: AppAuditResult) {
        val context = AppLanguage.wrap(baseContext)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            AlertDiagnostics.record(baseContext, "notify blocked: POST_NOTIFICATIONS not granted: ${result.packageName}")
            return
        }
        if (!NotificationManagerCompat.from(baseContext).areNotificationsEnabled()) {
            AlertDiagnostics.record(baseContext, "notify blocked: notifications disabled in system: ${result.packageName}")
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
        fun labels(codes: List<String>): String = codes.joinToString(separator) { code ->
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
        // فصل صريح: المطلوبة في المانيفست عن الممنوحة فعليًا بعد
        val requestedLabels = labels(result.requestedPermissionCodes)
        val grantedLabels = if (result.grantedPermissionCodes.isEmpty()) {
            context.getString(R.string.notif_none_granted)
        } else {
            labels(result.grantedPermissionCodes)
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(context.getString(R.string.notif_title, result.appName))
            .setContentText(
                context.getString(
                    R.string.notif_text, result.riskScore, requestedLabels, grantedLabels
                )
            )
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    context.getString(
                        R.string.notif_big, result.appName, requestedLabels, grantedLabels
                    )
                )
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context)
            .notify(result.packageName.hashCode(), notification)
        AlertDiagnostics.record(baseContext, "notification sent: ${result.packageName}")
    }

    /** إشعار تجريبي فوري للتحقق من القناة وإعدادات النظام على الجهاز. */
    fun notifyTest(baseContext: Context) {
        notifyNewInstall(
            baseContext,
            AppAuditResult(
                appName = "PrivGuard test",
                packageName = baseContext.packageName + ".test",
                dangerousPermissions = listOf(Manifest.permission.CAMERA),
                permissionCodes = listOf(Manifest.permission.CAMERA),
                riskScore = 20,
                daysUnused = 0L,
                isNewAlert = true,
                requestedPermissionCodes = listOf(Manifest.permission.CAMERA),
                grantedPermissionCodes = emptyList()
            )
        )
    }
}
