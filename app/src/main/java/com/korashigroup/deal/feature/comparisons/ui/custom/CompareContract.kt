package com.korashigroup.deal.feature.comparisons.ui.custom

import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.network.DataError

data class CompareState(
    val isLoading: Boolean = true,
    val error: DataError? = null,
    val units: List<UnitListing> = emptyList(),
    val allUnits: List<UnitListing> = emptyList(),
    val showAddSheet: Boolean = false,
    val searchQuery: String = ""
) {
    /** Units available to be added (excluding already compared units and matching search query). */
    val availableUnits: List<UnitListing>
        get() {
            val compared = units.map { it.id }.toSet()
            val query = searchQuery.trim()
            return allUnits.filter { it.id !in compared }.let { list ->
                if (query.isBlank()) {
                    list
                } else {
                    list.filter { unit ->
                        unit.compound.ar.contains(query, ignoreCase = true) ||
                            unit.compound.en.contains(query, ignoreCase = true) ||
                            unit.developer.ar.contains(query, ignoreCase = true) ||
                            unit.developer.en.contains(query, ignoreCase = true) ||
                            (unit.verification.code ?: unit.publicCode).contains(
                                query,
                                ignoreCase = true
                            ) ||
                            unit.publicCode.contains(query, ignoreCase = true)
                    }
                }
            }
        }
}

sealed interface CompareIntent {
    data object Retry : CompareIntent
    data class RemoveUnit(val unitId: String) : CompareIntent
    data object ClearAll : CompareIntent
    data object OpenAddSheet : CompareIntent
    data object DismissAddSheet : CompareIntent
    data class SearchQueryChanged(val query: String) : CompareIntent
    data class AddUnit(val unitId: String) : CompareIntent
    data class UnitClicked(val unitId: String) : CompareIntent
    data object BrowseClicked : CompareIntent
}

sealed interface CompareEffect {
    data class OpenUnit(val unitId: String) : CompareEffect
    data object OpenBuy : CompareEffect
    data class ShowToast(val messageRes: Int) : CompareEffect
}
