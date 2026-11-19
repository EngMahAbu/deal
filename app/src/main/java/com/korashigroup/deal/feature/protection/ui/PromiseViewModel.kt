package com.korashigroup.deal.feature.protection.ui

import androidx.lifecycle.SavedStateHandle
import com.korashigroup.deal.core.ui.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PromiseViewModel @Inject constructor(savedStateHandle: SavedStateHandle) :
    MviViewModel<PromiseState, PromiseIntent, PromiseEffect>(
        PromiseState(tab = parseInitialTab(savedStateHandle))
    ) {
    override fun onIntent(intent: PromiseIntent) {
        when (intent) {
            is PromiseIntent.TabSelected -> setState { copy(tab = intent.tab) }
            PromiseIntent.RulesClicked -> sendEffect(PromiseEffect.OpenRules(currentState.tab))
            PromiseIntent.WhatsAppClicked -> sendEffect(PromiseEffect.OpenWhatsApp)
        }
    }

    companion object {
        internal fun parseInitialTab(savedStateHandle: SavedStateHandle): ProtectionTab {
            val tabArg = savedStateHandle.get<String>(PROTECTION_TAB_ARG)
            return when (tabArg?.lowercase()) {
                "sell", "seller" -> ProtectionTab.Sell
                "swap" -> ProtectionTab.Swap
                "buy", "buyer" -> ProtectionTab.Buy
                else -> ProtectionTab.Buy
            }
        }
    }
}
