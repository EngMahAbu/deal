package com.korashigroup.deal.feature.home.ui

import androidx.lifecycle.SavedStateHandle
import com.korashigroup.deal.core.ui.MviViewModel

// No dependencies yet, so the default factory builds it (SavedStateHandle only); it moves to Hilt when Home
// starts reading units in part 2.
class HomeViewModel(private val savedStateHandle: SavedStateHandle) :
    MviViewModel<HomeState, HomeIntent, HomeEffect>(
        HomeState(tab = savedStateHandle.get<HomeTab>(KEY_TAB) ?: HomeTab.Buy)
    ) {
    override fun onIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.TabSelected -> {
                // Kept across process death, like the website remembers the last tab.
                savedStateHandle[KEY_TAB] = intent.tab
                setState { copy(tab = intent.tab) }
            }

            HomeIntent.SeeAllDealsClicked -> sendEffect(HomeEffect.OpenBuy)

            HomeIntent.SellerRulesClicked -> sendEffect(HomeEffect.OpenSellerRules)

            HomeIntent.BuyerRulesClicked -> sendEffect(HomeEffect.OpenBuyerRules)

            HomeIntent.VerifyUnitClicked -> sendEffect(HomeEffect.OpenVerifyUnit)
        }
    }

    private companion object {
        const val KEY_TAB = "home_tab"
    }
}
