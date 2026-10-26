package com.korashigroup.deal.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme

/** Error state from doc 02 section 12.3: warning icon, title, message and an optional ghost retry button. */
@Composable
fun ErrorState(
    message: String,
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.error_title),
    onRetry: (() -> Unit)? = null
) {
    StateLayout(
        icon = DealIcons.AlertTriangle,
        iconTint = DealTheme.colors.danger,
        title = title,
        subtitle = message,
        modifier = modifier
    ) {
        if (onRetry != null) {
            DealButton(
                text = stringResource(R.string.action_retry),
                onClick = onRetry,
                variant = DealButtonVariant.Ghost
            )
        }
    }
}

/** Empty state from doc 02 section 12.1. */
@Composable
fun EmptyState(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector = DealIcons.Inbox,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    StateLayout(
        icon = icon,
        iconTint = DealTheme.colors.muted,
        title = title,
        subtitle = subtitle,
        modifier = modifier
    ) {
        if (actionLabel != null && onAction != null) {
            DealButton(text = actionLabel, onClick = onAction, variant = DealButtonVariant.Ghost)
        }
    }
}

@Composable
private fun StateLayout(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String?,
    modifier: Modifier = Modifier,
    action: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = DealSpacing.giant, horizontal = DealSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(DealSize.stateIcon)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = DealTheme.colors.ink,
            textAlign = TextAlign.Center
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = DealTheme.colors.muted,
                textAlign = TextAlign.Center
            )
        }
        action()
    }
}

@DealPreviews
@Composable
private fun ErrorStatePreview() {
    DealPreviewSurface {
        ErrorState(message = stringResource(R.string.error_network), onRetry = {})
    }
}

@DealPreviews
@Composable
private fun EmptyStatePreview() {
    DealPreviewSurface {
        EmptyState(title = stringResource(R.string.empty_title), subtitle = "جرّب تغيير الفلاتر")
    }
}
