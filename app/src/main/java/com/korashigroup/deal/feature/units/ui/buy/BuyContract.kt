package com.korashigroup.deal.feature.units.ui.buy

import com.korashigroup.deal.core.model.Budget
import com.korashigroup.deal.core.model.Category
import com.korashigroup.deal.core.model.LocalizedText
import com.korashigroup.deal.core.model.Region
import com.korashigroup.deal.core.model.SubArea
import com.korashigroup.deal.core.model.UnitFilters
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.model.UnitSort
import com.korashigroup.deal.core.model.User
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.feature.units.domain.ActiveFilter

/** Units shown at first and added each time the list nears its end ("showing 1–20"). */
const val BUY_PAGE_SIZE = 20

data class BuyState(
    val isLoading: Boolean = true,
    val error: DataError? = null,
    val query: String = "",
    val filters: UnitFilters = UnitFilters(),
    val sort: UnitSort = UnitSort.NEWEST,
    /** The applied budget ("Show me only what fits me"), or null when off. */
    val budget: Budget? = null,
    val activeFilters: List<ActiveFilter> = emptyList(),
    /** All matches, in order; [shown] is how many of them the list shows so far. */
    val results: List<UnitListing> = emptyList(),
    val shown: Int = 0,
    /** The "Deals 13" chip count: discounted units among all units. */
    val discountedCount: Int = 0,
    /** Choices the filter sheet offers, from lookups. */
    val options: FilterOptions = FilterOptions(),
    /** The open filter sheet, or null when closed. */
    val sheet: FilterSheet? = null,
    /** The user's saved unit ids, for the hearts on the cards. */
    val savedIds: Set<String> = emptySet(),
    /** Unit ids selected for comparison. */
    val compareIds: Set<String> = emptySet(),
    /** The current signed-in user, or null when signed out. */
    val user: User? = null,
    /** WhatsApp phone number for the Search Alert ("نبّهني") box on empty results. */
    val alertPhone: String = "",
    val isSubmittingAlert: Boolean = false,
    val alertErrorRes: Int? = null,
    val alertPhoneErrorRes: Int? = null
) {
    val visibleUnits: List<UnitListing> get() = results.take(shown)
}

sealed interface BuyIntent {
    data object Retry : BuyIntent

    data class QueryChanged(val query: String) : BuyIntent

    data class AlertPhoneChanged(val phone: String) : BuyIntent

    data object SubmitAlertClicked : BuyIntent

    data object DealsToggled : BuyIntent

    data object ReadyNowToggled : BuyIntent

    data object LowMonthlyToggled : BuyIntent

    data object NegotiableToggled : BuyIntent

    data class SortPicked(val sort: UnitSort) : BuyIntent

    data class RemoveFilter(val filter: ActiveFilter) : BuyIntent

    data object ClearAll : BuyIntent

    /** The list scrolled near its last shown unit. */
    data object LoadMore : BuyIntent

    data class UnitClicked(val unitId: String) : BuyIntent

    data class FavouriteClicked(val unitId: String) : BuyIntent

    data class CompareClicked(val unitId: String) : BuyIntent

    data object SellClicked : BuyIntent

    data object FilterClicked : BuyIntent

    // Filter sheet: changes edit a draft; Apply copies it to the list, Dismiss drops it.
    data object SheetDismissed : BuyIntent

    data object SheetApplied : BuyIntent

    data object SheetCleared : BuyIntent

    data class SheetBudgetToggled(val on: Boolean) : BuyIntent

    data class SheetCashChanged(val cash: Long) : BuyIntent

    data class SheetMonthlyChanged(val monthly: Long) : BuyIntent

    data class SheetRegionToggled(val regionId: Int) : BuyIntent

    data class SheetSubAreaToggled(val subAreaId: Int) : BuyIntent

    data class SheetLocationQueryChanged(val query: String) : BuyIntent

    data class SheetCategoryToggled(val category: String) : BuyIntent

    data class SheetTypeToggled(val type: String) : BuyIntent

    data class SheetDeveloperToggled(val developer: String) : BuyIntent

    data class SheetDeveloperQueryChanged(val query: String) : BuyIntent

    /** Null is "Any"; 5 is "5+". */
    data class SheetBedroomsPicked(val count: Int?) : BuyIntent

    data class SheetAreaMinChanged(val text: String) : BuyIntent

    data class SheetAreaMaxChanged(val text: String) : BuyIntent

    data class SheetDeliveryToggled(val status: String) : BuyIntent

    data class SheetViewToggled(val key: String) : BuyIntent

    data class SheetFinishingToggled(val finishing: String) : BuyIntent

    data class SheetFrequencyToggled(val frequency: String) : BuyIntent

    data class SheetExtraToggled(val extra: FilterExtra) : BuyIntent
}

/** The website's "Extras" switches. */
enum class FilterExtra { DISCOUNTED, SWAPPABLE, NO_TRANSFER_FEE, NO_PENALTIES }

sealed interface BuyEffect {
    data class OpenUnit(val unitId: String) : BuyEffect

    /** A heart tapped while signed out. */
    data object OpenLogin : BuyEffect

    /** "Have a unit to sell?" opens the Sell tab. */
    data object OpenSell : BuyEffect

    /** The search alert was saved: open the shared confirmation, as the website's `#thanks/alert`. */
    data object OpenAlertThanks : BuyEffect

    data class ShowToast(val messageRes: Int) : BuyEffect
}

/** The filter sheet's choices: lookups, sub-areas of the picked regions, and developers counted from the units. */
data class FilterOptions(
    val regions: List<Region> = emptyList(),
    val categories: List<Category> = emptyList(),
    val finishings: List<LocalizedText> = emptyList(),
    /** Arabic only, as the backend sends them. */
    val frequencies: List<String> = emptyList(),
    /** Developers of the listed units, most units first, as on the website. */
    val developers: List<DeveloperOption> = emptyList(),
    /** Compounds of the listed units, most units first, as on the website. */
    val compounds: List<CompoundOption> = emptyList(),
    /** Sub-areas of each region loaded so far; the sheet loads a region's when it is picked. */
    val subAreasByRegion: Map<Int, List<SubArea>> = emptyMap(),
    /** Units per sub-area id. */
    val subAreaCounts: Map<Int, Int> = emptyMap()
) {
    /** Types of the picked categories, or of every category when none is picked. */
    fun typesFor(picked: List<String>): List<LocalizedText> = categories
        .filter { picked.isEmpty() || it.name.ar in picked }
        .flatMap { it.types }
        .distinctBy { it.ar }

    /** The website's Location choices: sub-areas of the picked regions, those with most units first. */
    fun locationsFor(regionIds: List<Int>): List<SubArea> = regionIds
        .flatMap { subAreasByRegion[it].orEmpty() }
        .distinctBy { it.id }
        .sortedByDescending { subAreaCounts[it.id] ?: 0 }

    /** A search in either language finds a developer. */
    fun developersMatching(query: String): List<DeveloperOption> = query.trim().let { q ->
        if (q.isEmpty()) {
            developers
        } else {
            developers.filter {
                it.name.ar.contains(q, ignoreCase = true) ||
                    it.name.en.contains(q, ignoreCase = true)
            }
        }
    }
}

/** A developer in the sheet: [name].ar is the filter value, [count] its listed units. */
data class DeveloperOption(val name: LocalizedText, val count: Int)

/** A compound in search autocomplete: [name] is the compound name, [count] its listed units. */
data class CompoundOption(val name: LocalizedText, val count: Int)

/** Normalizes Arabic characters (alef variants, teh marbuta, alef maksura, diacritics) for search matching. */
internal fun normalizeArabic(text: String): String = text.lowercase()
    .replace(Regex("[أإآ]"), "ا")
    .replace('ة', 'ه')
    .replace('ى', 'ي')
    .replace(Regex("[\\u064B-\\u0652]"), "")
    .trim()

/** Autocomplete matches for compounds matching [query], up to 5 items, matching the website logic. */
internal fun FilterOptions.compoundsMatching(query: String): List<CompoundOption> {
    val q = normalizeArabic(query)
    if (q.isEmpty()) return compounds.take(5)
    return compounds
        .filter {
            val hay = normalizeArabic("${it.name.ar} ${it.name.en}")
            hay.contains(q)
        }
        .sortedWith(
            compareBy<CompoundOption> {
                val hay = normalizeArabic("${it.name.ar} ${it.name.en}")
                if (hay.startsWith(q)) 0 else 1
            }.thenByDescending { it.count }
        )
        .take(5)
}

/** Autocomplete matches for developers matching [query], up to 5 items, matching the website logic. */
internal fun FilterOptions.developersForSearch(query: String): List<DeveloperOption> {
    val q = normalizeArabic(query)
    if (q.isEmpty()) return developers.take(5)
    return developers
        .filter {
            val hay = normalizeArabic("${it.name.ar} ${it.name.en}")
            hay.contains(q)
        }
        .sortedWith(
            compareBy<DeveloperOption> {
                val hay = normalizeArabic("${it.name.ar} ${it.name.en}")
                if (hay.startsWith(q)) 0 else 1
            }.thenByDescending { it.count }
        )
        .take(5)
}

/** Formats units count in Arabic dual/plural rules or English, matching the website. */
internal fun formatUnitsCount(count: Int, isArabic: Boolean): String = if (isArabic) {
    when {
        count == 1 -> "وحدة واحدة"
        count == 2 -> "وحدتين"
        count in 3..10 -> "$count وحدات"
        else -> "$count وحدة"
    }
} else {
    "$count ${if (count == 1) "unit" else "units"}"
}

/** The sheet's draft, applied only by "Show N units". [matchCount] is what the button would show. */
data class FilterSheet(
    val filters: UnitFilters,
    val budgetOn: Boolean,
    val budget: Budget,
    val developerQuery: String = "",
    val locationQuery: String = "",
    val matchCount: Int = 0
) {
    val hasFilters: Boolean
        get() = budgetOn ||
            filters.regionIds.isNotEmpty() ||
            filters.subAreaIds.isNotEmpty() ||
            filters.subAreas.isNotEmpty() ||
            filters.districtIds.isNotEmpty() ||
            filters.categories.isNotEmpty() ||
            filters.types.isNotEmpty() ||
            filters.developers.isNotEmpty() ||
            filters.bedrooms != null ||
            filters.areaMin != null ||
            filters.areaMax != null ||
            filters.priceMin != null ||
            filters.priceMax != null ||
            filters.delivery.isNotEmpty() ||
            filters.finishing.isNotEmpty() ||
            filters.frequency.isNotEmpty() ||
            filters.views.isNotEmpty() ||
            filters.discounted ||
            filters.negotiable ||
            filters.swappable ||
            filters.noTransferFee ||
            filters.noPenalties ||
            filters.maxMonthly != null
}
