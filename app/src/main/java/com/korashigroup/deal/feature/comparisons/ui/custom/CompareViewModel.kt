package com.korashigroup.deal.feature.comparisons.ui.custom

import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.R
import com.korashigroup.deal.core.data.compare.CompareRepository
import com.korashigroup.deal.core.data.units.UnitsRepository
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.network.onFailure
import com.korashigroup.deal.core.network.onSuccess
import com.korashigroup.deal.core.ui.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class CompareViewModel @Inject constructor(
    private val compareRepository: CompareRepository,
    private val unitsRepository: UnitsRepository
) : MviViewModel<CompareState, CompareIntent, CompareEffect>(CompareState()) {

    private var allUnits: List<UnitListing> = emptyList()

    init {
        load()
        viewModelScope.launch {
            compareRepository.compareIds.collect { ids ->
                updateUnits(ids)
            }
        }
    }

    private fun load() {
        setState { copy(isLoading = true, error = null) }
        viewModelScope.launch {
            unitsRepository.getAllUnits()
                .onSuccess { list ->
                    allUnits = list
                    val currentIds = compareRepository.compareIds.value
                    val compared = list.filter { it.id in currentIds }
                    setState {
                        copy(
                            isLoading = false,
                            error = null,
                            allUnits = list,
                            units = compared
                        )
                    }
                }
                .onFailure { error ->
                    setState { copy(isLoading = false, error = error) }
                }
        }
    }

    private fun updateUnits(ids: Set<String>) {
        val compared = allUnits.filter { it.id in ids }
        setState { copy(units = compared) }
    }

    override fun onIntent(intent: CompareIntent) {
        when (intent) {
            CompareIntent.Retry -> load()

            is CompareIntent.RemoveUnit -> viewModelScope.launch {
                compareRepository.remove(intent.unitId)
            }

            CompareIntent.ClearAll -> viewModelScope.launch {
                compareRepository.clearCompare()
            }

            CompareIntent.OpenAddSheet -> setState { copy(showAddSheet = true, replacingId = null) }

            is CompareIntent.ReplaceUnitClicked ->
                setState { copy(showAddSheet = true, replacingId = intent.unitId) }

            CompareIntent.DismissAddSheet -> setState {
                copy(showAddSheet = false, replacingId = null)
            }

            is CompareIntent.SearchQueryChanged -> setState { copy(searchQuery = intent.query) }

            is CompareIntent.RegionSelected -> setState { copy(selectedRegion = intent.region) }

            is CompareIntent.AddUnit -> viewModelScope.launch {
                val replacing = currentState.replacingId
                if (replacing != null) {
                    // As the website: the new unit takes the replaced unit's place in the list.
                    val swapped = compareRepository.compareIds.value.map { id ->
                        if (id == replacing) intent.unitId else id
                    }
                    compareRepository.setCompare(swapped)
                    setState { copy(showAddSheet = false, replacingId = null) }
                    return@launch
                }
                val added = compareRepository.add(intent.unitId)
                if (added) {
                    setState { copy(showAddSheet = false) }
                } else {
                    sendEffect(CompareEffect.ShowToast(R.string.compare_max_reached))
                }
            }

            is CompareIntent.UnitClicked -> sendEffect(CompareEffect.OpenUnit(intent.unitId))

            CompareIntent.BrowseClicked -> sendEffect(CompareEffect.OpenBuy)
        }
    }
}
