package com.korashigroup.deal.feature.comparisons.ui

import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.core.data.compare.CompareRepository
import com.korashigroup.deal.core.data.units.UnitsRepository
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.network.onFailure
import com.korashigroup.deal.core.network.onSuccess
import com.korashigroup.deal.core.ui.MviViewModel
import com.korashigroup.deal.feature.comparisons.domain.pick
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

/** Market comparisons: the website picks each comparison's units from the full list on the phone, and so do we. */
@HiltViewModel
class ComparisonsViewModel @Inject constructor(
    private val unitsRepository: UnitsRepository,
    private val compareRepository: CompareRepository
) : MviViewModel<ComparisonsState, ComparisonsIntent, ComparisonsEffect>(ComparisonsState()) {
    private var allUnits: List<UnitListing> = emptyList()

    init {
        load()
    }

    override fun onIntent(intent: ComparisonsIntent) {
        when (intent) {
            ComparisonsIntent.Retry -> load()

            is ComparisonsIntent.ComparisonSelected -> setState {
                copy(selected = intent.comparison, units = intent.comparison.pick(allUnits))
            }

            is ComparisonsIntent.UnitClicked -> sendEffect(
                ComparisonsEffect.OpenUnit(intent.unitId)
            )

            ComparisonsIntent.OpenInMyCompare,
            ComparisonsIntent.CustomizeClicked -> {
                viewModelScope.launch {
                    val unitIds = state.value.units.map { it.id }
                    if (unitIds.isNotEmpty()) {
                        compareRepository.setCompare(unitIds)
                    }
                    sendEffect(ComparisonsEffect.OpenCompare)
                }
            }

            ComparisonsIntent.BrowseClicked -> sendEffect(ComparisonsEffect.OpenBuy)
        }
    }

    private fun load() {
        setState { copy(isLoading = true, error = null) }
        viewModelScope.launch {
            unitsRepository.getAllUnits()
                .onSuccess { units ->
                    allUnits = units
                    setState { copy(isLoading = false, units = selected.pick(units)) }
                }
                .onFailure { error -> setState { copy(isLoading = false, error = error) } }
        }
    }
}
