package com.korashigroup.deal.feature.comparisons.ui

import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.feature.comparisons.domain.MarketComparison

data class ComparisonsState(
    val isLoading: Boolean = true,
    val error: DataError? = null,
    val selected: MarketComparison = MarketComparison.TopSavings,
    /** The selected comparison's units, in the order they are numbered. */
    val units: List<UnitListing> = emptyList()
)

sealed interface ComparisonsIntent {
    data object Retry : ComparisonsIntent

    data class ComparisonSelected(val comparison: MarketComparison) : ComparisonsIntent

    data class UnitClicked(val unitId: String) : ComparisonsIntent

    data object OpenInMyCompare : ComparisonsIntent

    data object CustomizeClicked : ComparisonsIntent

    /** "Browse units and choose yourself". */
    data object BrowseClicked : ComparisonsIntent
}

sealed interface ComparisonsEffect {
    data class OpenUnit(val unitId: String) : ComparisonsEffect

    data object OpenCompare : ComparisonsEffect

    data object OpenBuy : ComparisonsEffect
}
