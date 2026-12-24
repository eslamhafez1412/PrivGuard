package com.eslam.privguard.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eslam.privguard.AuditIndex
import com.eslam.privguard.R

@Composable
fun SecuritySummaryHeader(
    auditIndex: AuditIndex,
    highRiskCount: Int,
    abandonedCount: Int
) {
    val overallSafetyScore = auditIndex.score
    val animatedProgress by animateFloatAsState(
        targetValue = overallSafetyScore / 100f,
        animationSpec = tween(durationMillis = 1000),
        label = "SafetyScoreAnimation"
    )

    // ألوان الهوية: أخضر أمان، كهرماني تحذير، أحمر خطر
    val scoreColor = when {
        overallSafetyScore >= 80 -> PrivGuardColors.Green
        overallSafetyScore >= 50 -> PrivGuardColors.Warning
        else -> PrivGuardColors.Danger
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PrivGuardColors.Card),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(90.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = PrivGuardColors.Outline.copy(alpha = 0.45f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = scoreColor,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$overallSafetyScore%", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = scoreColor)
                    Text(
                        stringResource(R.string.safety_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = PrivGuardColors.Muted
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(R.string.privacy_summary),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = PrivGuardColors.Text
                )

                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    StatBadge(count = highRiskCount, label = stringResource(R.string.stat_high_risk), color = PrivGuardColors.Danger)
                    StatBadge(count = abandonedCount, label = stringResource(R.string.stat_abandoned), color = PrivGuardColors.Warning)
                }

                // نطاق الفحص الحقيقي بصدق: تطبيقات المستخدم فقط، لا أمان هاتف شامل
                Text(
                    stringResource(
                        R.string.audit_scope_line,
                        auditIndex.scannedCount,
                        auditIndex.completenessPercent
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = PrivGuardColors.Muted
                )
            }
        }
    }
}

@Composable
fun StatBadge(count: Int, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(count.toString(), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = color)
        Text(label, style = MaterialTheme.typography.bodySmall, color = PrivGuardColors.Muted)
    }
}
