package com.korashigroup.deal.feature.home.ui

/** The top tabs on Home (iOS app): each one swaps the whole Home content. */
enum class HomeTab { Buy, Sell, Swap }

data class HomeState(val tab: HomeTab = HomeTab.Buy)

sealed interface HomeIntent {
    data class TabSelected(val tab: HomeTab) : HomeIntent

    data object SeeAllDealsClicked : HomeIntent

    data object SellerRulesClicked : HomeIntent

    data object BuyerRulesClicked : HomeIntent

    data object VerifyUnitClicked : HomeIntent
}

sealed interface HomeEffect {
    data object OpenBuy : HomeEffect

    data object OpenSellerRules : HomeEffect

    data object OpenBuyerRules : HomeEffect

    data object OpenVerifyUnit : HomeEffect
}
