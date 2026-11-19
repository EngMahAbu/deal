package com.korashigroup.deal.feature.legal.ui

/**
 * UI State for Privacy Policy screen matching website component M5.
 */
data class PrivacyState(val isContentsExpanded: Boolean = false)

sealed interface PrivacyIntent {
    data object ToggleContents : PrivacyIntent
    data class SectionClicked(val index: Int) : PrivacyIntent
    data object WhatsAppClicked : PrivacyIntent
    data object HotlineClicked : PrivacyIntent
}

sealed interface PrivacyEffect {
    data class ScrollToSection(val index: Int) : PrivacyEffect
    data class OpenWhatsApp(val url: String) : PrivacyEffect
    data class DialHotline(val uri: String) : PrivacyEffect
}
