package com.korashigroup.deal.feature.protection.ui

import androidx.lifecycle.SavedStateHandle
import com.korashigroup.deal.core.ui.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/** Key of `ProtectionRoute.buyer` in the saved state. */
internal const val PROTECTION_BUYER_ARG = "buyer"

/** Key of `ProtectionRoute.tab` in the saved state. */
internal const val PROTECTION_TAB_ARG = "tab"

/** "Your protection": static rules, with top 3 tabs (Buy, Sell, Swap). */
@HiltViewModel
class ProtectionViewModel @Inject constructor(savedStateHandle: SavedStateHandle) :
    MviViewModel<ProtectionState, ProtectionIntent, ProtectionEffect>(
        ProtectionState(
            tab = parseInitialTab(savedStateHandle)
        )
    ) {
    override fun onIntent(intent: ProtectionIntent) {
        when (intent) {
            is ProtectionIntent.TabSelected -> setState { copy(tab = intent.tab) }

            is ProtectionIntent.RulesClicked -> {
                setState { copy(tab = intent.tab) }
                sendEffect(ProtectionEffect.ScrollToRules)
            }

            ProtectionIntent.TermsClicked -> sendEffect(
                ProtectionEffect.OpenPromise(currentState.tab)
            )

            ProtectionIntent.WhatsAppClicked -> sendEffect(ProtectionEffect.OpenWhatsApp)

            ProtectionIntent.MainActionClicked -> sendEffect(
                when (currentState.tab) {
                    ProtectionTab.Buy -> ProtectionEffect.OpenBuy
                    ProtectionTab.Sell -> ProtectionEffect.OpenSell
                    ProtectionTab.Swap -> ProtectionEffect.OpenSwap
                }
            )
        }
    }

    companion object {
        internal fun parseInitialTab(savedStateHandle: SavedStateHandle): ProtectionTab {
            val tabArg = savedStateHandle.get<String>(PROTECTION_TAB_ARG)
            if (tabArg != null) {
                return when (tabArg.lowercase()) {
                    "sell", "seller" -> ProtectionTab.Sell
                    "swap" -> ProtectionTab.Swap
                    "buy", "buyer" -> ProtectionTab.Buy
                    else -> ProtectionTab.Buy
                }
            }
            return if (savedStateHandle.get<Boolean>(PROTECTION_BUYER_ARG) == true) {
                ProtectionTab.Buy
            } else if (savedStateHandle.contains(PROTECTION_BUYER_ARG)) {
                ProtectionTab.Sell
            } else {
                ProtectionTab.Buy
            }
        }
    }
}
