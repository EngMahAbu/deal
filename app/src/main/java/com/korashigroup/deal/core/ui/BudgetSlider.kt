package com.korashigroup.deal.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme

// Alpha of a switched-off budget slider (iOS filter sheet greys it out).
private const val DISABLED_ALPHA = 0.45f

/**
 * A labelled amount slider (optional icon, label, "2.5M EGP"), iOS style. Used by Home's budget picker, the Buy
 * filter sheet and the Sell cancellation calculator. Values snap to [step] within [range].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetSlider(
    icon: ImageVector?,
    label: String,
    value: Long,
    range: LongRange,
    step: Long,
    onChange: (Long) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = DealTheme.colors
    Column(
        modifier.alpha(if (enabled) 1f else DISABLED_ALPHA),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
        ) {
            if (icon != null) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = colors.ink,
                    modifier = Modifier.size(DealSize.iconMedium)
                )
            }
            Text(
                label,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.ink,
                modifier = Modifier.weight(1f)
            )
            Text(
                compactAmount(value),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
            Text(
                stringResource(R.string.currency_egp),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
        }
        val sliderColors = SliderDefaults.colors(
            thumbColor = colors.surface,
            activeTrackColor = colors.brand,
            inactiveTrackColor = colors.line
        )
        // iOS-style slider: one continuous track and a round white thumb (no Material gap or stop dot).
        Slider(
            value = value.toFloat(),
            onValueChange = { raw -> onChange(snap(raw, range, step)) },
            enabled = enabled,
            valueRange = range.first.toFloat()..range.last.toFloat(),
            colors = sliderColors,
            thumb = {
                Box(
                    Modifier
                        .size(DealSize.iconLarge + DealSpacing.xxs)
                        .shadow(DealSpacing.xxs, CircleShape)
                        .background(colors.surface, CircleShape)
                )
            },
            track = { sliderState ->
                SliderDefaults.Track(
                    sliderState = sliderState,
                    colors = sliderColors,
                    drawStopIndicator = null,
                    thumbTrackGapSize = 0.dp,
                    modifier = Modifier.height(DealSpacing.xs)
                )
            }
        )
    }
}

// Rounds a slider position to the website's step (50K for cash, 1K for monthly).
private fun snap(raw: Float, range: LongRange, step: Long): Long =
    (Math.round((raw - range.first) / step) * step + range.first).coerceIn(range)
