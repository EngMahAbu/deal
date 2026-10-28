package com.korashigroup.deal.core.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.util.SupportContacts

/**
 * Hotline, opening hours and a call button, shared by the floating support button and the drawer's Contact.
 * Placeholder layout until the iOS dialog's screenshot arrives.
 */
@Composable
fun SupportCallDialog(onCall: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(DealIcons.Phone, contentDescription = null) },
        title = { Text(stringResource(R.string.support_dialog_title)) },
        text = {
            Text(
                stringResource(R.string.support_dialog_body, SupportContacts.HOTLINE),
                style = MaterialTheme.typography.bodyLarge
            )
        },
        confirmButton = {
            TextButton(onClick = onCall) { Text(stringResource(R.string.support_dialog_call)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
        containerColor = DealTheme.colors.surface
    )
}

@DealPreviews
@Composable
private fun SupportCallDialogPreview() {
    DealPreviewSurface { SupportCallDialog(onCall = {}, onDismiss = {}) }
}
