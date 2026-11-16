package com.korashigroup.deal.feature.comparisons.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.model.cashRequired
import com.korashigroup.deal.core.model.monthlyInstallment
import com.korashigroup.deal.core.model.savings
import com.korashigroup.deal.core.model.savingsPercent
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.ui.unit.previewUnit
import com.korashigroup.deal.core.ui.unit.previewUnitPlain
import com.korashigroup.deal.core.util.formatNumber
import com.korashigroup.deal.feature.comparisons.domain.MarketComparison
import com.korashigroup.deal.feature.comparisons.domain.bestIndex
import kotlin.math.roundToLong

/** Single preset filter chip with emoji and title matching the website. */
@Composable
internal fun ComparisonPresetChip(
    comparison: MarketComparison,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xl)
    Row(
        modifier = modifier
            .clip(shape)
            .background(if (selected) colors.brand else colors.surface)
            .then(
                if (!selected) {
                    Modifier.border(BorderStroke(1.dp, colors.line), shape)
                } else {
                    Modifier
                }
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = comparison.emoji,
            fontSize = 14.sp
        )
        Text(
            text = stringResource(comparison.titleRes),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = if (selected) colors.onBrand else colors.ink
        )
    }
}

/** The selected preset summary card with emoji, title, tag, subtitle and "Customize" action. */
@Composable
internal fun ComparisonSummaryCard(
    comparison: MarketComparison,
    onCustomize: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xxl)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(1.dp, colors.line), shape)
            .padding(DealSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
        ) {
            Text(comparison.emoji, fontSize = 20.sp)
            Text(
                text = stringResource(comparison.titleRes),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.ink,
                modifier = Modifier.weight(1f, fill = false)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(DealRadius.pill))
                    .background(colors.brandSoft)
                    .padding(horizontal = 10.dp, vertical = 2.dp)
            ) {
                Text(
                    text = stringResource(comparison.tagRes),
                    color = colors.brand,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Text(
            text = stringResource(comparison.subtitleRes),
            style = MaterialTheme.typography.bodySmall,
            color = colors.inkSoft
        )
        // Solid accent orange button
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(DealRadius.xl))
                .background(colors.accent)
                .clickable(role = Role.Button, onClick = onCustomize)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.comparisons_customize),
                color = Color.White,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/** "Want to compare your own custom selection of units?" with button to open Buy tab. */
@Composable
internal fun BrowseCard(onBrowse: () -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = DealSpacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Text(
            text = stringResource(R.string.comparisons_browse_title),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkSoft,
            textAlign = TextAlign.Center
        )
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(DealRadius.xl))
                .background(colors.brand)
                .clickable(role = Role.Button, onClick = onBrowse)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = DealIcons.Scale,
                contentDescription = null,
                tint = colors.onBrand,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = stringResource(R.string.comparisons_browse_action),
                color = colors.onBrand,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@DealPreviews
@Composable
private fun ComparisonsSectionsPreview() {
    val units = listOf(previewUnit, previewUnitPlain)
    DealPreviewSurface {
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            ComparisonPresetChip(
                comparison = MarketComparison.TopSavings,
                selected = true,
                onClick = {}
            )
            ComparisonSummaryCard(
                comparison = MarketComparison.TopSavings,
                onCustomize = {}
            )
            MarketCompareCards(units = units, rows = comparisonRows(), onUnitClick = {})
            BrowseCard(onBrowse = {})
        }
    }
}
