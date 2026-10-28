package com.korashigroup.deal.feature.menu.ui

import com.korashigroup.deal.core.model.User

/**
 * The drawer's rows, in the iOS order (IMG_0928–0930), complete so the drawer needs no later changes (owner,
 * 2026-10-28). Rows whose screens are not built yet open placeholder pages.
 */
enum class MenuItem {
    Home,
    ListUnit,
    Swap,
    Buy,
    Protection,
    Contact,
    Comparisons,
    Offers,
    Saved,
    MyAccount,
    Faq,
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
    /** Leave the drawer and open [item]'s screen; Contact never comes here, it opens the call dialog. */
    data class Open(val item: MenuItem) : MenuEffect

    data object Close : MenuEffect

    data object OpenLogin : MenuEffect

    data object OpenWhatsApp : MenuEffect

    data object DialHotline : MenuEffect

    /** Restart the UI in [language] ("ar" or "en"). */
    data class SwitchLanguage(val language: String) : MenuEffect
}
