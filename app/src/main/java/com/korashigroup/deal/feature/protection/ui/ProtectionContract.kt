package com.korashigroup.deal.feature.protection.ui

/** Whose rules the page lists: Seller rules opens it on [Seller], Buyer rules on [Buyer]. */
enum class ProtectionSide { Seller, Buyer }

data class ProtectionState(val side: ProtectionSide = ProtectionSide.Seller)

sealed interface ProtectionIntent {
    /** The "If you're selling / If you're buying" switch. */
    data class SideSelected(val side: ProtectionSide) : ProtectionIntent

    /** The Seller rules / Buyer rules buttons inside the page: pick the side and jump to its rules. */
    data class RulesClicked(val side: ProtectionSide) : ProtectionIntent

    data object TermsClicked : ProtectionIntent

    data object WhatsAppClicked : ProtectionIntent

    /** "List your unit" for sellers, "Browse units" for buyers. */
    data object MainActionClicked : ProtectionIntent
}

sealed interface ProtectionEffect {
    data object ScrollToRules : ProtectionEffect

    data object OpenTerms : ProtectionEffect

    data object OpenWhatsApp : ProtectionEffect

    data object OpenSell : ProtectionEffect

    data object OpenBuy : ProtectionEffect
}
