package com.korashigroup.deal.feature.comparisons.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import coil3.compose.AsyncImage
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.model.cashRequired
import com.korashigroup.deal.core.model.monthlyInstallment
import com.korashigroup.deal.core.model.savings
import com.korashigroup.deal.core.model.savingsPercent
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.ui.compactAmount
import com.korashigroup.deal.core.ui.unit.previewUnit
import com.korashigroup.deal.core.ui.unit.previewUnitPlain
import com.korashigroup.deal.core.util.formatNumber
import com.korashigroup.deal.feature.comparisons.domain.bestIndex
import kotlin.math.roundToLong

/** The comparison points grouped into a few cards, in the table's original row order. */
private enum class ComparisonGroup(
    @StringRes val title: Int,
    @StringRes val note: Int?,
    val types: List<ComparisonRowType>
) {
    Money(
        R.string.comparisons_group_money,
        R.string.comparisons_group_money_note,
        listOf(
            ComparisonRowType.CashNow,
            ComparisonRowType.MonthlyInstallment,
            ComparisonRowType.RemainingDeveloper,
            ComparisonRowType.ContractPrice,
            ComparisonRowType.PricePerM2,
            ComparisonRowType.Saving
        )
    ),
    Space(
        R.string.comparisons_group_space,
        null,
        listOf(ComparisonRowType.Area, ComparisonRowType.Rooms)
    ),
    Delivery(
        R.string.comparisons_group_delivery,
        null,
        listOf(ComparisonRowType.Delivery, ComparisonRowType.Finishing)
    ),
    Guarantees(
        R.string.comparisons_group_guarantees,
        null,
        listOf(
            ComparisonRowType.ContractVerified,
            ComparisonRowType.NoLatePenalties,
            ComparisonRowType.TransferFeePolicy
        )
    )
}

@Composable
private fun ComparisonGroup.icon(): ImageVector = when (this) {
    ComparisonGroup.Money -> DealIcons.Wallet
    ComparisonGroup.Space -> DealIcons.Ruler
    ComparisonGroup.Delivery -> DealIcons.Key
    ComparisonGroup.Guarantees -> DealIcons.ShieldCheck
}

/**
 * The market comparison as cards: a strip naming the numbered units, then one card per group of points
 * where each point shows one cell per unit and the best cell is highlighted.
 */
@Composable
internal fun MarketCompareCards(
    units: List<UnitListing>,
    rows: List<ComparisonRow>,
    onUnitClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val byType = rows.associateBy { it.type }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
        UnitStrip(units, onUnitClick)
        ComparisonGroup.entries.forEach { group ->
            GroupCard(group, group.types.mapNotNull { byType[it] }, units)
        }
    }
}

/** One tile per unit, numbered as in the cards below; tapping a tile opens the unit. */
@Composable
private fun UnitStrip(units: List<UnitListing>, onUnitClick: (String) -> Unit) {
    val colors = DealTheme.colors
    val language = appLanguage()
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        units.forEachIndexed { index, unit ->
            val shape = RoundedCornerShape(DealRadius.xl)
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(shape)
                    .background(colors.surface)
                    .border(BorderStroke(DealSize.border, colors.line), shape)
                    .clickable(role = Role.Button) { onUnitClick(unit.id) }
                    .padding(DealSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs)
            ) {
                Box(Modifier.fillMaxWidth().height(StripImageHeight)) {
                    AsyncImage(
                        model = unit.images.firstOrNull(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(DealRadius.lg))
                            .background(colors.brandSoft)
                    )
                    UnitNumber(index + 1, BadgeSize, Modifier.padding(DealSpacing.xxs))
                }
                Text(
                    unit.compound.get(language),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DealSpacing.xxs)
                ) {
                    Icon(
                        DealIcons.Eye,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(DealSize.iconSmall)
                    )
                    Text(
                        stringResource(R.string.comparisons_view_short),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.accent
                    )
                }
            }
        }
    }
}

@Composable
private fun GroupCard(group: ComparisonGroup, rows: List<ComparisonRow>, units: List<UnitListing>) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xxl)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
            .padding(DealSpacing.md),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
        ) {
            Icon(
                group.icon(),
                contentDescription = null,
                tint = colors.brand,
                modifier = Modifier
                    .size(GroupIconSize)
                    .clip(CircleShape)
                    .background(colors.brandSoft)
                    .padding(DealSpacing.xs)
            )
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(group.title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.brandInk
                )
                group.note?.let {
                    Text(
                        stringResource(it),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )
                }
            }
        }
        rows.forEach { PointGrid(it, units) }
    }
}

/** One comparison point: its label and one cell per unit, the best one tinted green. */
@Composable
private fun PointGrid(row: ComparisonRow, units: List<UnitListing>) {
    val colors = DealTheme.colors
    val best = row.score?.let { score -> bestIndex(units.map(score), row.higherIsBetter) }
    Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs)) {
        Text(
            stringResource(row.label),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = colors.inkSoft
        )
        Row(
            Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.xxs)
        ) {
            units.forEachIndexed { index, unit ->
                val isBest = index == best
                val shape = RoundedCornerShape(DealRadius.lg)
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(shape)
                        .background(if (isBest) colors.successSoft else colors.paper)
                        .then(
                            if (isBest) {
                                Modifier.border(
                                    BorderStroke(DealSize.border * 2, colors.success),
                                    shape
                                )
                            } else {
                                Modifier
                            }
                        )
                        .padding(DealSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(DealSpacing.xxxs)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DealSpacing.xxs)
                    ) {
                        UnitNumber(index + 1, SmallBadgeSize)
                        if (isBest) {
                            Icon(
                                DealIcons.Check,
                                contentDescription = stringResource(R.string.comparisons_best),
                                tint = colors.success,
                                modifier = Modifier.size(DealSize.iconSmall)
                            )
                        }
                    }
                    CellValue(row.type, unit)
                }
            }
        }
    }
}

/** A cell's value, kept short enough for four cells side by side. */
@Composable
private fun CellValue(type: ComparisonRowType, unit: UnitListing) {
    val colors = DealTheme.colors
    val language = appLanguage()
    val yes = R.string.comparisons_yes
    val no = R.string.comparisons_no
    val text = when (type) {
        ComparisonRowType.CashNow -> compactAmount(unit.cashRequired)

        ComparisonRowType.MonthlyInstallment -> compactAmount(unit.monthlyInstallment)

        ComparisonRowType.RemainingDeveloper -> compactAmount(unit.price.remaining)

        ComparisonRowType.ContractPrice -> compactAmount(unit.price.originalContract)

        ComparisonRowType.PricePerM2 -> compactAmount(unit.pricePerM2)

        ComparisonRowType.Saving -> stringResource(
            R.string.comparisons_saving_compact,
            compactAmount(unit.savings),
            formatNumber(unit.savingsPercent)
        )

        ComparisonRowType.Area -> stringResource(
            R.string.unit_card_area,
            formatNumber(unit.specs.areaM2.roundToLong())
        )

        ComparisonRowType.Rooms -> stringResource(
            R.string.comparisons_rooms_value,
            countOrDash(unit.specs.bedrooms),
            countOrDash(unit.specs.bathrooms)
        )

        ComparisonRowType.Delivery -> deliveryYear(unit)

        ComparisonRowType.Finishing -> unit.specs.finishing.get(language)

        ComparisonRowType.ContractVerified ->
            stringResource(if (unit.verification.verifiedContract) yes else no)

        ComparisonRowType.NoLatePenalties ->
            stringResource(if (unit.terms.hasLatePenalties) no else yes)

        ComparisonRowType.TransferFeePolicy -> unit.terms.transferFeePolicy.get(language)
    }
    val negative =
        (type == ComparisonRowType.ContractVerified && !unit.verification.verifiedContract) ||
            (type == ComparisonRowType.NoLatePenalties && unit.terms.hasLatePenalties)
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = if (negative) colors.muted else colors.ink,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun UnitNumber(number: Int, size: Dp, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Box(
        modifier.size(size).clip(CircleShape).background(colors.brand),
        contentAlignment = Alignment.Center
    ) {
        Text(
            formatNumber(number),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = colors.onBrand
        )
    }
}

private val StripImageHeight = DealSpacing.giant + DealSpacing.sm
private val BadgeSize = DealSize.iconMedium
private val SmallBadgeSize = DealSize.iconSmall + DealSpacing.xxxs
private val GroupIconSize = DealSize.iconLarge + DealSpacing.sm

@DealPreviews
@Composable
private fun MarketCompareCardsPreview() {
    DealPreviewSurface {
        MarketCompareCards(
            units = listOf(previewUnit, previewUnitPlain),
            rows = comparisonRows(),
            onUnitClick = {}
        )
    }
}
