package com.korashigroup.deal.feature.units.ui.buy

import com.korashigroup.deal.core.model.Budget
import com.korashigroup.deal.core.model.Category
import com.korashigroup.deal.core.model.LocalizedText
import com.korashigroup.deal.core.model.Region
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
    val alertSuccess: Boolean = false,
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

    data object ResetAlert : BuyIntent

    data object DealsToggled : BuyIntent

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

    data class SheetSubAreaToggled(val name: String) : BuyIntent

    data class SheetCategoryToggled(val category: String) : BuyIntent

    data class SheetTypeToggled(val type: String) : BuyIntent

    data class SheetDeveloperToggled(val developer: String) : BuyIntent

    data class SheetDeveloperQueryChanged(val query: String) : BuyIntent
}

sealed interface BuyEffect {
    data class OpenUnit(val unitId: String) : BuyEffect

    /** A heart tapped while signed out. */
    data object OpenLogin : BuyEffect

    /** "Have a unit to sell?" opens the Sell tab. */
    data object OpenSell : BuyEffect

    data class ShowToast(val messageRes: Int) : BuyEffect
}

/** The filter sheet's choices: regions, sub-area names, categories with their types, and developers. */
data class FilterOptions(
    val regions: List<Region> = emptyList(),
    val subAreas: List<String> = emptyList(),
    val categories: List<Category> = emptyList(),
    val developers: List<String> = emptyList()
) {
    /** Types of the picked categories, or of every category when none is picked (iOS app). */
    fun typesFor(picked: List<String>): List<LocalizedText> = categories
        .filter { picked.isEmpty() || it.name.ar in picked }
        .flatMap { it.types }
        .distinctBy { it.ar }

    /** Developer names hold Arabic and English, so a search in either language finds them. */
    fun developersMatching(query: String): List<String> = query.trim().let { q ->
        if (q.isEmpty()) developers else developers.filter { it.contains(q, ignoreCase = true) }
    }
}

/** The sheet's draft, applied only by "Show N units". [matchCount] is what the button would show. */
data class FilterSheet(
    val filters: UnitFilters,
    val budgetOn: Boolean,
    val budget: Budget,
    val developerQuery: String = "",
    val matchCount: Int = 0
)
