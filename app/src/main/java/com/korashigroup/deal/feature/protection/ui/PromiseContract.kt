package com.korashigroup.deal.feature.protection.ui

sealed interface PromiseIntent {
    data class TabSelected(val tab: ProtectionTab) : PromiseIntent

    data object RulesClicked : PromiseIntent

    data object WhatsAppClicked : PromiseIntent
}

sealed interface PromiseEffect {
    data class OpenRules(val tab: ProtectionTab) : PromiseEffect

    data object OpenWhatsApp : PromiseEffect
}

data class PromiseState(val tab: ProtectionTab = ProtectionTab.Buy)
