package com.korashigroup.deal.feature.inquiries.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.core.data.units.UnitsRepository
import com.korashigroup.deal.core.model.similarUnits
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.ui.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** How long "Copied" stays on the copy button, as on the website. */
private const val COPIED_MILLIS = 2_000L

/**
 * The confirmation shown after a request is sent (website component `R5`). For a viewing or a swap it loads the
 * unit, and for a viewing also three similar units. A unit that fails to load just leaves its card out.
 */
@HiltViewModel
class ThanksViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val unitsRepository: UnitsRepository
) : MviViewModel<ThanksState, ThanksIntent, ThanksEffect>(
    ThanksState(
        kind = ThanksKind.fromId(savedStateHandle.get<String>(THANKS_KIND_ARG)),
        inquiryId = savedStateHandle.get<String>(THANKS_INQUIRY_ID_ARG)?.takeIf { it.isNotBlank() },
        referenceCode = savedStateHandle.get<String>(THANKS_REFERENCE_ARG)?.takeIf {
            it.isNotBlank()
        }
    )
) {
    init {
        val unitId = savedStateHandle.get<String>(THANKS_UNIT_ID_ARG)
        val kind = currentState.kind
        if (!unitId.isNullOrBlank() && (kind == ThanksKind.VIEWING || kind == ThanksKind.SWAP)) {
            loadUnit(unitId, withSuggestions = kind == ThanksKind.VIEWING)
        }
    }

    override fun onIntent(intent: ThanksIntent) {
        when (intent) {
            ThanksIntent.BrowseClicked -> sendEffect(ThanksEffect.OpenBuy)

            ThanksIntent.ListUnitClicked -> sendEffect(ThanksEffect.OpenSell)

            ThanksIntent.HomeClicked -> sendEffect(ThanksEffect.OpenHome)

            ThanksIntent.CompleteDetailsClicked ->
                currentState.referenceCode?.let { sendEffect(ThanksEffect.OpenSellRequest(it)) }

            ThanksIntent.SwapInsteadClicked -> sendEffect(ThanksEffect.OpenSwap)

            ThanksIntent.WhatsAppClicked -> sendEffect(ThanksEffect.OpenWhatsApp)

            is ThanksIntent.UnitClicked -> sendEffect(ThanksEffect.OpenUnit(intent.unitId))

            ThanksIntent.CopyCodeClicked -> copyCode()
        }
    }

    private fun copyCode() {
        val code = currentState.referenceCode ?: return
        sendEffect(ThanksEffect.CopyCode(code))
        setState { copy(copied = true) }
        viewModelScope.launch {
            delay(COPIED_MILLIS)
            setState { copy(copied = false) }
        }
    }

    private fun loadUnit(unitId: String, withSuggestions: Boolean) {
        viewModelScope.launch {
            val unit =
                (unitsRepository.getUnit(unitId) as? ApiResult.Success)?.data ?: return@launch
            setState { copy(unit = unit) }
            if (!withSuggestions) return@launch
            val all = (unitsRepository.getAllUnits() as? ApiResult.Success)?.data ?: return@launch
            setState { copy(suggestions = unit.similarUnits(all)) }
        }
    }
}
