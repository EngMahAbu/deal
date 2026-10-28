package com.korashigroup.deal.feature.units.ui.buy

import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.core.data.favorites.FavoritesRepository
import com.korashigroup.deal.core.data.lookups.LookupsRepository
import com.korashigroup.deal.core.data.units.BuySearchRequests
import com.korashigroup.deal.core.data.units.UnitsRepository
import com.korashigroup.deal.core.model.Budget
import com.korashigroup.deal.core.model.BuySearch
import com.korashigroup.deal.core.model.Lookups
import com.korashigroup.deal.core.model.UnitFilters
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.model.UnitSort
import com.korashigroup.deal.core.model.filterAndSort
import com.korashigroup.deal.core.model.fitsBudget
import com.korashigroup.deal.core.model.hasSellerDiscount
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.core.network.onFailure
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
    private val buySearchRequests: BuySearchRequests,
    private val favoritesRepository: FavoritesRepository
) : MviViewModel<BuyState, BuyIntent, BuyEffect>(BuyState()) {
    private var units: List<UnitListing> = emptyList()
    private var lookups: Lookups? = null

    // Last budget the user set in the sheet, so switching the budget off and on keeps it.
    private var lastBudget: Budget = Budget.Default

    init {
        load()
        viewModelScope.launch {
            favoritesRepository.savedIds.collect { ids -> setState { copy(savedIds = ids) } }
        }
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

            is BuyIntent.FavouriteClicked -> viewModelScope.launch {
                favoritesRepository.toggle(intent.unitId).onFailure { error ->
                    if (error == DataError.Unauthorized) sendEffect(BuyEffect.OpenLogin)
                }
            }

            BuyIntent.SellClicked -> sendEffect(BuyEffect.OpenSell)

            BuyIntent.FilterClicked -> openSheet()

            BuyIntent.SheetDismissed -> setState { copy(sheet = null) }

            BuyIntent.SheetApplied -> applySheet()

            BuyIntent.SheetCleared -> editSheet { copy(filters = UnitFilters(), budgetOn = false) }

            is BuyIntent.SheetBudgetToggled -> editSheet { copy(budgetOn = intent.on) }

            is BuyIntent.SheetCashChanged -> editSheet {
                copy(budget = budget.copy(cash = intent.cash))
            }

            is BuyIntent.SheetMonthlyChanged -> editSheet {
                copy(budget = budget.copy(monthly = intent.monthly))
            }

            is BuyIntent.SheetRegionToggled ->
                editSheetFilters { copy(regionIds = regionIds.toggle(intent.regionId)) }

            is BuyIntent.SheetSubAreaToggled ->
                editSheetFilters { copy(subAreas = subAreas.toggle(intent.name)) }

            is BuyIntent.SheetCategoryToggled ->
                editSheetFilters { copy(categories = categories.toggle(intent.category)) }

            is BuyIntent.SheetTypeToggled -> editSheetFilters {
                copy(types = types.toggle(intent.type))
            }

            // The iOS Developer list is radio-style: one developer at a time, tap again to clear.
            is BuyIntent.SheetDeveloperToggled -> editSheetFilters {
                copy(
                    developers = if (intent.developer in
                        developers
                    ) {
                        emptyList()
                    } else {
                        listOf(intent.developer)
                    }
                )
            }

            is BuyIntent.SheetDeveloperQueryChanged -> setState {
                copy(sheet = sheet?.copy(developerQuery = intent.query))
            }
        }
    }

    // The sheet starts from what the list shows now; the budget sliders keep their last values even when off.
    private fun openSheet() {
        val current = currentState
        val draft = FilterSheet(
            filters = current.filters,
            budgetOn = current.budget != null,
            budget = current.budget ?: lastBudget
        )
        setState { copy(sheet = draft.copy(matchCount = matchesFor(draft).size)) }
    }

    private fun applySheet() {
        val draft = currentState.sheet ?: return
        lastBudget = draft.budget
        update {
            copy(
                filters = draft.filters,
                budget = draft.budget.takeIf {
                    draft.budgetOn
                },
                sheet = null
            )
        }
    }

    private fun editSheetFilters(change: UnitFilters.() -> UnitFilters) = editSheet {
        copy(filters = filters.change())
    }

    private fun editSheet(change: FilterSheet.() -> FilterSheet) {
        val draft = currentState.sheet?.change() ?: return
        setState { copy(sheet = draft.copy(matchCount = matchesFor(draft).size)) }
    }

    private fun matchesFor(draft: FilterSheet): List<UnitListing> = matches(
        draft.filters,
        draft.budget.takeIf {
            draft.budgetOn
        },
        currentState.query,
        currentState.sort
    )

    private fun matches(
        filters: UnitFilters,
        budget: Budget?,
        query: String,
        sort: UnitSort
    ): List<UnitListing> = units.filterAndSort(filters.copy(query = query), sort)
        .let { list -> budget?.let { b -> list.filter { it.fitsBudget(b) } } ?: list }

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
                            options = lookups?.let {
                                FilterOptions(
                                    it.regions,
                                    it.subAreaNames,
                                    it.categories,
                                    it.developers
                                )
                            } ?: FilterOptions(),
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
            ).also { search.budget?.let { lastBudget = it } }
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
            val matches = matches(filters, budget, query, sort)
            copy(
                results = matches,
                shown = matches.size.coerceAtMost(BUY_PAGE_SIZE),
                activeFilters = activeFilters(filters, budget, lookups, units)
            )
        }
    }
}

/** Adds [item] when absent, removes it when present (multi-select chips). */
private fun <T> List<T>.toggle(item: T): List<T> = if (item in this) this - item else this + item
