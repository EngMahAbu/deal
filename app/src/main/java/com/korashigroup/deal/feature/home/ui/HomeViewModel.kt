package com.korashigroup.deal.feature.home.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.R
import com.korashigroup.deal.core.data.compare.CompareRepository
import com.korashigroup.deal.core.data.favorites.FavoritesRepository
import com.korashigroup.deal.core.data.lookups.LookupsRepository
import com.korashigroup.deal.core.data.units.BuySearchRequests
import com.korashigroup.deal.core.data.units.UnitsRepository
import com.korashigroup.deal.core.model.Budget
import com.korashigroup.deal.core.model.BuySearch
import com.korashigroup.deal.core.model.CancellationEstimate
import com.korashigroup.deal.core.model.DELIVERY_READY_NOW
import com.korashigroup.deal.core.model.SubArea
import com.korashigroup.deal.core.model.UnitFilters
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.model.UnitSort
import com.korashigroup.deal.core.model.fitsBudget
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.core.network.onFailure
import com.korashigroup.deal.core.ui.MviViewModel
import com.korashigroup.deal.feature.home.domain.OffersFilter
import com.korashigroup.deal.feature.home.domain.budgetMatches
import com.korashigroup.deal.feature.home.domain.discountedUnits
import com.korashigroup.deal.feature.home.domain.offersView
import com.korashigroup.deal.feature.home.domain.regionDeals
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val unitsRepository: UnitsRepository,
    private val lookupsRepository: LookupsRepository,
    private val buySearchRequests: BuySearchRequests,
    private val favoritesRepository: FavoritesRepository,
    private val compareRepository: CompareRepository
) : MviViewModel<HomeState, HomeIntent, HomeEffect>(
    HomeState(tab = savedStateHandle.get<HomeTab>(KEY_TAB) ?: HomeTab.Buy)
) {
    private var units: List<UnitListing> = emptyList()

    // Sub-areas of the region picked in the offers dropdown, from the locations API.
    private var offersSubAreas: List<SubArea>? = null

    init {
        load()
        viewModelScope.launch {
            favoritesRepository.savedIds.collect { ids -> setState { copy(savedIds = ids) } }
        }
        viewModelScope.launch {
            compareRepository.compareIds.collect { ids -> setState { copy(compareIds = ids) } }
        }
    }

    override fun onIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.TabSelected -> {
                // Kept across process death, like the website remembers the last tab.
                savedStateHandle[KEY_TAB] = intent.tab
                setState { copy(tab = intent.tab) }
            }

            HomeIntent.Retry -> load()

            is HomeIntent.QueryChanged -> updateQuickSearch { copy(query = intent.query) }

            is HomeIntent.QuickRegionPicked -> pickQuickRegion(intent.regionId)

            is HomeIntent.QuickSubAreaPicked -> updateQuickSearch {
                copy(subAreaId = intent.subAreaId)
            }

            // As on the website, a new activity resets the unit type.
            is HomeIntent.QuickCategoryPicked -> updateQuickSearch {
                copy(category = intent.category, type = null)
            }

            is HomeIntent.QuickTypePicked -> updateQuickSearch { copy(type = intent.type) }

            is HomeIntent.QuickCashChanged -> updateQuickSearch { copy(cash = intent.cash) }

            is HomeIntent.QuickMonthlyChanged -> updateQuickSearch {
                copy(monthly = intent.monthly)
            }

            is HomeIntent.FaqQuestionClicked -> setState {
                copy(
                    buy = buy.copy(
                        faqExpanded = intent.index.takeIf { it != buy.faqExpanded }
                    )
                )
            }

            HomeIntent.SearchClicked -> openBuy(quickSearchRequest())

            is HomeIntent.QuickChipClicked -> openBuy(intent.chip.search())

            is HomeIntent.RegionClicked -> openBuy(
                BuySearch(UnitFilters(regionIds = listOf(intent.regionId)))
            )

            is HomeIntent.CashChanged -> updateBudget(
                currentState.buy.budget.copy(cash = intent.cash)
            )

            is HomeIntent.MonthlyChanged -> updateBudget(
                currentState.buy.budget.copy(monthly = intent.monthly)
            )

            HomeIntent.ShowBudgetUnitsClicked -> openBuy(
                BuySearch(budget = currentState.buy.budget)
            )

            HomeIntent.DiscountedClicked -> openBuy(
                BuySearch(UnitFilters(discounted = true), UnitSort.DEALS)
            )

            is HomeIntent.OffersRegionPicked -> pickOffersRegion(intent.region)

            // As on the website, a new location keeps the activity and resets only the unit type.
            is HomeIntent.OffersSubAreaPicked ->
                updateOffers(
                    currentState.buy.offersFilter.copy(subArea = intent.subArea, type = null)
                )

            is HomeIntent.OffersCategoryPicked ->
                updateOffers(
                    currentState.buy.offersFilter.copy(category = intent.category, type = null)
                )

            is HomeIntent.OffersTypePicked -> updateOffers(
                currentState.buy.offersFilter.copy(type = intent.type)
            )

            HomeIntent.SeeAllUnitsClicked, HomeIntent.SeeAllDealsClicked -> openBuy(BuySearch())

            is HomeIntent.UnitClicked -> sendEffect(HomeEffect.OpenUnit(intent.unitId))

            is HomeIntent.FavouriteClicked -> viewModelScope.launch {
                favoritesRepository.toggle(intent.unitId).onFailure { error ->
                    if (error == DataError.Unauthorized) sendEffect(HomeEffect.OpenLogin)
                }
            }

            is HomeIntent.CompareClicked -> viewModelScope.launch {
                val added = compareRepository.toggleCompare(intent.unitId)
                if (!added) {
                    sendEffect(HomeEffect.ShowToast(R.string.compare_max_reached))
                }
            }

            HomeIntent.SellerRulesClicked -> sendEffect(HomeEffect.OpenSellerRules)

            HomeIntent.BuyerRulesClicked -> sendEffect(HomeEffect.OpenBuyerRules)

            HomeIntent.VerifyUnitClicked -> sendEffect(HomeEffect.OpenVerifyUnit)

            // Paid can't exceed the contract, as on the website (its slider max is the contract price).
            is HomeIntent.SellContractChanged -> setState {
                copy(
                    sell = CancellationEstimate(
                        intent.contract,
                        sell.paid.coerceAtMost(intent.contract)
                    )
                )
            }

            is HomeIntent.SellPaidChanged -> setState {
                copy(sell = sell.copy(paid = intent.paid.coerceAtMost(sell.contract)))
            }

            HomeIntent.ListUnitClicked -> sendEffect(HomeEffect.OpenSellTab)

            HomeIntent.StatementClicked -> sendEffect(HomeEffect.OpenStatementRequest)

            HomeIntent.HotlineClicked -> sendEffect(HomeEffect.DialHotline)

            HomeIntent.WhatsAppClicked -> sendEffect(HomeEffect.OpenWhatsApp)

            HomeIntent.ShareEstimateClicked -> sendEffect(
                HomeEffect.ShareEstimate(currentState.sell)
            )

            HomeIntent.SwapClicked -> sendEffect(HomeEffect.OpenSwapTab)
        }
    }

    private fun load() {
        setState { copy(buy = buy.copy(isLoading = true, error = null)) }
        viewModelScope.launch {
            val lookupsCall = async { lookupsRepository.getLookups() }
            val unitsCall = async { unitsRepository.getAllUnits() }
            val lookups = lookupsCall.await()
            val allUnits = unitsCall.await()
            when {
                allUnits is ApiResult.Failure ->
                    setState { copy(buy = buy.copy(isLoading = false, error = allUnits.error)) }

                lookups is ApiResult.Failure ->
                    setState { copy(buy = buy.copy(isLoading = false, error = lookups.error)) }

                allUnits is ApiResult.Success && lookups is ApiResult.Success -> {
                    units = allUnits.data
                    setState {
                        copy(
                            buy = buy.copy(
                                isLoading = false,
                                regions = lookups.data.regions,
                                categories = lookups.data.categories,
                                regionDeals = regionDeals(units, lookups.data.regions),
                                discountedCount = discountedUnits(units).size
                            ),
                            swapUnits = units.filter { it.terms.eligibleForSwap }
                        )
                    }
                    recompute()
                }
            }
        }
    }

    private fun updateQuickSearch(change: QuickSearch.() -> QuickSearch) {
        setState { copy(buy = buy.copy(quickSearch = buy.quickSearch.change())) }
    }

    // As on the website, a new region resets the sub-area and loads that region's sub-areas for the second dropdown.
    private fun pickQuickRegion(regionId: Int?) {
        setState {
            copy(
                buy = buy.copy(
                    quickSearch = buy.quickSearch.copy(regionId = regionId, subAreaId = null),
                    quickSubAreas = emptyList()
                )
            )
        }
        if (regionId == null) return
        viewModelScope.launch {
            val subAreas = lookupsRepository.getSubAreas(regionId)
            // Keep the list only if the user has not picked another region meanwhile.
            if (subAreas is ApiResult.Success &&
                currentState.buy.quickSearch.regionId == regionId
            ) {
                setState { copy(buy = buy.copy(quickSubAreas = subAreas.data)) }
            }
        }
    }

    private fun updateBudget(budget: Budget) {
        setState { copy(buy = buy.copy(budget = budget)) }
        recompute()
    }

    private fun updateOffers(filter: OffersFilter) {
        setState { copy(buy = buy.copy(offersFilter = filter)) }
        recompute()
    }

    private fun pickOffersRegion(region: String?) {
        offersSubAreas = null
        updateOffers(OffersFilter(region = region))
        val regionId = currentState.buy.regions.firstOrNull { it.name.ar == region }?.id ?: return
        viewModelScope.launch {
            val subAreas = lookupsRepository.getSubAreas(regionId)
            // Keep the list only if the user has not picked another region meanwhile.
            if (subAreas is ApiResult.Success && currentState.buy.offersFilter.region == region) {
                offersSubAreas = subAreas.data
                recompute()
            }
        }
    }

    /** Derived budget and offers figures, recomputed whenever units, the budget or the offers filter change. */
    private fun recompute() {
        setState {
            copy(
                buy = buy.copy(
                    budgetMatches = budgetMatches(units, buy.budget).size,
                    inBudgetIds = units.filter { it.fitsBudget(buy.budget) }.map { it.id }.toSet(),
                    offers = offersView(
                        units,
                        buy.budget,
                        buy.offersFilter,
                        buy.regions,
                        offersSubAreas,
                        buy.categories
                    )
                )
            )
        }
    }

    private fun quickSearchRequest(): BuySearch {
        val search = currentState.buy.quickSearch
        return BuySearch(
            UnitFilters(
                query = search.query.trim(),
                regionIds = listOfNotNull(search.regionId),
                subAreaIds = listOfNotNull(search.subAreaId),
                categories = listOfNotNull(search.category),
                types = listOfNotNull(search.type)
            ),
            budget = search.budget
        )
    }

    private fun openBuy(search: BuySearch) {
        buySearchRequests.request(search)
        sendEffect(HomeEffect.OpenBuy)
    }

    private companion object {
        const val KEY_TAB = "home_tab"
    }
}

/** The website's quick chips: top deals, ready now, lowest monthly. */
private fun QuickChip.search(): BuySearch = when (this) {
    QuickChip.TopDeals -> BuySearch(UnitFilters(discounted = true), UnitSort.DEALS)
    QuickChip.ReadyNow -> BuySearch(UnitFilters(delivery = listOf(DELIVERY_READY_NOW)))
    QuickChip.LowMonthly -> BuySearch(sort = UnitSort.MONTHLY)
}
