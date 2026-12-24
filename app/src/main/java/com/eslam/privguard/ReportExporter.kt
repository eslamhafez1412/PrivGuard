package com.eslam.privguard

import android.Manifest
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** مولّد ومشارك تقارير الفحص النصية عبر FileProvider، بلغة التطبيق المختارة. */
object ReportExporter {

    private fun permissionLabel(context: Context, code: String): String =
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

    fun buildReportText(context: Context, results: List<AppAuditResult>): String {
        val ctx = AppLanguage.wrap(context)
        val date = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        val highRisk = results.count { it.riskScore >= 70 }
        val abandoned = results.count { it.daysUnused >= 30 }
        val overallSafety = if (results.isEmpty()) 100 else {
            (100 - results.map { it.riskScore }.average().toInt()).coerceIn(10, 100)
        }
        val separator = if (AppLanguage.current(context) == "ar") "، " else ", "
        val sb = StringBuilder()
        sb.appendLine(ctx.getString(R.string.report_title))
        sb.appendLine(ctx.getString(R.string.report_date, date))
        sb.appendLine(ctx.getString(R.string.report_local))
        sb.appendLine()
        sb.appendLine(ctx.getString(R.string.report_safety, overallSafety))
        sb.appendLine(ctx.getString(R.string.report_high, highRisk))
        sb.appendLine(ctx.getString(R.string.report_abandoned, abandoned))
        sb.appendLine(ctx.getString(R.string.report_total, results.size))
        sb.appendLine()
        sb.appendLine(ctx.getString(R.string.report_details))
        results.forEachIndexed { index, app ->
            sb.appendLine()
            sb.appendLine("${index + 1}. ${app.appName} (${app.packageName})")
            sb.appendLine(ctx.getString(R.string.report_risk, app.riskScore))
            sb.appendLine(
                ctx.getString(
                    R.string.report_perms,
                    app.permissionCodes.joinToString(separator) { permissionLabel(ctx, it) }
                )
            )
            if (app.daysUnused >= 30) {
                sb.appendLine(ctx.getString(R.string.report_abandoned_line, app.daysUnused))
            }
            app.mismatchKind?.let { kind ->
                val res = when (kind) {
                    "game" -> R.string.mismatch_game
                    "media" -> R.string.mismatch_media
                    else -> R.string.mismatch_maps
                }
                sb.appendLine("   " + ctx.getString(res))
            }
            if (app.isNewAlert) {
                sb.appendLine(ctx.getString(R.string.report_new_alert))
            }
        }
        sb.appendLine()
        sb.appendLine(ctx.getString(R.string.report_footer))
        sb.appendLine(ctx.getString(R.string.developer_line))
        return sb.toString()
    }

    fun exportAndShareReport(context: Context, results: List<AppAuditResult>) {
        val ctx = AppLanguage.wrap(context)
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val reportFile = File(reportsDir, "privguard-report.txt")
        reportFile.writeText(buildReportText(context, results), Charsets.UTF_8)

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            reportFile
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, ctx.getString(R.string.report_subject))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(shareIntent, ctx.getString(R.string.report_chooser))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}
