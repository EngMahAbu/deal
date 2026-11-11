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

private val HeaderCardHeight = 224.dp
private val RowHeight = 52.dp
private val LabelColumnWidth = 140.dp
private val UnitColumnWidth = 220.dp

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

/**
 * Horizontal comparison table matching the website's `Q5` component:
 * - Pinned start column for specifications and row labels.
 * - Horizontally scrolling unit columns with unit header cards and matching data cells.
 */
@Composable
internal fun MarketCompareTable(
    units: List<UnitListing>,
    rows: List<ComparisonRow>,
    onUnitClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val scrollState = rememberScrollState()
    val shape = RoundedCornerShape(DealRadius.xl)
    val totalHeight = HeaderCardHeight + (RowHeight + 1.dp) * rows.size

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(1.dp, colors.line), shape)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // Pinned start column (Specifications header + row labels)
            Column(
                modifier = Modifier
                    .width(LabelColumnWidth)
                    .background(colors.paper)
            ) {
                // Header cell (align at bottom)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(HeaderCardHeight)
                        .padding(DealSpacing.md),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.comparisons_specifications),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.inkSoft,
                            maxLines = 1
                        )
                        Text(
                            text = stringResource(R.string.comparisons_units_count, units.size),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted
                        )
                    }
                }
                HorizontalDivider(color = colors.line)

                // Row labels
                rows.forEachIndexed { index, row ->
                    val isEven = index % 2 == 0
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(RowHeight)
                            .background(
                                if (isEven) colors.surface else colors.paper.copy(alpha = 0.5f)
                            )
                            .padding(horizontal = DealSpacing.md),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = stringResource(row.label),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.inkSoft,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (index < rows.lastIndex) {
                        HorizontalDivider(color = colors.line)
                    }
                }
            }

            // Vertical divider between pinned column and unit columns
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(totalHeight)
                    .background(colors.line)
            )

            // Horizontally scrolling unit columns
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(scrollState)
            ) {
                units.forEachIndexed { colIndex, unit ->
                    Column(modifier = Modifier.width(UnitColumnWidth)) {
                        // Unit card header
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(HeaderCardHeight)
                                .padding(DealSpacing.sm)
                        ) {
                            MarketUnitCard(
                                number = colIndex + 1,
                                unit = unit,
                                onClick = { onUnitClick(unit.id) }
                            )
                        }
                        HorizontalDivider(color = colors.line)

                        // Data cells for this unit
                        rows.forEachIndexed { rowIndex, row ->
                            val bestIdx = row.score?.let { score ->
                                bestIndex(units.map(score), row.higherIsBetter)
                            }
                            val isBest = bestIdx != null && bestIdx == colIndex
                            val isEven = rowIndex % 2 == 0

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(RowHeight)
                                    .background(
                                        when {
                                            isBest -> Color(0xFFECFDF5)
                                            isEven -> colors.surface
                                            else -> colors.paper.copy(alpha = 0.5f)
                                        }
                                    )
                                    .padding(horizontal = DealSpacing.md),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Box(modifier = Modifier.weight(1f, fill = false)) {
                                        MarketCellContent(row = row, unit = unit, isBest = isBest)
                                    }
                                    if (isBest) {
                                        Spacer(Modifier.width(DealSpacing.xs))
                                        BestBadge()
                                    }
                                }
                            }
                            if (rowIndex < rows.lastIndex) {
                                HorizontalDivider(
                                    color = if (isBest) Color(0x3310B981) else colors.line
                                )
                            }
                        }
                    }

                    // Vertical divider between unit columns
                    if (colIndex < units.lastIndex) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(totalHeight)
                                .background(colors.line)
                        )
                    }
                }
            }
        }
    }
}

/** Header card for a unit in the comparison table. */
@Composable
private fun MarketUnitCard(
    number: Int,
    unit: UnitListing,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val language = appLanguage()
    val cardShape = RoundedCornerShape(DealRadius.xl)
    val displayCode = unit.verification.code?.takeIf { it.isNotBlank() } ?: unit.publicCode

    Column(
        modifier = modifier
            .fillMaxSize()
            .clip(cardShape)
            .background(colors.surface)
            .border(BorderStroke(1.dp, colors.line), cardShape)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
        ) {
            AsyncImage(
                model = unit.images.firstOrNull(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.brandSoft)
            )
            // Circle number badge in navy
            Box(
                modifier = Modifier
                    .padding(6.dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(colors.brand),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = number.toString(),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBrand
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = displayCode,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = colors.muted,
                maxLines = 1
            )
            Text(
                text = unit.compound.get(language),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = DealIcons.Building,
                    contentDescription = null,
                    tint = colors.muted,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = unit.developer.get(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSoft,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 4.dp),
                color = colors.line.copy(alpha = 0.6f)
            )
            // Solid orange button "View Unit"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .clip(RoundedCornerShape(DealRadius.lg))
                    .background(colors.accent)
                    .clickable(role = Role.Button, onClick = onClick),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = DealIcons.Eye,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.comparisons_view_unit),
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/** Data cell content formatted according to the row type. */
@Composable
private fun MarketCellContent(row: ComparisonRow, unit: UnitListing, isBest: Boolean) {
    val colors = DealTheme.colors
    val language = appLanguage()
    when (row.type) {
        ComparisonRowType.CashNow -> {
            Text(
                text = stringResource(R.string.comparisons_money, formatNumber(unit.cashRequired)),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = colors.brand,
                maxLines = 1
            )
        }

        ComparisonRowType.Saving -> {
            Text(
                text = stringResource(
                    R.string.comparisons_saving_value,
                    formatNumber(unit.savings),
                    formatNumber(unit.savingsPercent)
                ),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF047857),
                maxLines = 1
            )
        }

        ComparisonRowType.ContractVerified -> {
            BooleanCell(value = unit.verification.verifiedContract)
        }

        ComparisonRowType.NoLatePenalties -> {
            BooleanCell(value = !unit.terms.hasLatePenalties)
        }

        ComparisonRowType.MonthlyInstallment -> {
            TextCell(
                text = stringResource(
                    R.string.comparisons_money,
                    formatNumber(unit.monthlyInstallment)
                ),
                isBest = isBest
            )
        }

        ComparisonRowType.RemainingDeveloper -> {
            TextCell(
                text = stringResource(
                    R.string.comparisons_money,
                    formatNumber(unit.price.remaining)
                ),
                isBest = isBest
            )
        }

        ComparisonRowType.ContractPrice -> {
            TextCell(
                text = stringResource(
                    R.string.comparisons_money,
                    formatNumber(unit.price.originalContract)
                ),
                isBest = isBest
            )
        }

        ComparisonRowType.PricePerM2 -> {
            TextCell(
                text = stringResource(R.string.comparisons_money, formatNumber(unit.pricePerM2)),
                isBest = isBest
            )
        }

        ComparisonRowType.Area -> {
            TextCell(
                text = stringResource(
                    R.string.unit_card_area,
                    formatNumber(unit.specs.areaM2.roundToLong())
                ),
                isBest = isBest
            )
        }

        ComparisonRowType.Rooms -> {
            TextCell(
                text = stringResource(
                    R.string.comparisons_rooms_value,
                    countOrDash(unit.specs.bedrooms),
                    countOrDash(unit.specs.bathrooms)
                ),
                isBest = isBest
            )
        }

        ComparisonRowType.Delivery -> {
            TextCell(
                text = deliveryYear(unit),
                isBest = isBest,
                fontWeight = FontWeight.Bold
            )
        }

        ComparisonRowType.Finishing -> {
            TextCell(
                text = unit.specs.finishing.get(language),
                isBest = isBest
            )
        }

        ComparisonRowType.TransferFeePolicy -> {
            TextCell(
                text = unit.terms.transferFeePolicy.get(language),
                isBest = isBest,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun TextCell(
    text: String,
    isBest: Boolean,
    fontWeight: FontWeight = if (isBest) FontWeight.Bold else FontWeight.SemiBold
) {
    val colors = DealTheme.colors
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = fontWeight,
        color = if (isBest) Color(0xFF065F46) else colors.ink,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun BooleanCell(value: Boolean) {
    val colors = DealTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (value) {
            Icon(
                imageVector = DealIcons.Check,
                contentDescription = null,
                tint = Color(0xFF059669),
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = stringResource(R.string.comparisons_yes),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF059669)
            )
        } else {
            Icon(
                imageVector = DealIcons.Minus,
                contentDescription = null,
                tint = colors.muted,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = stringResource(R.string.comparisons_no),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Normal,
                color = colors.muted
            )
        }
    }
}

@Composable
private fun BestBadge() {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(DealRadius.pill))
            .background(Color(0x3310B981))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(
            imageVector = DealIcons.Check,
            contentDescription = null,
            tint = Color(0xFF059669),
            modifier = Modifier.size(11.dp)
        )
        Text(
            text = stringResource(R.string.comparisons_best),
            color = Color(0xFF047857),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 10.sp
        )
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
            MarketCompareTable(
                units = units,
                rows = comparisonRows(),
                onUnitClick = {}
            )
            BrowseCard(onBrowse = {})
        }
    }
}
