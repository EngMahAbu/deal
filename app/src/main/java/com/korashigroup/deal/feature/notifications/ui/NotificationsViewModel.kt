package com.korashigroup.deal.feature.notifications.ui

import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.core.data.notifications.NotificationsRepository
import com.korashigroup.deal.core.data.session.SessionRepository
import com.korashigroup.deal.core.network.onFailure
import com.korashigroup.deal.core.ui.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val notificationsRepository: NotificationsRepository
) : MviViewModel<NotificationsState, NotificationsIntent, NotificationsEffect>(
    NotificationsState()
) {
    private var loadJob: Job? = null

    init {
        // The list itself comes from the shared inbox, which the header badge also reads.
        viewModelScope.launch {
            notificationsRepository.inbox.collect { inbox ->
                setState {
                    copy(inbox = inbox, loading = loading && inbox == null)
                }
            }
        }
        viewModelScope.launch {
            sessionRepository.currentUser.collect { user ->
                setState { copy(sessionChecked = true, signedIn = user != null) }
                if (user == null) {
                    loadJob?.cancel()
                    setState { copy(loading = false, error = null) }
                } else {
                    load()
                }
            }
        }
    }

    override fun onIntent(intent: NotificationsIntent) {
        when (intent) {
            NotificationsIntent.Refresh -> if (currentState.signedIn && loadJob?.isActive != true) {
                load()
            }

            NotificationsIntent.Retry -> if (currentState.signedIn) load()

            NotificationsIntent.LoginClicked -> sendEffect(NotificationsEffect.OpenLogin)

            NotificationsIntent.MarkAllReadClicked ->
                viewModelScope.launch { notificationsRepository.markAllRead() }

            is NotificationsIntent.NotificationClicked -> {
                viewModelScope.launch { notificationsRepository.markRead(intent.notification.id) }
                sendEffect(NotificationsEffect.OpenOffers(intent.notification.offerThreadId))
            }

            is NotificationsIntent.RequestClicked ->
                sendEffect(NotificationsEffect.OpenSellRequest(intent.code))
        }
    }

    // A refresh keeps the list on screen; only an empty screen shows the spinner or the error.
    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            setState { copy(loading = inbox == null, error = null) }
            notificationsRepository.refresh().onFailure { error ->
                setState { copy(error = if (inbox == null) error else null) }
            }
            setState { copy(loading = false) }
        }
    }
}
