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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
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
import com.korashigroup.deal.core.model.cashRequired
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.util.formatNumber
import com.korashigroup.deal.feature.comparisons.ui.CellTone
import com.korashigroup.deal.feature.comparisons.ui.ComparisonCategory
import com.korashigroup.deal.feature.comparisons.ui.ComparisonRow
import com.korashigroup.deal.feature.comparisons.ui.bestIndex
import com.korashigroup.deal.feature.comparisons.ui.comparisonRows

private const val THUMBNAIL_RATIO = 1.7f

@Composable
internal fun CompareTable(
    units: List<UnitListing>,
    onRemoveUnit: (String) -> Unit,
    onReplaceUnit: (String) -> Unit,
    onOpenUnit: (String) -> Unit,
    onAddUnitClick: () -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val rows = comparisonRows()
    val verticalScroll = rememberScrollState()

    val bestMap = remember(units, rows) {
        rows.mapIndexed { index, row ->
            index to row.score?.let { score -> bestIndex(units.map(score), row.higherIsBetter) }
        }.toMap()
    }

    val categories = remember {
        listOf(
            ComparisonCategory.Financials,
            ComparisonCategory.Specs,
            ComparisonCategory.Verification
        )
    }

    val rowsByCategory = remember(rows) {
        rows.mapIndexed { index, row -> index to row }
            .groupBy { (_, row) -> row.category }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(verticalScroll)
            .padding(bottom = DealSpacing.xxl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        CompareHeaderSection(
            unitsCount = units.size,
            maxUnits = CompareRepository.MAX_COMPARE_UNITS,
            onAddUnit = onAddUnitClick,
            onClearAll = onClearAll
        )

        HorizontalDivider(color = colors.line)

        ComparedUnitsOverview(
            units = units,
            onRemoveUnit = onRemoveUnit,
            onReplaceUnit = onReplaceUnit,
            onOpenUnit = onOpenUnit,
            onAddUnitClick = onAddUnitClick
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DealSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            categories.forEach { category ->
                val categoryRows = rowsByCategory[category].orEmpty()
                if (categoryRows.isNotEmpty()) {
                    CategorySpecCard(
                        category = category,
                        rows = categoryRows,
                        units = units,
                        bestMap = bestMap
                    )
                }
            }
        }
    }
}

@Composable
private fun ComparedUnitsOverview(
    units: List<UnitListing>,
    onRemoveUnit: (String) -> Unit,
    onReplaceUnit: (String) -> Unit,
    onOpenUnit: (String) -> Unit,
    onAddUnitClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(horizontal = DealSpacing.lg),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        units.forEachIndexed { index, unit ->
            ComparedUnitCard(
                number = index + 1,
                unit = unit,
                onRemove = { onRemoveUnit(unit.id) },
                onReplace = { onReplaceUnit(unit.id) },
                onOpen = { onOpenUnit(unit.id) }
            )
        }

        if (units.size < CompareRepository.MAX_COMPARE_UNITS) {
            AddUnitSlotCard(onClick = onAddUnitClick)
        }
    }
}

@Composable
private fun ComparedUnitCard(
    number: Int,
    unit: UnitListing,
    onRemove: () -> Unit,
    onReplace: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val language = appLanguage()

    Surface(
        modifier = modifier.width(190.dp),
        shape = RoundedCornerShape(DealRadius.lg),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.line)
    ) {
        Column(
            modifier = Modifier.padding(DealSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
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
                            text = number.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.onBrand
                        )
                    }
                }

                // The website's two round buttons on the photo: replace this unit, then remove it.
                Row(
                    modifier = Modifier
                        .padding(DealSpacing.xs)
                        .align(Alignment.TopEnd),
                    horizontalArrangement = Arrangement.spacedBy(DealSpacing.xxs)
                ) {
                    PhotoButton(
                        icon = DealIcons.RefreshCw,
                        label = stringResource(R.string.compare_replace_unit),
                        iconSize = 14.dp,
                        onClick = onReplace
                    )
                    PhotoButton(
                        icon = DealIcons.Close,
                        label = stringResource(R.string.compare_remove_unit),
                        iconSize = DealSize.iconSmall,
                        onClick = onRemove
                    )
                }
            }

            Text(
                text = unit.compound.get(language),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            val displayCode = unit.verification.code?.takeIf { it.isNotBlank() } ?: unit.publicCode
            Text(
                text = displayCode,
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkSoft,
                maxLines = 1
            )

            Text(
                text = stringResource(R.string.comparisons_money, formatNumber(unit.cashRequired)),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = colors.brand
            )

            Surface(
                onClick = onOpen,
                shape = RoundedCornerShape(DealRadius.md),
                color = colors.brand,
                contentColor = colors.onBrand,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier.padding(vertical = DealSpacing.xs),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.compare_view_unit),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/** The website's photo buttons (`w-8 h-8 rounded-full bg-surface/95 text-ink-soft shadow-sm`). */
@Composable
private fun PhotoButton(icon: ImageVector, label: String, iconSize: Dp, onClick: () -> Unit) {
    val colors = DealTheme.colors
    Box(
        modifier = Modifier
            .size(32.dp)
            .shadow(elevation = 1.dp, shape = CircleShape)
            .clip(CircleShape)
            .background(colors.surface.copy(alpha = 0.95f))
            .clickable(role = Role.Button, onClickLabel = label, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = colors.inkSoft,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
private fun AddUnitSlotCard(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors

    Surface(
        onClick = onClick,
        modifier = modifier
            .width(160.dp)
            .height(230.dp),
        shape = RoundedCornerShape(DealRadius.lg),
        color = colors.brandSoft.copy(alpha = 0.25f),
        border = BorderStroke(1.dp, colors.brandSoft)
    ) {
        Column(
            modifier = Modifier.padding(DealSpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(colors.brandSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    DealIcons.Plus,
                    contentDescription = stringResource(R.string.compare_add_unit_slot),
                    tint = colors.brand,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.height(DealSpacing.sm))
            Text(
                text = stringResource(R.string.compare_add_unit_slot),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colors.brand,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CategorySpecCard(
    category: ComparisonCategory,
    rows: List<Pair<Int, ComparisonRow>>,
    units: List<UnitListing>,
    bestMap: Map<Int, Int?>,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val language = appLanguage()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(DealRadius.xl),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.line)
    ) {
        Column(
            modifier = Modifier.padding(DealSpacing.md),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(DealRadius.md))
                        .background(colors.brand.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        category.icon(),
                        contentDescription = null,
                        tint = colors.brand,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = stringResource(category.titleRes),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.ink
                )
            }

            HorizontalDivider(color = colors.line)

            rows.forEachIndexed { idx, (rowIndex, row) ->
                if (idx > 0) {
                    HorizontalDivider(color = colors.line.copy(alpha = 0.5f))
                }
                SpecMetricBlock(
                    row = row,
                    rowIndex = rowIndex,
                    units = units,
                    bestUnitIndex = bestMap[rowIndex],
                    language = language
                )
            }
        }
    }
}

@Composable
private fun SpecMetricBlock(
    row: ComparisonRow,
    rowIndex: Int,
    units: List<UnitListing>,
    bestUnitIndex: Int?,
    language: String,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
        ) {
            Icon(
                row.icon,
                contentDescription = null,
                tint = colors.inkSoft,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = stringResource(row.label),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs)
        ) {
            units.forEachIndexed { unitIndex, unit ->
                val isBest = (bestUnitIndex == unitIndex)

                val backgroundColor = if (isBest) {
                    colors.success.copy(alpha = 0.08f)
                } else {
                    colors.paper
                }

                val borderColor = if (isBest) {
                    colors.success.copy(alpha = 0.35f)
                } else {
                    colors.line
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(DealRadius.md))
                        .background(backgroundColor)
                        .border(BorderStroke(1.dp, borderColor), RoundedCornerShape(DealRadius.md))
                        .padding(horizontal = DealSpacing.sm, vertical = DealSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isBest) colors.success else colors.brandSoft,
                            modifier = Modifier.size(18.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = (unitIndex + 1).toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isBest) colors.onBrand else colors.brand
                                )
                            }
                        }

                        Text(
                            text = unit.compound.get(language),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (isBest) FontWeight.Bold else FontWeight.Medium,
                            color = if (isBest) colors.success else colors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
                    ) {
                        val cell = row.cell(unit)
                        val cellColor = when {
                            isBest -> colors.success
                            cell.tone == CellTone.Brand -> colors.brand
                            cell.tone == CellTone.Success -> colors.success
                            cell.tone == CellTone.Muted -> colors.muted
                            else -> colors.ink
                        }
                        cell.icon?.let {
                            Icon(
                                it,
                                contentDescription = null,
                                tint = cellColor,
                                modifier = Modifier.size(DealSize.iconSmall)
                            )
                        }
                        Text(
                            text = cell.text,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (cell.tone == CellTone.Muted && !isBest) {
                                FontWeight.Normal
                            } else {
                                FontWeight.Bold
                            },
                            color = cellColor
                        )

                        if (isBest) {
                            Surface(
                                shape = RoundedCornerShape(DealRadius.sm),
                                color = colors.success,
                                contentColor = colors.onBrand
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        horizontal = 4.dp,
                                        vertical = 2.dp
                                    ),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        DealIcons.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.home_compare_best_short),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun CompareHeaderSection(
    unitsCount: Int,
    maxUnits: Int,
    onAddUnit: () -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.md),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(DealRadius.lg))
                    .background(colors.brand.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    DealIcons.Scale,
                    contentDescription = null,
                    tint = colors.brand,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(R.string.compare_header_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.ink
                )
                Text(
                    text = stringResource(R.string.compare_header_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSoft
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (unitsCount < maxUnits) {
                Surface(
                    onClick = onAddUnit,
                    shape = RoundedCornerShape(DealRadius.md),
                    color = colors.brand,
                    contentColor = colors.onBrand
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = DealSpacing.md,
                            vertical = DealSpacing.sm
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
                    ) {
                        Icon(
                            DealIcons.Plus,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.compare_add_unit_action),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Surface(
                onClick = onClearAll,
                shape = RoundedCornerShape(DealRadius.md),
                color = colors.accent,
                contentColor = colors.onBrand
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = DealSpacing.md,
                        vertical = DealSpacing.sm
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.compare_clear_all),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
