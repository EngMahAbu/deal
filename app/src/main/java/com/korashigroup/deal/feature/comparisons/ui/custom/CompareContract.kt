package com.korashigroup.deal.feature.comparisons.ui.custom

import com.korashigroup.deal.core.model.LocalizedText
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.network.DataError

data class CompareState(
    val isLoading: Boolean = true,
    val error: DataError? = null,
    val units: List<UnitListing> = emptyList(),
    val allUnits: List<UnitListing> = emptyList(),
    val showAddSheet: Boolean = false,
    val searchQuery: String = "",
    /** The picked region chip by its Arabic name; null is "All regions". */
    val selectedRegion: String? = null,
    /** The compared unit being replaced while the picker is open in "Replace" mode; null when adding. */
    val replacingId: String? = null
) {
    /** The picker's region chips: every region among all units, as the website lists them. */
    val regions: List<LocalizedText>
        get() = allUnits.map { it.place.region }.filter { it.ar.isNotBlank() }.distinctBy { it.ar }

    /**
     * Units the picker offers, as the website's picker: not already compared, in the picked region, and matching
     * the search in the compound, developer, unit code or region.
     */
    val availableUnits: List<UnitListing>
        get() {
            val compared = units.map { it.id }.toSet()
            val query = searchQuery.trim()
            return allUnits.filter { unit ->
                unit.id !in compared &&
                    (selectedRegion == null || unit.place.region.ar == selectedRegion) &&
                    (query.isBlank() || unit.matches(query))
            }
        }
}

private fun UnitListing.matches(query: String): Boolean = listOfNotNull(
    compound.ar,
    compound.en,
    developer.ar,
    developer.en,
    verification.code,
    publicCode,
    place.region.ar,
    place.region.en
).any { it.contains(query, ignoreCase = true) }

sealed interface CompareIntent {
    data object Retry : CompareIntent
    data class RemoveUnit(val unitId: String) : CompareIntent

    /** The refresh button on a compared unit: opens the picker to swap that unit for another. */
    data class ReplaceUnitClicked(val unitId: String) : CompareIntent
    data object ClearAll : CompareIntent
    data object OpenAddSheet : CompareIntent
    data object DismissAddSheet : CompareIntent
    data class SearchQueryChanged(val query: String) : CompareIntent

    /** A region chip in the picker; null is "All regions". */
    data class RegionSelected(val region: String?) : CompareIntent
    data class AddUnit(val unitId: String) : CompareIntent
    data class UnitClicked(val unitId: String) : CompareIntent
    data object BrowseClicked : CompareIntent
}

sealed interface CompareEffect {
    data class OpenUnit(val unitId: String) : CompareEffect
    data object OpenBuy : CompareEffect
    data class ShowToast(val messageRes: Int) : CompareEffect
}
