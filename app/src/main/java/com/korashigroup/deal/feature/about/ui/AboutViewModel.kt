package com.korashigroup.deal.feature.about.ui

import com.korashigroup.deal.core.ui.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/** "About us": every tap leaves the page, so each intent becomes one effect. */
@HiltViewModel
class AboutViewModel @Inject constructor() :
    MviViewModel<AboutState, AboutIntent, AboutEffect>(AboutState) {
    override fun onIntent(intent: AboutIntent) {
        sendEffect(
            when (intent) {
                AboutIntent.SellersClicked -> AboutEffect.OpenSell
                AboutIntent.BuyersClicked -> AboutEffect.OpenBuy
                AboutIntent.SwappersClicked -> AboutEffect.OpenSwap
                AboutIntent.FullRulesClicked -> AboutEffect.OpenRules
                AboutIntent.WhatsAppClicked -> AboutEffect.OpenWhatsApp
                AboutIntent.HotlineClicked -> AboutEffect.DialHotline
            }
        )
    }
}
