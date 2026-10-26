package com.korashigroup.deal.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealColors
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme

enum class DealBadgeType { Verified, Hot, Swap, Pending, Rejected, Ready, New, Discount }

private const val BADGE_BORDER_ALPHA = 0.3f

private data class BadgeStyle(val background: Brush, val content: Color, val border: Color?)

private fun DealBadgeType.style(colors: DealColors): BadgeStyle = when (this) {
    DealBadgeType.Verified -> BadgeStyle(
        SolidColor(colors.successSoft),
        colors.success,
        colors.success
    )

    DealBadgeType.Hot -> BadgeStyle(SolidColor(colors.accentSoft), colors.accent, colors.accent)

    DealBadgeType.Swap -> BadgeStyle(SolidColor(colors.infoSoft), colors.info, colors.info)

    DealBadgeType.Pending -> BadgeStyle(
        SolidColor(colors.warningSoft),
        colors.warning,
        colors.warning
    )

    DealBadgeType.Rejected -> BadgeStyle(
        SolidColor(colors.dangerSoft),
        colors.danger,
        colors.danger
    )

    DealBadgeType.Ready -> BadgeStyle(SolidColor(colors.successSoft), colors.success, null)

    DealBadgeType.New -> BadgeStyle(SolidColor(colors.brand), colors.onBrand, null)

    DealBadgeType.Discount -> BadgeStyle(
        background = Brush.horizontalGradient(listOf(colors.accent, colors.accentBright)),
        content = colors.onBrand,
        border = null
    )
}

/** Status pill from doc 02 section 6. */
@Composable
fun DealBadge(
    text: String,
    type: DealBadgeType,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val style = type.style(DealTheme.colors)
    val shape = RoundedCornerShape(DealRadius.pill)
    val borderModifier = style.border?.let {
        Modifier.border(DealSize.border, it.copy(alpha = BADGE_BORDER_ALPHA), shape)
    } ?: Modifier
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = DealSize.badgeHeight)
            .background(style.background, shape)
            .then(borderModifier)
            .padding(horizontal = DealSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.xxs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                icon,
                contentDescription = null,
                tint = style.content,
                modifier = Modifier.size(DealSize.iconSmall)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = style.content,
            maxLines = 1
        )
    }
}

@DealPreviews
@Composable
private fun DealBadgePreview() {
    DealPreviewSurface {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
        ) {
            DealBadgeType.entries.forEach { DealBadge(text = it.name, type = it) }
            DealBadge(text = "موثّق", type = DealBadgeType.Verified)
        }
    }
}
