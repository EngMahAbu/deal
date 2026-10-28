package com.korashigroup.deal.feature.sell.ui

import androidx.annotation.StringRes
import com.korashigroup.deal.R
import com.korashigroup.deal.core.model.Category
import com.korashigroup.deal.core.model.District
import com.korashigroup.deal.core.model.LocalizedText
import com.korashigroup.deal.core.model.Region
import com.korashigroup.deal.core.model.SubArea
import com.korashigroup.deal.feature.sell.domain.SellDeveloper
import com.korashigroup.deal.feature.sell.domain.SellPayout
import java.time.YearMonth

/** The four steps of the sell form, in order, as on the website and iOS. */
enum class SellStep(@StringRes val label: Int) {
    Details(R.string.sell_step_details),
    Unit(R.string.sell_step_unit),
    Money(R.string.sell_step_money),
    Photos(R.string.sell_step_photos);

    val number: Int get() = ordinal + 1
}

/** A required answer the current step is missing, named in the "Missing:" box. */
enum class SellMissing(@StringRes val label: Int) {
    Name(R.string.sell_missing_name),
    Mobile(R.string.sell_missing_mobile),
    Area(R.string.sell_missing_area),
    Location(R.string.sell_missing_location),
    Developer(R.string.sell_missing_developer),
    Compound(R.string.sell_missing_compound),
    Activity(R.string.sell_missing_activity),
    UnitType(R.string.sell_missing_unit_type),
    Delivery(R.string.sell_missing_delivery),
    ContractPrice(R.string.sell_missing_contract_price),
    Paid(R.string.sell_missing_paid),
    PaidOverContract(R.string.sell_missing_paid_over_contract),
    DiscountAmount(R.string.sell_missing_discount),
    DiscountOverPaid(R.string.sell_missing_discount_over_paid)
}

/** A yes/no card of the money step; on, it may open more fields inside it. */
enum class SellToggle { Fines, Discount, Negotiable, Swap }

/** An amount field of the money step, in EGP. */
enum class SellAmount { ContractPrice, Paid, Fines, MarketPrice, Discount }

/** The money step's answers. Amounts are null while empty. */
data class SellMoneyAnswers(
    val contractPrice: Long? = null,
    val paid: Long? = null,
    val hasFines: Boolean = false,
    val fines: Long? = null,
    /** The developer's price for the same unit today (optional). */
    val marketPrice: Long? = null,
    val discount: Boolean = false,
    val discountAmount: Long? = null,
    val negotiable: Boolean = false,
    val swap: Boolean = false,
    val swapTarget: String = ""
) {
    /** "What you'll get back"; arrears always come off, as the website's default deducts them from the price. */
    val payout: SellPayout?
        get() = SellPayout.of(
            contract = contractPrice,
            paid = paid,
            discount = discountAmount.takeIf { discount },
            fines = fines.takeIf { hasFines }
        )

    fun amount(field: SellAmount): Long? = when (field) {
        SellAmount.ContractPrice -> contractPrice
        SellAmount.Paid -> paid
        SellAmount.Fines -> fines
        SellAmount.MarketPrice -> marketPrice
        SellAmount.Discount -> discountAmount
    }

    fun isOn(toggle: SellToggle): Boolean = when (toggle) {
        SellToggle.Fines -> hasFines
        SellToggle.Discount -> discount
        SellToggle.Negotiable -> negotiable
        SellToggle.Swap -> swap
    }
}

/** The full-height pickers of the unit step; the short lists (area, location, activity, type) are drop-down menus. */
enum class SellSheet { Neighbourhood, Developer, Compound, DeliveryDate }

/** What the unit step's pickers offer. Areas and activities come from lookups, locations follow the area. */
data class SellOptions(
    val regions: List<Region> = emptyList(),
    val categories: List<Category> = emptyList(),
    val subAreas: List<SubArea> = emptyList(),
    val districts: List<District> = emptyList(),
    /** Lookups could not be loaded; opening the Area menu tries again. */
    val lookupsFailed: Boolean = false
)

/** The unit step's answers. Names are kept in both languages: the Arabic one is what the form will send. */
data class SellUnitAnswers(
    val region: Region? = null,
    val subArea: SubArea? = null,
    val district: District? = null,
    val developer: SellDeveloper? = null,
    val compound: LocalizedText? = null,
    /** "Other compound (manual entry)" was picked: [compound] is whatever the seller types. */
    val compoundTyped: Boolean = false,
    val category: Category? = null,
    val type: LocalizedText? = null,
    /** Yes (Delivered) / No (Under construction); null until one is picked. */
    val delivered: Boolean? = null,
    /** Expected handover when not delivered yet. */
    val deliveryDate: YearMonth? = null
)

data class SellState(
    val step: SellStep = SellStep.Details,
    val ownerName: String = "",
    val ownerMobile: String = "",
    val unit: SellUnitAnswers = SellUnitAnswers(),
    val money: SellMoneyAnswers = SellMoneyAnswers(),
    val options: SellOptions = SellOptions(),
    val sheet: SellSheet? = null,
    /** Filled when Next finds gaps; cleared on any step change. */
    val missing: List<SellMissing> = emptyList()
)

sealed interface SellIntent {
    data class NameChanged(val value: String) : SellIntent

    data class MobileChanged(val value: String) : SellIntent

    data object AreaMenuOpened : SellIntent

    data class AreaSelected(val region: Region) : SellIntent

    data class LocationSelected(val subArea: SubArea) : SellIntent

    /** null is "Not specified". */
    data class NeighbourhoodSelected(val district: District?) : SellIntent

    data class DeveloperSelected(val developer: SellDeveloper) : SellIntent

    data class CompoundSelected(val compound: LocalizedText) : SellIntent

    data object CompoundTypingChosen : SellIntent

    data class CompoundTyped(val value: String) : SellIntent

    data class ActivitySelected(val category: Category) : SellIntent

    data class UnitTypeSelected(val type: LocalizedText) : SellIntent

    data class DeliveredSelected(val delivered: Boolean) : SellIntent

    data class DeliveryDateConfirmed(val date: YearMonth) : SellIntent

    data class SheetOpened(val sheet: SellSheet) : SellIntent

    data object SheetDismissed : SellIntent

    data object NextClicked : SellIntent

    data object BackClicked : SellIntent

    /** A step in the strip; only steps already passed can be opened again. */
    data class StepClicked(val step: SellStep) : SellIntent

    data object WhatsAppClicked : SellIntent

    /** [value] is what was typed; anything but digits is dropped. */
    data class AmountChanged(val field: SellAmount, val value: String) : SellIntent

    data class Toggled(val toggle: SellToggle, val on: Boolean) : SellIntent

    data class SwapTargetChanged(val value: String) : SellIntent
}

sealed interface SellEffect {
    /** Bring the form card back into view, so the new step or the "Missing:" box shows. */
    data object ScrollToForm : SellEffect

    data object OpenWhatsApp : SellEffect
}
