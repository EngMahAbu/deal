package com.korashigroup.deal.feature.comparisons.ui.custom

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.korashigroup.deal.R
import com.korashigroup.deal.core.data.compare.CompareRepository
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.feature.comparisons.domain.bestIndex
import com.korashigroup.deal.feature.comparisons.ui.ComparisonRow
import com.korashigroup.deal.feature.comparisons.ui.comparisonRows

private val LabelColumnWidth = 115.dp
private val UnitColumnWidth = 175.dp
private val HeaderHeight = 224.dp
private val MetricRowHeight = 64.dp
private const val THUMBNAIL_RATIO = 1.7f

@Composable
internal fun CompareTable(
    units: List<UnitListing>,
    onRemoveUnit: (String) -> Unit,
    onOpenUnit: (String) -> Unit,
    onAddUnitClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val rows = comparisonRows()
    val verticalScroll = rememberScrollState()
    val horizontalScroll = rememberScrollState()

    // Precalculate best indices for each row
    val bestMap = rows.mapIndexed { index, row ->
        index to row.score?.let { score -> bestIndex(units.map(score), row.higherIsBetter) }
    }.toMap()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(verticalScroll)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = DealSpacing.sm)
        ) {
            // Pinned label column
            Column(
                modifier = Modifier
                    .width(LabelColumnWidth)
                    .background(colors.surface)
            ) {
                // Header space for labels column
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(HeaderHeight)
                        .padding(horizontal = DealSpacing.sm, vertical = DealSpacing.md),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Text(
                        stringResource(R.string.compare_specs_header),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.inkSoft
                    )
                }
                HorizontalDivider(color = colors.lineStrong)

                // Metric label cells
                rows.forEach { row ->
                    LabelCell(row)
                    HorizontalDivider(color = colors.line)
                }
            }

            // Horizontally scrollable unit columns
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(horizontalScroll)
            ) {
                units.forEachIndexed { unitIndex, unit ->
                    UnitColumn(
                        number = unitIndex + 1,
                        unit = unit,
                        rows = rows,
                        unitIndex = unitIndex,
                        bestMap = bestMap,
                        onRemove = { onRemoveUnit(unit.id) },
                        onOpen = { onOpenUnit(unit.id) }
                    )
                }

                if (units.size < CompareRepository.MAX_COMPARE_UNITS) {
                    AddUnitSlotColumn(onClick = onAddUnitClick)
                }
            }
        }
    }
}

@Composable
private fun LabelCell(row: ComparisonRow, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(MetricRowHeight)
            .padding(horizontal = DealSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        Icon(
            row.icon,
            contentDescription = null,
            tint = colors.inkSoft,
            modifier = Modifier.size(DealSize.iconSmall)
        )
        Text(
            stringResource(row.label),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = colors.inkSoft,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun UnitColumn(
    number: Int,
    unit: UnitListing,
    rows: List<ComparisonRow>,
    unitIndex: Int,
    bestMap: Map<Int, Int?>,
    onRemove: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val language = appLanguage()

    Column(
        modifier = modifier
            .width(UnitColumnWidth)
            .border(BorderStroke(DealSize.border, colors.line))
            .background(colors.paper)
    ) {
        // Unit Header Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(HeaderHeight)
                .background(colors.surface)
                .padding(DealSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                AsyncImage(
                    model = unit.images.firstOrNull(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(THUMBNAIL_RATIO)
                        .clip(RoundedCornerShape(DealRadius.md))
                        .background(colors.brandSoft)
                )

                // Number circle badge
                Surface(
                    shape = CircleShape,
                    color = colors.brand,
                    modifier = Modifier
                        .padding(DealSpacing.xs)
                        .size(24.dp)
                        .align(Alignment.TopStart)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            number.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.onBrand
                        )
                    }
                }

                // Remove X button
                Surface(
                    onClick = onRemove,
                    shape = CircleShape,
                    color = colors.brandInk.copy(alpha = 0.6f),
                    contentColor = colors.onBrand,
                    modifier = Modifier
                        .padding(DealSpacing.xs)
                        .size(24.dp)
                        .align(Alignment.TopEnd)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            DealIcons.Close,
                            contentDescription = stringResource(R.string.compare_remove_unit),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Text(
                unit.compound.get(language),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                unit.developer.get(language),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(DealRadius.sm))
                    .clickable(role = Role.Button, onClick = onOpen)
                    .padding(vertical = DealSpacing.xxs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
            ) {
                Text(
                    stringResource(R.string.comparisons_view_unit),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.brand
                )
                Icon(
                    DealIcons.ArrowForward,
                    contentDescription = null,
                    tint = colors.brand,
                    modifier = Modifier.size(DealSize.iconSmall)
                )
            }
        }

        HorizontalDivider(color = colors.lineStrong)

        // Metric cells
        rows.forEachIndexed { rowIndex, row ->
            val isBest = bestMap[rowIndex] == unitIndex
            UnitValueCell(
                value = row.value(unit),
                isBest = isBest
            )
            HorizontalDivider(color = colors.line)
        }
    }
}

@Composable
private fun UnitValueCell(value: String, isBest: Boolean, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(MetricRowHeight)
            .padding(horizontal = DealSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isBest) FontWeight.Bold else FontWeight.Normal,
            color = if (isBest) colors.success else colors.ink,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (isBest) {
            Surface(
                shape = RoundedCornerShape(DealRadius.pill),
                color = colors.successSoft,
                contentColor = colors.success
            ) {
                Text(
                    stringResource(R.string.comparisons_best),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = DealSpacing.xs, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun AddUnitSlotColumn(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Column(
        modifier = modifier
            .width(UnitColumnWidth)
            .height(HeaderHeight)
            .padding(DealSpacing.sm)
            .clip(RoundedCornerShape(DealRadius.lg))
            .border(
                BorderStroke(DealSize.border, colors.brandSoft),
                RoundedCornerShape(DealRadius.lg)
            )
            .background(colors.brandSoft.copy(alpha = 0.3f))
            .clickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            DealIcons.PlusCircle,
            contentDescription = stringResource(R.string.compare_add_unit_slot),
            tint = colors.brand,
            modifier = Modifier.size(DealSize.iconLarge)
        )
        Spacer(Modifier.height(DealSpacing.sm))
        Text(
            stringResource(R.string.compare_add_unit_slot),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = colors.brand,
            textAlign = TextAlign.Center
        )
        Text(
            stringResource(R.string.compare_max_reached),
            style = MaterialTheme.typography.bodySmall,
            color = colors.muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = DealSpacing.xs)
        )
    }
}
