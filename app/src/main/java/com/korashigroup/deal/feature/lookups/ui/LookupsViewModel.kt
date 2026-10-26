package com.korashigroup.deal.feature.lookups.ui

import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.ui.MviViewModel
import com.korashigroup.deal.feature.lookups.domain.LookupsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class LookupsViewModel @Inject constructor(private val repository: LookupsRepository) :
    MviViewModel<LookupsState, LookupsIntent, LookupsEffect>(LookupsState()) {

    init {
        load()
    }

    override fun onIntent(intent: LookupsIntent) {
        when (intent) {
            LookupsIntent.Retry -> load()
            is LookupsIntent.RegionClicked -> toggleRegion(intent.regionId)
        }
    }

    private fun load() {
        setState { copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = repository.getLookups()) {
                is ApiResult.Success -> setState {
                    copy(
                        isLoading = false,
                        regions = result.data.regions,
                        categories = result.data.categories
                    )
                }

                is ApiResult.Failure -> setState { copy(isLoading = false, error = result.error) }
            }
        }
    }

    private fun toggleRegion(regionId: Int) {
        if (currentState.expandedRegionId == regionId) {
            setState {
                copy(expandedRegionId = null, subAreas = emptyList(), isLoadingSubAreas = false)
            }
            return
        }
        setState {
            copy(expandedRegionId = regionId, subAreas = emptyList(), isLoadingSubAreas = true)
        }
        viewModelScope.launch {
            val result = repository.getSubAreas(regionId)
            // Ignore a late answer for a region the user has already closed or switched away from.
            if (currentState.expandedRegionId != regionId) return@launch
            when (result) {
                is ApiResult.Success -> setState {
                    copy(subAreas = result.data, isLoadingSubAreas = false)
                }

                is ApiResult.Failure -> {
                    setState { copy(expandedRegionId = null, isLoadingSubAreas = false) }
                    sendEffect(LookupsEffect.ShowError(result.error))
                }
            }
        }
    }
}
