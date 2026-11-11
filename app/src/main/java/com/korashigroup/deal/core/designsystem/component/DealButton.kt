package com.korashigroup.deal.core.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealMotion
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme

enum class DealButtonVariant { Primary, Accent, Ghost, Danger }

/** Button from doc 02 section 1: 56dp tall, 12dp corners, bold 17sp label, scales to 0.98 while pressed. */
@Composable
fun DealButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: DealButtonVariant = DealButtonVariant.Primary,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = DealSpacing.xxl)
) {
    val colors = DealTheme.colors
    val (container, content) = when (variant) {
        DealButtonVariant.Primary -> colors.brand to colors.onBrand
        DealButtonVariant.Accent -> colors.accent to colors.onBrand
        DealButtonVariant.Ghost -> colors.surface to colors.ink
        DealButtonVariant.Danger -> colors.danger to colors.onBrand
    }
    val border = if (variant ==
        DealButtonVariant.Ghost
    ) {
        BorderStroke(DealSize.border, colors.lineStrong)
    } else {
        null
    }
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !loading) DealMotion.BUTTON_PRESS_SCALE else 1f,
        animationSpec = tween(DealMotion.DEFAULT_DURATION_MS, easing = DealMotion.DefaultEasing),
        label = "buttonScale"
    )

    Button(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minHeight = DealSize.buttonHeight)
            .scale(scale)
            .alpha(if (enabled) 1f else DealMotion.DISABLED_ALPHA),
        // Disabled look comes from the alpha above, so the variant keeps its colours (doc 02 section 1.3).
        enabled = enabled && !loading,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = container,
            disabledContentColor = content
        ),
        border = border,
        contentPadding = contentPadding,
        interactionSource = interactionSource
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(DealSize.buttonIconGap),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(DealSize.spinner),
                    color = content,
                    strokeWidth = DealSize.spinnerStroke
                )
            } else if (leadingIcon != null) {
                Icon(
                    leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(DealSize.iconMedium)
                )
            }
            Text(text = text, style = MaterialTheme.typography.labelLarge, maxLines = 1)
            if (trailingIcon != null && !loading) {
                Icon(
                    trailingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(DealSize.iconMedium)
                )
            }
        }
    }
}

@DealPreviews
@Composable
private fun DealButtonPreview() {
    DealPreviewSurface {
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            DealButton(text = "إرسال عرض", onClick = {}, leadingIcon = DealIcons.ArrowBack)
            DealButton(text = "Make an offer", onClick = {}, variant = DealButtonVariant.Accent)
            DealButton(text = "تفاصيل", onClick = {}, variant = DealButtonVariant.Ghost)
            DealButton(text = "Withdraw", onClick = {}, variant = DealButtonVariant.Danger)
            DealButton(text = "Loading", onClick = {}, loading = true)
            DealButton(text = "Disabled", onClick = {}, enabled = false)
        }
    }
}
