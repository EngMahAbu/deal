package com.korashigroup.deal.feature.lookups.ui

import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.feature.lookups.domain.Category
import com.korashigroup.deal.feature.lookups.domain.Region
import com.korashigroup.deal.feature.lookups.domain.SubArea

data class LookupsState(
    val isLoading: Boolean = true,
    val regions: List<Region> = emptyList(),
    val categories: List<Category> = emptyList(),
    val error: DataError? = null,
    val expandedRegionId: Int? = null,
    val subAreas: List<SubArea> = emptyList(),
    val isLoadingSubAreas: Boolean = false
)

sealed interface LookupsIntent {
    data object Retry : LookupsIntent

    /** Expands the region and loads its sub-areas, or collapses it when it is already open. */
    data class RegionClicked(val regionId: Int) : LookupsIntent
}

sealed interface LookupsEffect {
    data class ShowError(val error: DataError) : LookupsEffect
}
