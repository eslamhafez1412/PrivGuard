package com.eslam.privguard.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eslam.privguard.R

@Composable
fun ProminentDisclosureDialog(
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    onSwitchLanguage: () -> Unit = {}
) {
    AlertDialog(
        onDismissRequest = { /* منع الإغلاق العشوائي لضمان القراءة */ },
        containerColor = PrivGuardColors.Card,
        titleContentColor = PrivGuardColors.Text,
        textContentColor = PrivGuardColors.Muted,
        title = {
            Column {
                PrivGuardLogo(size = 56.dp)
                Spacer(modifier = Modifier.height(12.dp))
                Text(stringResource(R.string.disclosure_title), fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column {
                Text(
                    stringResource(R.string.disclosure_body1),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    stringResource(R.string.disclosure_body2),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = PrivGuardColors.CyanBright
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    stringResource(R.string.disclosure_body3),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onAccept,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrivGuardColors.Cyan,
                    contentColor = PrivGuardColors.OnCyan
                )
            ) {
                Text(stringResource(R.string.disclosure_accept), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onSwitchLanguage) {
                Text(stringResource(R.string.language_switch), color = PrivGuardColors.Cyan)
            }
            TextButton(onClick = onDecline) {
                Text(stringResource(R.string.disclosure_decline), color = PrivGuardColors.Muted)
            }
        }
    )
}
