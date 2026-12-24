package com.eslam.privguard.ui

import android.Manifest
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eslam.privguard.AppAuditResult
import com.eslam.privguard.UsageState
import com.eslam.privguard.R

private fun riskColor(score: Int): Color = when {
    score >= 70 -> PrivGuardColors.Danger
    score >= 40 -> PrivGuardColors.Warning
    else -> PrivGuardColors.Green
}

@Composable
private fun riskLabel(score: Int): String = stringResource(
    when {
        score >= 70 -> R.string.risk_high
        score >= 40 -> R.string.risk_medium
        else -> R.string.risk_low
    }
)

/** اسم الصلاحية مترجم حسب لغة التطبيق. */
@Composable
fun permissionLabel(code: String): String = stringResource(
    when (code) {
        Manifest.permission.CAMERA -> R.string.perm_camera
        Manifest.permission.RECORD_AUDIO -> R.string.perm_mic
        Manifest.permission.ACCESS_FINE_LOCATION -> R.string.perm_location
        Manifest.permission.READ_CONTACTS -> R.string.perm_contacts
        Manifest.permission.READ_SMS -> R.string.perm_sms
        Manifest.permission.READ_EXTERNAL_STORAGE -> R.string.perm_storage
        else -> R.string.perm_storage
    }
)

@Composable
private fun permissionExplanation(code: String): String? {
    val res = when (code) {
        Manifest.permission.CAMERA -> R.string.perm_expl_camera
        Manifest.permission.RECORD_AUDIO -> R.string.perm_expl_mic
        Manifest.permission.ACCESS_FINE_LOCATION -> R.string.perm_expl_location
        Manifest.permission.READ_CONTACTS -> R.string.perm_expl_contacts
        Manifest.permission.READ_SMS -> R.string.perm_expl_sms
        Manifest.permission.READ_EXTERNAL_STORAGE -> R.string.perm_expl_storage
        else -> return null
    }
    return stringResource(res)
}

@Composable
private fun mismatchText(kind: String): String = stringResource(
    when (kind) {
        "game" -> R.string.mismatch_game
        "media" -> R.string.mismatch_media
        else -> R.string.mismatch_maps
    }
)

private fun drawableToBitmap(drawable: Drawable, sizePx: Int = 96): Bitmap {
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bitmap
}

/** بطاقة تطبيق واحد في قائمة المخاطر، مع تفاصيل قابلة للفتح وزر إلغاء مباشر. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppRiskCard(
    app: AppAuditResult,
    onRevokeClick: () -> Unit,
    onDismissAlert: () -> Unit = {}
) {
    val context = LocalContext.current
    var expanded by remember(app.packageName) { mutableStateOf(false) }
    val iconBitmap = remember(app.packageName) {
        try {
            drawableToBitmap(context.packageManager.getApplicationIcon(app.packageName)).asImageBitmap()
        } catch (e: Exception) {
            null
        }
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = PrivGuardColors.Card),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (iconBitmap != null) {
                    Image(
                        bitmap = iconBitmap,
                        contentDescription = app.appName,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.size(12.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            app.appName,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = PrivGuardColors.Text
                        )
                        if (app.isNewAlert) {
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                stringResource(R.string.badge_new),
                                color = PrivGuardColors.OnCyan,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier
                                    .background(PrivGuardColors.Cyan, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        app.packageName,
                        style = MaterialTheme.typography.bodySmall,
                        color = PrivGuardColors.Muted
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "${app.riskScore}",
                        fontWeight = FontWeight.ExtraBold,
                        color = riskColor(app.riskScore),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        riskLabel(app.riskScore),
                        style = MaterialTheme.typography.labelSmall,
                        color = riskColor(app.riskScore)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                app.permissionCodes.forEach { code ->
                    AssistChip(
                        onClick = { expanded = true },
                        label = { Text(permissionLabel(code), color = PrivGuardColors.CyanBright) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = PrivGuardColors.Surface
                        ),
                        border = AssistChipDefaults.assistChipBorder(
                            enabled = true,
                            borderColor = PrivGuardColors.Outline
                        )
                    )
                }
            }

            if (app.usageState == UsageState.ABANDONED) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    stringResource(R.string.abandoned_line, app.daysUnused),
                    color = PrivGuardColors.Warning,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (app.usageState == UsageState.UNKNOWN) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    stringResource(R.string.usage_unknown_line),
                    color = PrivGuardColors.Muted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            app.mismatchKind?.let { kind ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    mismatchText(kind),
                    color = PrivGuardColors.Danger,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(10.dp))
                app.permissionCodes.forEach { code ->
                    permissionExplanation(code)?.let { explanation ->
                        Text(
                            explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = PrivGuardColors.Muted
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onRevokeClick,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrivGuardColors.Cyan,
                            contentColor = PrivGuardColors.OnCyan
                        )
                    ) {
                        Text(stringResource(R.string.revoke_btn), fontWeight = FontWeight.Bold)
                    }
                    if (app.isNewAlert) {
                        TextButton(onClick = onDismissAlert) {
                            Text(stringResource(R.string.reviewed_btn), color = PrivGuardColors.Green)
                        }
                    }
                }
            }
        }
    }
}
