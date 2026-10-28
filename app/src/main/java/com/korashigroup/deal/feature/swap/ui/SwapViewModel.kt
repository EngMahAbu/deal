package com.korashigroup.deal.feature.swap.ui

import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.core.data.favorites.FavoritesRepository
import com.korashigroup.deal.core.data.lookups.LookupsRepository
import com.korashigroup.deal.core.data.units.UnitsRepository
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.core.network.onFailure
import com.korashigroup.deal.core.ui.MviViewModel
import com.korashigroup.deal.feature.swap.domain.MyUnit
import com.korashigroup.deal.feature.swap.domain.SwapWish
import com.korashigroup.deal.feature.swap.domain.swapMatches
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

/** The lookups category whose types count as "Any home". */
private const val RESIDENTIAL = "سكني"

// Long enough for any real amount, short enough never to overflow a Long.
private const val MAX_DIGITS = 12

@HiltViewModel
class SwapViewModel @Inject constructor(
    private val unitsRepository: UnitsRepository,
    private val lookupsRepository: LookupsRepository,
    private val favoritesRepository: FavoritesRepository
) : MviViewModel<SwapState, SwapIntent, SwapEffect>(SwapState()) {
    private var units: List<UnitListing> = emptyList()
    private var residentialTypes: Set<String> = emptySet()

    init {
        load()
        viewModelScope.launch {
            favoritesRepository.savedIds.collect { ids -> setState { copy(savedIds = ids) } }
        }
    }

    override fun onIntent(intent: SwapIntent) {
        when (intent) {
            SwapIntent.Retry -> load()

            is SwapIntent.PaidChanged -> updateMine { copy(paid = amount(intent.text)) }

            is SwapIntent.MonthlyChanged -> updateMine { copy(monthly = amount(intent.text)) }

            is SwapIntent.ArrearsToggled -> updateMine { copy(hasArrears = intent.on) }

            is SwapIntent.ArrearsChanged -> updateMine { copy(arrears = amount(intent.text)) }

            is SwapIntent.LowerMonthlyToggled -> updateWish { copy(lowerMonthly = intent.on) }

            is SwapIntent.RegionPicked -> updateWish { copy(regionId = intent.regionId) }

            is SwapIntent.TypePicked -> updateWish { copy(type = intent.type) }

            is SwapIntent.UnitClicked -> sendEffect(SwapEffect.OpenUnit(intent.unitId))

            is SwapIntent.FavouriteClicked -> viewModelScope.launch {
                favoritesRepository.toggle(intent.unitId).onFailure { error ->
                    if (error == DataError.Unauthorized) sendEffect(SwapEffect.OpenLogin)
                }
            }

            SwapIntent.WhatsAppClicked -> sendEffect(SwapEffect.OpenWhatsApp)
        }
    }

    private fun load() {
        setState { copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val lookupsCall = async { lookupsRepository.getLookups() }
            val unitsCall = async { unitsRepository.getAllUnits() }
            val lookups = lookupsCall.await()
            val allUnits = unitsCall.await()
            when {
                allUnits is ApiResult.Failure ->
                    setState { copy(isLoading = false, error = allUnits.error) }

                lookups is ApiResult.Failure ->
                    setState { copy(isLoading = false, error = lookups.error) }

                allUnits is ApiResult.Success && lookups is ApiResult.Success -> {
                    units = allUnits.data
                    val categories = lookups.data.categories
                    residentialTypes = categories
                        .filter { it.name.ar == RESIDENTIAL }
                        .flatMap { category -> category.types.map { it.ar } }
                        .toSet()
                    setState {
                        copy(
                            isLoading = false,
                            regions = lookups.data.regions,
                            types = categories.flatMap { it.types }.distinctBy { it.ar }
                        )
                    }
                    recompute()
                }
            }
        }
    }

    private fun updateMine(change: MyUnit.() -> MyUnit) {
        setState { copy(mine = mine.change()) }
        recompute()
    }

    private fun updateWish(change: SwapWish.() -> SwapWish) {
        setState { copy(wish = wish.change()) }
        recompute()
    }

    private fun recompute() {
        setState { copy(matches = swapMatches(units, mine, wish, residentialTypes)) }
    }
}

private fun amount(text: String): Long =
    text.filter(Char::isDigit).take(MAX_DIGITS).toLongOrNull() ?: 0L
