package com.korashigroup.deal.feature.units.ui.buy

import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.core.data.lookups.LookupsRepository
import com.korashigroup.deal.core.data.units.BuySearchRequests
import com.korashigroup.deal.core.data.units.UnitsRepository
import com.korashigroup.deal.core.model.BuySearch
import com.korashigroup.deal.core.model.Lookups
import com.korashigroup.deal.core.model.UnitFilters
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.model.filterAndSort
import com.korashigroup.deal.core.model.fitsBudget
import com.korashigroup.deal.core.model.hasSellerDiscount
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.ui.MviViewModel
import com.korashigroup.deal.feature.units.domain.ActiveFilter
import com.korashigroup.deal.feature.units.domain.activeFilters
import com.korashigroup.deal.feature.units.domain.without
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

/** Buy: every unit, filtered and sorted on the phone with the website's rules (owner decision 2026-10-27). */
@HiltViewModel
class BuyViewModel @Inject constructor(
    private val unitsRepository: UnitsRepository,
    private val lookupsRepository: LookupsRepository,
    private val buySearchRequests: BuySearchRequests
) : MviViewModel<BuyState, BuyIntent, BuyEffect>(BuyState()) {
    private var units: List<UnitListing> = emptyList()
    private var lookups: Lookups? = null

    init {
        load()
        // Searches from Home (quick search, regions, budget, chips) replace the current one.
        viewModelScope.launch {
            buySearchRequests.pending.filterNotNull().collect {
                buySearchRequests.consume()?.let(::apply)
            }
        }
    }

    override fun onIntent(intent: BuyIntent) {
        when (intent) {
            BuyIntent.Retry -> load()

            is BuyIntent.QueryChanged -> update { copy(query = intent.query) }

            BuyIntent.DealsToggled -> updateFilters { copy(discounted = !discounted) }

            BuyIntent.NegotiableToggled -> updateFilters { copy(negotiable = !negotiable) }

            is BuyIntent.SortPicked -> update { copy(sort = intent.sort) }

            is BuyIntent.RemoveFilter -> if (intent.filter is ActiveFilter.InBudget) {
                update { copy(budget = null) }
            } else {
                updateFilters { without(intent.filter) }
            }

            BuyIntent.ClearAll -> update {
                copy(filters = UnitFilters(), budget = null, query = "")
            }

            BuyIntent.LoadMore -> setState {
                copy(shown = (shown + BUY_PAGE_SIZE).coerceAtMost(results.size))
            }

            is BuyIntent.UnitClicked -> sendEffect(BuyEffect.OpenUnit(intent.unitId))

            BuyIntent.SellClicked -> sendEffect(BuyEffect.OpenSell)

            BuyIntent.FilterClicked -> sendEffect(BuyEffect.OpenFilters)
        }
    }

    private fun load() {
        setState { copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val lookupsCall = async { lookupsRepository.getLookups() }
            when (val result = unitsRepository.getAllUnits()) {
                is ApiResult.Failure -> setState { copy(isLoading = false, error = result.error) }

                is ApiResult.Success -> {
                    units = result.data
                    // Lookups only give pills their names; the list works without them.
                    lookups = (lookupsCall.await() as? ApiResult.Success)?.data
                    setState {
                        copy(
                            isLoading = false,
                            discountedCount = units.count {
                                it.hasSellerDiscount
                            }
                        )
                    }
                    recompute()
                }
            }
        }
    }

    private fun apply(search: BuySearch) {
        update {
            copy(
                filters = search.filters.copy(query = ""),
                query = search.filters.query,
                sort = search.sort,
                budget = search.budget
            )
        }
    }

    private fun updateFilters(change: UnitFilters.() -> UnitFilters) = update {
        copy(filters = filters.change())
    }

    private fun update(change: BuyState.() -> BuyState) {
        setState(change)
        recompute()
    }

    /** Re-runs the search and starts the list again at its first page. */
    private fun recompute() {
        setState {
            val matches = units.filterAndSort(filters.copy(query = query), sort)
                .let { list -> budget?.let { b -> list.filter { it.fitsBudget(b) } } ?: list }
            copy(
                results = matches,
                shown = matches.size.coerceAtMost(BUY_PAGE_SIZE),
                activeFilters = activeFilters(filters, budget, lookups, units)
            )
        }
    }
}
