package com.korashigroup.deal.feature.units.ui.buy

import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.R
import com.korashigroup.deal.core.data.compare.CompareRepository
import com.korashigroup.deal.core.data.favorites.FavoritesRepository
import com.korashigroup.deal.core.data.inquiries.InquiriesRepository
import com.korashigroup.deal.core.data.lookups.LookupsRepository
import com.korashigroup.deal.core.data.session.SessionRepository
import com.korashigroup.deal.core.data.units.BuySearchRequests
import com.korashigroup.deal.core.data.units.UnitsRepository
import com.korashigroup.deal.core.model.Budget
import com.korashigroup.deal.core.model.BuySearch
import com.korashigroup.deal.core.model.Lookups
import com.korashigroup.deal.core.model.SearchAlertInquiry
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
import com.korashigroup.deal.core.util.MobileNumber
import com.korashigroup.deal.feature.units.domain.ActiveFilter
import com.korashigroup.deal.feature.units.domain.activeFilters
import com.korashigroup.deal.feature.units.domain.without
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** Buy: every unit, filtered and sorted on the phone with the website's rules (owner decision 2026-10-27). */
@HiltViewModel
class BuyViewModel @Inject constructor(
    private val unitsRepository: UnitsRepository,
    private val lookupsRepository: LookupsRepository,
    private val buySearchRequests: BuySearchRequests,
    private val favoritesRepository: FavoritesRepository,
    private val sessionRepository: SessionRepository,
    private val inquiriesRepository: InquiriesRepository,
    private val compareRepository: CompareRepository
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
        viewModelScope.launch {
            compareRepository.compareIds.collect { ids -> setState { copy(compareIds = ids) } }
        }
        viewModelScope.launch {
            sessionRepository.currentUser.collect { user ->
                setState {
                    copy(
                        user = user,
                        alertPhone = if (alertPhone.isBlank() &&
                            user != null
                        ) {
                            user.phone
                        } else {
                            alertPhone
                        }
                    )
                }
            }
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

            is BuyIntent.AlertPhoneChanged -> setState {
                copy(
                    alertPhone = MobileNumber.normalize(intent.phone),
                    alertPhoneErrorRes = null
                )
            }

            BuyIntent.SubmitAlertClicked -> submitAlert()

            BuyIntent.ResetAlert -> setState {
                copy(alertSuccess = false, alertErrorRes = null, alertPhoneErrorRes = null)
            }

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

            is BuyIntent.CompareClicked -> viewModelScope.launch {
                val added = compareRepository.toggleCompare(intent.unitId)
                if (!added) {
                    sendEffect(BuyEffect.ShowToast(R.string.compare_max_reached))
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
        setState {
            change().copy(
                alertSuccess = false,
                alertErrorRes = null,
                alertPhoneErrorRes = null
            )
        }
        recompute()
    }

    private fun submitAlert() {
        val rawPhone = currentState.alertPhone.trim()
        if (!MobileNumber.isValid(rawPhone)) {
            setState { copy(alertPhoneErrorRes = R.string.auth_error_mobile_invalid) }
            return
        }

        val summary = buildAlertSummary(currentState)
        val filtersJson = buildAlertFiltersJson(currentState)

        setState {
            copy(
                isSubmittingAlert = true,
                alertErrorRes = null,
                alertPhoneErrorRes = null
            )
        }

        viewModelScope.launch {
            val result = inquiriesRepository.submitSearchAlert(
                SearchAlertInquiry(
                    phone = rawPhone,
                    name = currentState.user?.fullName?.takeIf { it.isNotBlank() },
                    summary = summary,
                    filtersJson = filtersJson
                )
            )
            when (result) {
                is ApiResult.Success -> setState {
                    copy(
                        isSubmittingAlert = false,
                        alertSuccess = true,
                        alertErrorRes = null
                    )
                }

                is ApiResult.Failure -> setState {
                    copy(
                        isSubmittingAlert = false,
                        alertErrorRes = R.string.buy_alert_error
                    )
                }
            }
        }
    }

    private fun buildAlertSummary(state: BuyState): String = buildList {
        if (state.query.isNotBlank()) add(state.query.trim())
        state.activeFilters.forEach { filter ->
            when (filter) {
                is ActiveFilter.Region -> add(filter.name.ar)

                is ActiveFilter.SubArea -> add(filter.name.ar)

                is ActiveFilter.SubAreaName -> add(filter.name)

                is ActiveFilter.Category -> add(filter.name.ar)

                is ActiveFilter.Type -> add(filter.name.ar)

                is ActiveFilter.Developer -> add(filter.name)

                is ActiveFilter.Bedrooms -> add("${filter.count} غرف")

                is ActiveFilter.Area -> {
                    val min = filter.min?.let { "${it.toInt()}م" }
                    val max = filter.max?.let { "${it.toInt()}م" }
                    if (min != null && max != null) {
                        add("$min - $max")
                    } else if (min != null) {
                        add("من $min")
                    } else if (max != null) {
                        add("حتى $max")
                    }
                }

                is ActiveFilter.Price -> {
                    val min = filter.min?.let { "${it / 1_000_000.0}م" }
                    val max = filter.max?.let { "${it / 1_000_000.0}م" }
                    if (min != null && max != null) {
                        add("$min - $max ج.م")
                    } else if (min != null) {
                        add("من $min ج.م")
                    } else if (max != null) {
                        add("حتى $max ج.م")
                    }
                }

                is ActiveFilter.Delivery -> add(filter.name.ar)

                is ActiveFilter.Finishing -> add(filter.name.ar)

                is ActiveFilter.Frequency -> add(filter.name)

                is ActiveFilter.View -> add(filter.name)

                ActiveFilter.Negotiable -> add("قابل للتفاوض")

                ActiveFilter.Swappable -> add("قابل للتبديل")

                ActiveFilter.NoTransferFee -> add("بدون رسوم تنازل")

                ActiveFilter.NoPenalties -> add("بدون غرامات")

                is ActiveFilter.MaxMonthly -> add("قسط حتى ${filter.amount}")

                is ActiveFilter.InBudget -> add(
                    "كاش ${filter.budget.cash} / قسط ${filter.budget.monthly}"
                )

                is ActiveFilter.District -> add("حي ${filter.id}")
            }
        }
    }.ifEmpty { listOf("بحث عام") }.joinToString("، ")

    private fun buildAlertFiltersJson(state: BuyState): String {
        val f = state.filters
        val b = state.budget
        return buildJsonObject {
            if (state.query.isNotBlank()) put("query", state.query.trim())
            if (f.regionIds.isNotEmpty()) {
                put(
                    "regionIds",
                    buildJsonArray { f.regionIds.forEach { add(JsonPrimitive(it)) } }
                )
            }
            if (f.subAreas.isNotEmpty()) {
                put(
                    "subAreas",
                    buildJsonArray { f.subAreas.forEach { add(JsonPrimitive(it)) } }
                )
            }
            if (f.categories.isNotEmpty()) {
                put(
                    "categories",
                    buildJsonArray { f.categories.forEach { add(JsonPrimitive(it)) } }
                )
            }
            if (f.types.isNotEmpty()) {
                put(
                    "types",
                    buildJsonArray { f.types.forEach { add(JsonPrimitive(it)) } }
                )
            }
            if (f.developers.isNotEmpty()) {
                put(
                    "developers",
                    buildJsonArray { f.developers.forEach { add(JsonPrimitive(it)) } }
                )
            }
            f.bedrooms?.let { put("bedrooms", it) }
            f.areaMin?.let { put("areaMin", it) }
            f.areaMax?.let { put("areaMax", it) }
            f.priceMin?.let { put("priceMin", it) }
            f.priceMax?.let { put("priceMax", it) }
            if (f.discounted) put("discounted", true)
            if (f.negotiable) put("negotiable", true)
            b?.let {
                put(
                    "budget",
                    buildJsonObject {
                        put("cash", it.cash)
                        put("monthly", it.monthly)
                    }
                )
            }
            put("sort", state.sort.key)
        }.toString()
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
