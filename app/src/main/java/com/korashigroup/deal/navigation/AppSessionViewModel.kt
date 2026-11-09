package com.korashigroup.deal.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.core.data.compare.CompareRepository
import com.korashigroup.deal.core.data.notifications.NotificationsRepository
import com.korashigroup.deal.core.data.session.SessionRepository
import com.korashigroup.deal.core.model.User
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * The app chrome's data: the signed-in user (the header avatar) and the bell's badge. Screens keep their own
 * ViewModels.
 */
@HiltViewModel
class AppSessionViewModel @Inject constructor(
    sessionRepository: SessionRepository,
    private val notificationsRepository: NotificationsRepository,
    compareRepository: CompareRepository
) : ViewModel() {
    val user: StateFlow<User?> =
        sessionRepository.currentUser.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            null
        )

    /** True once the stored session has been read and nobody is signed in; false while it is still loading. */
    val signedOut: StateFlow<Boolean> =
        sessionRepository.currentUser
            .map { it == null }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), false)

    val badgeCount: StateFlow<Int> =
        notificationsRepository.inbox
            .map { it?.badgeCount ?: 0 }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0)

    val compareCount: StateFlow<Int> =
        compareRepository.compareIds
            .map { it.size }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0)

    private val foreground = MutableStateFlow(false)

    init {
        // There is no push yet (doc 05, open items 2 and 3), so the bell polls once a minute while the app is in
        // front, like the website, and right away when it comes back.
        viewModelScope.launch {
            combine(
                sessionRepository.currentUser.map { it?.id }.distinctUntilChanged(),
                foreground
            ) { userId, inFront -> userId to inFront }
                .collectLatest { (userId, inFront) ->
                    if (userId == null) {
                        notificationsRepository.clear()
                    } else if (inFront) {
                        while (true) {
                            notificationsRepository.refresh()
                            delay(POLL_INTERVAL_MS)
                        }
                    }
                }
        }
    }

    fun onForegroundChanged(inFront: Boolean) {
        foreground.value = inFront
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
        const val POLL_INTERVAL_MS = 60_000L
    }
}
