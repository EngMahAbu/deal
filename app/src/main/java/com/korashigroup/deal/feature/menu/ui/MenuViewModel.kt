package com.korashigroup.deal.feature.menu.ui

import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.core.data.session.SessionRepository
import com.korashigroup.deal.core.ui.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

/** The app drawer: follows the signed-in user for the account card and turns row taps into navigation. */
@HiltViewModel
class MenuViewModel @Inject constructor(private val sessionRepository: SessionRepository) :
    MviViewModel<MenuState, MenuIntent, MenuEffect>(MenuState()) {

    init {
        viewModelScope.launch {
            sessionRepository.currentUser.collect { user -> setState { copy(user = user) } }
        }
    }

    override fun onIntent(intent: MenuIntent) {
        when (intent) {
            is MenuIntent.ItemClicked -> if (intent.item == MenuItem.Contact) {
                setState { copy(showContactDialog = true) }
            } else {
                sendEffect(MenuEffect.Open(intent.item))
            }

            MenuIntent.CloseClicked -> sendEffect(MenuEffect.Close)

            MenuIntent.SignInClicked -> sendEffect(MenuEffect.OpenLogin)

            // The card swaps to "Sign in" once the session clears, so the drawer stays open.
            MenuIntent.LogoutClicked -> viewModelScope.launch { sessionRepository.logout() }

            MenuIntent.WhatsAppClicked -> sendEffect(MenuEffect.OpenWhatsApp)

            MenuIntent.CallClicked -> {
                setState { copy(showContactDialog = false) }
                sendEffect(MenuEffect.DialHotline)
            }

            MenuIntent.ContactDialogDismissed -> setState { copy(showContactDialog = false) }

            is MenuIntent.LanguageClicked -> sendEffect(
                MenuEffect.SwitchLanguage(if (intent.current == "en") "ar" else "en")
            )
        }
    }
}
