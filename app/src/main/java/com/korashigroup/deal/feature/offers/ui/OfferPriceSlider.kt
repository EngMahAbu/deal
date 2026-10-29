package com.korashigroup.deal.feature.offers.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme

/**
 * The website's `u0`: the picked amount in large type, how far below asking it is, and a slider that moves through
 * [values] one step at a time (the server's range, so the client never invents a price).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfferPriceSlider(
    values: List<Long>,
    value: Long,
    askingPrice: Long,
    onChange: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val index = values.indexOf(value).coerceAtLeast(0)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                price(value),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = colors.brandInk
            )
            if (askingPrice > value) {
                Text(
                    stringResource(R.string.offers_below_asking, price(askingPrice - value)),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.success
                )
            }
        }
        val sliderColors = SliderDefaults.colors(
            thumbColor = colors.surface,
            activeTrackColor = colors.brand,
            inactiveTrackColor = colors.line
        )
        Slider(
            value = index.toFloat(),
            onValueChange = { onChange(values[it.toInt().coerceIn(values.indices)]) },
            enabled = values.size > 1,
            valueRange = 0f..(values.size - 1).coerceAtLeast(1).toFloat(),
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
        Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            EndLabel(stringResource(R.string.offers_lowest), price(values.first()), TextAlign.Start)
            Text(
                stringResource(R.string.offers_drag),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically)
            )
            EndLabel(stringResource(R.string.offers_closest), price(values.last()), TextAlign.End)
        }
    }
}

@Composable
private fun EndLabel(title: String, amount: String, align: TextAlign) {
    val colors = DealTheme.colors
    Column {
        Text(
            title,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = colors.ink,
            textAlign = align
        )
        Text(
            amount,
            style = MaterialTheme.typography.bodySmall,
            color = colors.muted,
            textAlign = align
        )
    }
}

@DealPreviews
@Composable
private fun OfferPriceSliderPreview() {
    DealPreviewSurface {
        OfferPriceSlider(
            values = listOf(3_900_000, 3_950_000, 4_000_000, 4_050_000, 4_100_000),
            value = 4_000_000,
            askingPrice = 4_300_000,
            onChange = {}
        )
    }
}
