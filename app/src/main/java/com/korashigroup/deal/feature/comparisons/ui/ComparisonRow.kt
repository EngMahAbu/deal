package com.korashigroup.deal.feature.comparisons.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.model.cashRequired
import com.korashigroup.deal.core.model.hasSellerDiscount
import com.korashigroup.deal.core.model.isReadyNow
import com.korashigroup.deal.core.model.monthlyInstallment
import com.korashigroup.deal.core.model.savings
import com.korashigroup.deal.core.model.savingsPercent
import com.korashigroup.deal.core.model.sellerDiscount
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.util.formatNumber
import kotlin.math.roundToLong

enum class ComparisonCategory(
    @StringRes val titleRes: Int,
    val icon: @Composable () -> ImageVector
) {
    Financials(R.string.compare_group_financials, { DealIcons.Banknote }),
    Specs(R.string.compare_group_specs, { DealIcons.Ruler }),
    Verification(R.string.compare_group_verification, { DealIcons.ShieldCheck })
}

/** The website's My Compare rows (its JS `P5`, checked 2026-11-19), in its order. */
enum class ComparisonRowType {
    CashNow,
    MonthlyInstallment,
    RemainingDeveloper,
    ContractPrice,
    PricePerM2,
    Saving,
    OwnerDiscount,
    Negotiable,
    Area,
    Rooms,
    Delivery,
    Finishing,
    ContractVerified,
    NoLatePenalties,
    TransferFeePolicy,
    MaintenanceFee
}

val ComparisonRowType.category: ComparisonCategory
    get() = when (this) {
        ComparisonRowType.CashNow,
        ComparisonRowType.MonthlyInstallment,
        ComparisonRowType.RemainingDeveloper,
        ComparisonRowType.ContractPrice,
        ComparisonRowType.PricePerM2,
        ComparisonRowType.Saving,
        ComparisonRowType.OwnerDiscount,
        ComparisonRowType.Negotiable -> ComparisonCategory.Financials

        ComparisonRowType.Area,
        ComparisonRowType.Rooms,
        ComparisonRowType.Delivery,
        ComparisonRowType.Finishing -> ComparisonCategory.Specs

        ComparisonRowType.ContractVerified,
        ComparisonRowType.NoLatePenalties,
        ComparisonRowType.TransferFeePolicy,
        ComparisonRowType.MaintenanceFee -> ComparisonCategory.Verification
    }

/** How the website colours a cell: navy for cash and the owner's discount, green for savings and "Yes", grey for "No". */
enum class CellTone { Default, Brand, Success, Muted }

/** One cell's text, colour and optional leading icon (the website's check for "Yes", minus for "No"). */
internal data class CompareCell(
    val text: String,
    val tone: CellTone = CellTone.Default,
    val icon: ImageVector? = null
)

/**
 * One row of the comparison table: type, label, icon, cell, optional scoring logic to determine
 * the "Best" cell, and whether higher is better.
 */
internal class ComparisonRow(
    val type: ComparisonRowType,
    @StringRes val label: Int,
    val icon: ImageVector,
    val cell: @Composable (UnitListing) -> CompareCell,
    val score: ((UnitListing) -> Long)? = null,
    val higherIsBetter: Boolean = false
) {
    val category: ComparisonCategory get() = type.category
}

/**
 * Position of the one unit with the best score, for the "Best" pill. Null with fewer than two units or when the
 * best score is shared, as on the website.
 */
fun bestIndex(scores: List<Long>, higherIsBetter: Boolean): Int? {
    if (scores.size < 2) return null
    val best = if (higherIsBetter) scores.max() else scores.min()
    return if (scores.count { it == best } == 1) scores.indexOf(best) else null
}

@Composable
internal fun comparisonRows(): List<ComparisonRow> = listOf(
    ComparisonRow(
        type = ComparisonRowType.CashNow,
        label = R.string.comparisons_row_cash,
        icon = DealIcons.Banknote,
        cell = { CompareCell(money(it.cashRequired), CellTone.Brand) },
        score = { it.cashRequired },
        higherIsBetter = false
    ),
    ComparisonRow(
        type = ComparisonRowType.MonthlyInstallment,
        label = R.string.comparisons_row_monthly,
        icon = DealIcons.Calendar,
        cell = { CompareCell(money(it.monthlyInstallment)) },
        score = { it.monthlyInstallment },
        higherIsBetter = false
    ),
    ComparisonRow(
        type = ComparisonRowType.RemainingDeveloper,
        label = R.string.comparisons_row_remaining,
        icon = DealIcons.Landmark,
        cell = { CompareCell(money(it.price.remaining)) },
        score = { it.price.remaining },
        higherIsBetter = false
    ),
    ComparisonRow(
        type = ComparisonRowType.ContractPrice,
        label = R.string.comparisons_row_contract,
        icon = DealIcons.FileText,
        cell = { CompareCell(money(it.price.originalContract)) },
        score = { it.price.originalContract },
        higherIsBetter = false
    ),
    ComparisonRow(
        type = ComparisonRowType.PricePerM2,
        label = R.string.comparisons_row_price_per_m2,
        icon = DealIcons.SquareDashed,
        cell = { CompareCell(money(it.pricePerM2)) },
        score = { it.pricePerM2 },
        higherIsBetter = false
    ),
    ComparisonRow(
        type = ComparisonRowType.Saving,
        label = R.string.comparisons_row_saving,
        icon = DealIcons.ArrowDownRight,
        cell = {
            CompareCell(
                stringResource(
                    R.string.comparisons_saving_value,
                    formatNumber(it.savings),
                    formatNumber(it.savingsPercent)
                ),
                CellTone.Success
            )
        },
        score = { it.savings },
        higherIsBetter = true
    ),
    ComparisonRow(
        type = ComparisonRowType.OwnerDiscount,
        label = R.string.comparisons_row_owner_discount,
        icon = DealIcons.Tag,
        cell = {
            if (it.hasSellerDiscount) {
                CompareCell(money(it.sellerDiscount), CellTone.Brand)
            } else {
                CompareCell(DASH, CellTone.Muted)
            }
        }
    ),
    ComparisonRow(
        type = ComparisonRowType.Negotiable,
        label = R.string.comparisons_row_negotiable,
        icon = DealIcons.Handshake,
        cell = { yesNo(it.terms.negotiable) }
    ),
    ComparisonRow(
        type = ComparisonRowType.Area,
        label = R.string.comparisons_row_area,
        icon = DealIcons.Ruler,
        cell = {
            CompareCell(
                stringResource(R.string.unit_card_area, formatNumber(it.specs.areaM2.roundToLong()))
            )
        },
        score = { it.specs.areaM2.roundToLong() },
        higherIsBetter = true
    ),
    ComparisonRow(
        type = ComparisonRowType.Rooms,
        label = R.string.comparisons_row_rooms,
        icon = DealIcons.BedDouble,
        cell = {
            CompareCell(
                stringResource(
                    R.string.comparisons_rooms_value,
                    countOrDash(it.specs.bedrooms),
                    countOrDash(it.specs.bathrooms)
                )
            )
        }
    ),
    ComparisonRow(
        type = ComparisonRowType.Delivery,
        label = R.string.comparisons_row_delivery,
        icon = DealIcons.Key,
        cell = { CompareCell(deliveryLabel(it)) }
    ),
    ComparisonRow(
        type = ComparisonRowType.Finishing,
        label = R.string.comparisons_row_finishing,
        icon = DealIcons.Paintbrush,
        cell = { CompareCell(it.specs.finishing.get(appLanguage())) }
    ),
    ComparisonRow(
        type = ComparisonRowType.ContractVerified,
        label = R.string.comparisons_row_contract_reviewed,
        icon = DealIcons.ShieldCheck,
        cell = { yesNo(it.verification.verifiedContract) }
    ),
    ComparisonRow(
        type = ComparisonRowType.NoLatePenalties,
        label = R.string.comparisons_row_no_penalties,
        icon = DealIcons.AlertTriangle,
        cell = { yesNo(!it.terms.hasLatePenalties) }
    ),
    ComparisonRow(
        type = ComparisonRowType.TransferFeePolicy,
        label = R.string.comparisons_row_transfer_fees,
        icon = DealIcons.ArrowLeftRight,
        cell = { CompareCell(it.terms.transferFeePolicy.get(appLanguage())) }
    ),
    ComparisonRow(
        type = ComparisonRowType.MaintenanceFee,
        label = R.string.comparisons_row_maintenance,
        icon = DealIcons.Coins,
        cell = {
            if (it.price.maintenanceFee > 0) {
                CompareCell(money(it.price.maintenanceFee))
            } else {
                CompareCell(
                    stringResource(R.string.comparisons_maintenance_included),
                    CellTone.Muted
                )
            }
        }
    )
)

private const val DASH = "—"

/** The website divides by 1 when the area is missing, so the price per m² is then the whole contract price. */
internal val UnitListing.pricePerM2: Long
    get() = (price.originalContract / (if (specs.areaM2 > 0) specs.areaM2 else 1.0)).roundToLong()

@Composable
private fun money(amount: Long): String =
    stringResource(R.string.comparisons_money, formatNumber(amount))

/** The website's "Yes" (green check) and "No" (grey minus). */
@Composable
private fun yesNo(yes: Boolean): CompareCell = if (yes) {
    CompareCell(stringResource(R.string.comparisons_yes), CellTone.Success, DealIcons.Check)
} else {
    CompareCell(stringResource(R.string.comparisons_no), CellTone.Muted, DealIcons.Minus)
}

internal fun countOrDash(count: Int): String = if (count > 0) formatNumber(count) else DASH

/** "Ready", or the delivery status without "استلام " (the website's helper `pl`). */
@Composable
internal fun deliveryLabel(unit: UnitListing): String = if (unit.isReadyNow) {
    stringResource(R.string.comparisons_ready)
} else {
    unit.delivery.status.get(appLanguage()).replace("استلام ", "")
}
