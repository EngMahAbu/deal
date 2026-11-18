package com.korashigroup.deal.feature.legal.ui

data class TermsState(val isContentsExpanded: Boolean = false)

sealed interface TermsIntent {
    data object ToggleContents : TermsIntent
    data class SectionClicked(val index: Int) : TermsIntent
    data object WhatsAppClicked : TermsIntent
    data object HotlineClicked : TermsIntent
    data object OpenRulesClicked : TermsIntent
}

sealed interface TermsEffect {
    data class ScrollToSection(val index: Int) : TermsEffect
    data class OpenWhatsApp(val url: String) : TermsEffect
    data class DialHotline(val uri: String) : TermsEffect
    data object NavigateToRules : TermsEffect
}
