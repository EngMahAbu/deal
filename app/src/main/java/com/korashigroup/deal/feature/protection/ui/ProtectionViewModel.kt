package com.korashigroup.deal.feature.protection.ui

import androidx.lifecycle.SavedStateHandle
import com.korashigroup.deal.core.ui.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/** Key of `ProtectionRoute.buyer` in the saved state: type-safe routes store arguments under their property names. */
internal const val PROTECTION_BUYER_ARG = "buyer"

/** "Your protection": static rules, so the state is only which side's rules are showing. */
@HiltViewModel
class ProtectionViewModel @Inject constructor(savedStateHandle: SavedStateHandle) :
    MviViewModel<ProtectionState, ProtectionIntent, ProtectionEffect>(
        ProtectionState(
            side = if (savedStateHandle.get<Boolean>(PROTECTION_BUYER_ARG) == true) {
                ProtectionSide.Buyer
            } else {
                ProtectionSide.Seller
            }
        )
    ) {
    override fun onIntent(intent: ProtectionIntent) {
        when (intent) {
            is ProtectionIntent.SideSelected -> setState { copy(side = intent.side) }

            is ProtectionIntent.RulesClicked -> {
                setState { copy(side = intent.side) }
                sendEffect(ProtectionEffect.ScrollToRules)
            }

            ProtectionIntent.TermsClicked -> sendEffect(ProtectionEffect.OpenTerms)

            ProtectionIntent.WhatsAppClicked -> sendEffect(ProtectionEffect.OpenWhatsApp)

            ProtectionIntent.MainActionClicked -> sendEffect(
                when (currentState.side) {
                    ProtectionSide.Seller -> ProtectionEffect.OpenSell
                    ProtectionSide.Buyer -> ProtectionEffect.OpenBuy
                }
            )
        }
    }
}
