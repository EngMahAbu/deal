package com.korashigroup.deal.feature.sell.ui

import com.korashigroup.deal.core.ui.MviViewModel
import com.korashigroup.deal.core.util.MobileNumber
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * The Sell tab's form. The fields start empty even when signed in, as on iOS (the website prefills them). Steps
 * move locally for now: the website saves a server draft on every Next (`POST /api/sell-requests?draft=true`),
 * which joins with the unit, money and photos steps.
 */
@HiltViewModel
class SellViewModel @Inject constructor() :
    MviViewModel<SellState, SellIntent, SellEffect>(SellState()) {
    override fun onIntent(intent: SellIntent) {
        when (intent) {
            is SellIntent.NameChanged -> setState { copy(ownerName = intent.value) }

            is SellIntent.MobileChanged ->
                setState { copy(ownerMobile = MobileNumber.normalize(intent.value)) }

            SellIntent.NextClicked -> next()

            SellIntent.BackClicked -> SellStep.entries.getOrNull(
                currentState.step.ordinal - 1
            )?.let(::goTo)

            is SellIntent.StepClicked -> if (intent.step < currentState.step) goTo(intent.step)

            SellIntent.WhatsAppClicked -> sendEffect(SellEffect.OpenWhatsApp)
        }
    }

    private fun next() {
        val missing = missingIn(currentState)
        if (missing.isNotEmpty()) {
            setState { copy(missing = missing) }
            sendEffect(SellEffect.ScrollToForm)
        } else {
            SellStep.entries.getOrNull(currentState.step.ordinal + 1)?.let(::goTo)
        }
    }

    private fun goTo(step: SellStep) {
        setState { copy(step = step, missing = emptyList()) }
        sendEffect(SellEffect.ScrollToForm)
    }

    private fun missingIn(state: SellState): List<SellMissing> = when (state.step) {
        SellStep.Details -> buildList {
            if (state.ownerName.isBlank()) add(SellMissing.Name)
            if (!MobileNumber.isValid(state.ownerMobile)) add(SellMissing.Mobile)
        }

        else -> emptyList()
    }
}
