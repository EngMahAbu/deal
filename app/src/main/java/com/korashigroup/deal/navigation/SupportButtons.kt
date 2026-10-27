package com.korashigroup.deal.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.util.SupportContacts

/**
 * The two floating buttons over every tab, after the iOS app: WhatsApp chat at the start, support call at the end.
 * App chrome rather than a screen, so it opens WhatsApp and the dialer directly instead of through a ViewModel.
 */
@Composable
fun SupportButtons(modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    var showCallDialog by rememberSaveable { mutableStateOf(false) }

    Row(modifier.fillMaxWidth().padding(DealSpacing.lg)) {
        FloatingRoundButton(
            icon = DealIcons.MessageCircle,
            description = stringResource(R.string.support_whatsapp),
            onClick = { uriHandler.openUri(SupportContacts.WHATSAPP_URL) }
        )
        Spacer(Modifier.weight(1f))
        FloatingRoundButton(
            icon = DealIcons.Headphones,
            description = stringResource(R.string.support_call),
            onClick = { showCallDialog = true }
        )
    }

    if (showCallDialog) {
        SupportCallDialog(
            onCall = {
                showCallDialog = false
                uriHandler.openUri(SupportContacts.HOTLINE_DIAL_URI)
            },
            onDismiss = { showCallDialog = false }
        )
    }
}

@Composable
private fun FloatingRoundButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    val colors = DealTheme.colors
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = colors.brand,
        contentColor = colors.onBrand,
        border = BorderStroke(DealSize.border, colors.surface),
        shadowElevation = DealSize.floatingElevation,
        modifier = Modifier.size(DealSize.floatingButton)
    ) {
        Icon(
            icon,
            contentDescription = description,
            modifier = Modifier.padding(DealSpacing.md).size(DealSize.iconLarge)
        )
    }
}

/** Placeholder layout until the iOS dialog's screenshot arrives: hotline, opening hours and a call button. */
@Composable
private fun SupportCallDialog(onCall: () -> Unit, onDismiss: () -> Unit) {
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
private fun SupportButtonsPreview() {
    DealPreviewSurface { SupportButtons() }
}

@DealPreviews
@Composable
private fun SupportCallDialogPreview() {
    DealPreviewSurface { SupportCallDialog(onCall = {}, onDismiss = {}) }
}
