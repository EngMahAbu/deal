package com.korashigroup.deal.feature.units.ui.buy

import com.korashigroup.deal.core.model.Budget
import com.korashigroup.deal.core.model.UnitFilters
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.model.UnitSort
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
    val discountedCount: Int = 0
) {
    val visibleUnits: List<UnitListing> get() = results.take(shown)
}

sealed interface BuyIntent {
    data object Retry : BuyIntent

    data class QueryChanged(val query: String) : BuyIntent

    data object DealsToggled : BuyIntent

    data object NegotiableToggled : BuyIntent

    data class SortPicked(val sort: UnitSort) : BuyIntent

    data class RemoveFilter(val filter: ActiveFilter) : BuyIntent

    data object ClearAll : BuyIntent

    /** The list scrolled near its last shown unit. */
    data object LoadMore : BuyIntent

    data class UnitClicked(val unitId: String) : BuyIntent

    data object SellClicked : BuyIntent

    data object FilterClicked : BuyIntent
}

sealed interface BuyEffect {
    data class OpenUnit(val unitId: String) : BuyEffect

    /** "Have a unit to sell?" opens the Sell tab. */
    data object OpenSell : BuyEffect

    data object OpenFilters : BuyEffect
}
