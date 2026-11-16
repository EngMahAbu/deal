package com.korashigroup.deal.feature.menu.ui

import com.korashigroup.deal.core.model.User

/**
 * The drawer's rows in the website's order:
 * Home, List your unit, Swap, Buy, Rights & duties, Contact, Market Comparisons, Saved, My account, Offers, About us.
 */
enum class MenuItem {
    Home,
    ListUnit,
    Swap,
    Buy,
    Protection,
    Contact,
    Comparisons,
    Saved,
    MyAccount,
    Offers,
    About
}

/** [user] is null when signed out: the account card becomes "Sign in with your mobile". */
data class MenuState(val user: User? = null, val showContactDialog: Boolean = false)

sealed interface MenuIntent {
    data class ItemClicked(val item: MenuItem) : MenuIntent

    data object CloseClicked : MenuIntent

    data object SignInClicked : MenuIntent

    data object LogoutClicked : MenuIntent

    data object WhatsAppClicked : MenuIntent

    data object CallClicked : MenuIntent

    data object ContactDialogDismissed : MenuIntent

    /** The language pill; [current] is the app language now ("ar" or "en"), so the other one is chosen. */
    data class LanguageClicked(val current: String) : MenuIntent
}

sealed interface MenuEffect {
    /** Leave the drawer and open [item]'s screen. */
    data class Open(val item: MenuItem) : MenuEffect

    data object Close : MenuEffect

    data object OpenLogin : MenuEffect

    data object OpenWhatsApp : MenuEffect

    data object DialHotline : MenuEffect

    /** Restart the UI in [language] ("ar" or "en"). */
    data class SwitchLanguage(val language: String) : MenuEffect
}
