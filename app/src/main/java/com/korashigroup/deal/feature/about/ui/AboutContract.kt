package com.korashigroup.deal.feature.about.ui

/** "About us" is static text, so its state carries nothing; it exists to keep the screen on the MVI contract. */
data object AboutState

sealed interface AboutIntent {
    /** The three "What do we do?" cards, which open the matching tab like the website's cards. */
    data object SellersClicked : AboutIntent

    data object BuyersClicked : AboutIntent

    data object SwappersClicked : AboutIntent

    data object FullRulesClicked : AboutIntent

    data object WhatsAppClicked : AboutIntent

    data object HotlineClicked : AboutIntent
}

sealed interface AboutEffect {
    data object OpenSell : AboutEffect

    data object OpenBuy : AboutEffect

    data object OpenSwap : AboutEffect

    data object OpenRules : AboutEffect

    data object OpenWhatsApp : AboutEffect

    data object DialHotline : AboutEffect
}
