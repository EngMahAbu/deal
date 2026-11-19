package com.korashigroup.deal.feature.swap.ui

import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.R
import com.korashigroup.deal.core.data.compare.CompareRepository
import com.korashigroup.deal.core.data.favorites.FavoritesRepository
import com.korashigroup.deal.core.data.lookups.LookupsRepository
import com.korashigroup.deal.core.data.session.SessionRepository
import com.korashigroup.deal.core.data.units.UnitsRepository
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.core.network.onFailure
import com.korashigroup.deal.core.ui.MviViewModel
import com.korashigroup.deal.core.util.MobileNumber
import com.korashigroup.deal.feature.swap.domain.MyUnit
import com.korashigroup.deal.feature.swap.domain.SwapRepository
import com.korashigroup.deal.feature.swap.domain.SwapRequest
import com.korashigroup.deal.feature.swap.domain.SwapWish
import com.korashigroup.deal.feature.swap.domain.swapMatches
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** The lookups category whose types count as "Any home". */
private const val RESIDENTIAL = "سكني"

// Long enough for any real amount, short enough never to overflow a Long.
private const val MAX_DIGITS = 12

@HiltViewModel
class SwapViewModel @Inject constructor(
    private val unitsRepository: UnitsRepository,
    private val lookupsRepository: LookupsRepository,
    private val favoritesRepository: FavoritesRepository,
    private val sessionRepository: SessionRepository,
    private val swapRepository: SwapRepository,
    private val compareRepository: CompareRepository
) : MviViewModel<SwapState, SwapIntent, SwapEffect>(SwapState()) {
    private var units: List<UnitListing> = emptyList()
    private var residentialTypes: Set<String> = emptySet()

    init {
        load()
        viewModelScope.launch {
            favoritesRepository.savedIds.collect { ids -> setState { copy(savedIds = ids) } }
        }
        viewModelScope.launch {
            compareRepository.compareIds.collect { ids -> setState { copy(compareIds = ids) } }
        }
    }

    override fun onIntent(intent: SwapIntent) {
        when (intent) {
            SwapIntent.Retry -> load()

            is SwapIntent.PaidChanged -> updateMine { copy(paid = amount(intent.text)) }

            is SwapIntent.MonthlyChanged -> updateMine { copy(monthly = amount(intent.text)) }

            is SwapIntent.PriceChanged -> updateMine { copy(price = amount(intent.text)) }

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

            is SwapIntent.CompareClicked -> viewModelScope.launch {
                val added = compareRepository.toggleCompare(intent.unitId)
                if (!added) {
                    sendEffect(SwapEffect.ShowToast(R.string.compare_max_reached))
                }
            }

            SwapIntent.WhatsAppClicked -> sendEffect(SwapEffect.OpenWhatsApp)

            is SwapIntent.RequestClicked -> openRequest(intent.unitId)

            SwapIntent.RequestDismissed -> setState { copy(request = null) }

            is SwapIntent.NameChanged -> updateRequest { copy(name = intent.value) }

            is SwapIntent.MobileChanged ->
                updateRequest { copy(mobile = MobileNumber.normalize(intent.value)) }

            SwapIntent.SendClicked -> send()
        }
    }

    // The website asks for sign-in before the sheet opens, then fills in the user's name and number.
    private fun openRequest(unitId: String) {
        val match = currentState.matches.firstOrNull { it.unit.id == unitId } ?: return
        viewModelScope.launch {
            val user = sessionRepository.currentUser.first()
            if (user == null) {
                sendEffect(SwapEffect.OpenLogin)
                return@launch
            }
            setState {
                copy(
                    request = SwapRequestForm(
                        match = match,
                        name = user.fullName,
                        mobile = MobileNumber.normalize(user.phone)
                    )
                )
            }
        }
    }

    private fun updateRequest(change: SwapRequestForm.() -> SwapRequestForm) {
        setState { copy(request = request?.change()) }
    }

    private fun send() {
        val form = currentState.request ?: return
        if (form.isSending) return
        if (form.nameMissing || form.mobileInvalid) {
            updateRequest { copy(showErrors = true) }
            return
        }
        val unitId = form.match.unit.id.toIntOrNull() ?: return
        updateRequest { copy(showErrors = true, isSending = true, sendError = null) }
        viewModelScope.launch {
            val result = swapRepository.requestSwap(
                SwapRequest(unitId, form.name.trim(), form.mobile, currentState.mine)
            )
            when (result) {
                is ApiResult.Success -> {
                    setState { copy(request = null) }
                    sendEffect(SwapEffect.OpenThanks(result.data, form.match.unit.id))
                }

                is ApiResult.Failure ->
                    updateRequest { copy(isSending = false, sendError = result.error) }
            }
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
