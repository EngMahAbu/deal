package com.korashigroup.deal.feature.protection.ui

/** Whose rules the page lists: [Buy], [Sell], [Swap]. */
enum class ProtectionTab { Buy, Sell, Swap }

data class ProtectionState(val tab: ProtectionTab = ProtectionTab.Buy)

sealed interface ProtectionIntent {
    data class TabSelected(val tab: ProtectionTab) : ProtectionIntent

    data class RulesClicked(val tab: ProtectionTab) : ProtectionIntent

    data object TermsClicked : ProtectionIntent

    data object WhatsAppClicked : ProtectionIntent

    /** "Browse units" for buy, "List your unit" for sell, "Swap your unit" for swap. */
    data object MainActionClicked : ProtectionIntent
}

sealed interface ProtectionEffect {
    data object ScrollToRules : ProtectionEffect

    data class OpenPromise(val tab: ProtectionTab) : ProtectionEffect

    data object OpenTerms : ProtectionEffect

    data object OpenWhatsApp : ProtectionEffect

    data object OpenSell : ProtectionEffect

    data object OpenBuy : ProtectionEffect

    data object OpenSwap : ProtectionEffect
}
