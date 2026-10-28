package com.korashigroup.deal.feature.sell.ui

import androidx.annotation.StringRes
import com.korashigroup.deal.R
import com.korashigroup.deal.core.model.Category
import com.korashigroup.deal.core.model.District
import com.korashigroup.deal.core.model.LocalizedText
import com.korashigroup.deal.core.model.Region
import com.korashigroup.deal.core.model.SubArea
import com.korashigroup.deal.feature.sell.domain.SellDeveloper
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
    Delivery(R.string.sell_missing_delivery)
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
}

sealed interface SellEffect {
    /** Bring the form card back into view, so the new step or the "Missing:" box shows. */
    data object ScrollToForm : SellEffect

    data object OpenWhatsApp : SellEffect
}
