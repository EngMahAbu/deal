package com.korashigroup.deal.feature.comparisons.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.model.cashRequired
import com.korashigroup.deal.core.model.isReadyNow
import com.korashigroup.deal.core.model.monthlyInstallment
import com.korashigroup.deal.core.model.savings
import com.korashigroup.deal.core.model.savingsPercent
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.util.formatNumber
import kotlin.math.roundToLong

/**
 * One card of the comparison: a title and each unit's value. Rows with a [score] mark the unit with the best one
 * (lowest, or highest when [higherIsBetter]); the others are facts only. The rows and rules are the website's.
 */
internal class ComparisonRow(
    @StringRes val label: Int,
    val icon: ImageVector,
    val value: @Composable (UnitListing) -> String,
    val score: ((UnitListing) -> Long)? = null,
    val higherIsBetter: Boolean = false
)

private const val YEAR_LENGTH = 4

@Composable
internal fun comparisonRows(): List<ComparisonRow> = listOf(
    ComparisonRow(
        R.string.comparisons_row_cash,
        DealIcons.Banknote,
        value = { money(it.cashRequired) },
        score = { it.cashRequired }
    ),
    ComparisonRow(
        R.string.comparisons_row_monthly,
        DealIcons.Calendar,
        value = { money(it.monthlyInstallment) },
        score = { it.monthlyInstallment }
    ),
    ComparisonRow(
        R.string.comparisons_row_remaining,
        DealIcons.Landmark,
        value = { money(it.price.remaining) },
        score = { it.price.remaining }
    ),
    ComparisonRow(
        R.string.comparisons_row_contract,
        DealIcons.FileText,
        value = { money(it.price.originalContract) },
        score = { it.price.originalContract }
    ),
    ComparisonRow(
        R.string.comparisons_row_price_per_m2,
        DealIcons.SquareDashed,
        value = { money(it.pricePerM2) },
        score = { it.pricePerM2 }
    ),
    ComparisonRow(
        R.string.comparisons_row_saving,
        DealIcons.ArrowDownRight,
        value = {
            stringResource(
                R.string.comparisons_saving_value,
                formatNumber(it.savings),
                formatNumber(it.savingsPercent)
            )
        },
        score = { it.savings },
        higherIsBetter = true
    ),
    ComparisonRow(
        R.string.comparisons_row_area,
        DealIcons.Ruler,
        value = {
            stringResource(R.string.unit_card_area, formatNumber(it.specs.areaM2.roundToLong()))
        },
        score = { it.specs.areaM2.roundToLong() },
        higherIsBetter = true
    ),
    ComparisonRow(
        R.string.comparisons_row_rooms,
        DealIcons.BedDouble,
        value = {
            stringResource(
                R.string.comparisons_rooms_value,
                countOrDash(it.specs.bedrooms),
                countOrDash(it.specs.bathrooms)
            )
        }
    ),
    ComparisonRow(R.string.comparisons_row_delivery, DealIcons.Key, value = { deliveryYear(it) }),
    ComparisonRow(
        R.string.comparisons_row_finishing,
        DealIcons.Paintbrush,
        value = { it.specs.finishing.get(appLanguage()) }
    ),
    ComparisonRow(
        R.string.comparisons_row_contract_reviewed,
        DealIcons.ShieldCheck,
        value = { yesNo(it.verification.verifiedContract) }
    ),
    ComparisonRow(
        R.string.comparisons_row_no_penalties,
        DealIcons.AlertTriangle,
        value = { yesNo(!it.terms.hasLatePenalties) }
    ),
    ComparisonRow(
        R.string.comparisons_row_transfer_fees,
        DealIcons.ArrowLeftRight,
        value = { it.terms.transferFeePolicy.get(appLanguage()) }
    )
)

/** The website divides by 1 when the area is missing, so the price per m² is then the whole contract price. */
private val UnitListing.pricePerM2: Long
    get() = (price.originalContract / (if (specs.areaM2 > 0) specs.areaM2 else 1.0)).roundToLong()

@Composable
private fun money(amount: Long): String =
    stringResource(R.string.comparisons_money, formatNumber(amount))

@Composable
private fun yesNo(yes: Boolean): String =
    stringResource(if (yes) R.string.comparisons_yes else R.string.comparisons_no)

private fun countOrDash(count: Int): String = if (count > 0) formatNumber(count) else "—"

/** "Ready", or the delivery year (the website's helper `Ts`); the year comes from the date when there is one. */
@Composable
private fun deliveryYear(unit: UnitListing): String = when {
    unit.isReadyNow -> stringResource(R.string.comparisons_ready)
    !unit.delivery.date.isNullOrBlank() -> unit.delivery.date.take(YEAR_LENGTH)
    else -> unit.delivery.status.get(appLanguage()).replace("استلام ", "")
}
