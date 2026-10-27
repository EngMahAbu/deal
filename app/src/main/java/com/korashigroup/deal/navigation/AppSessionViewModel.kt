package com.korashigroup.deal.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.core.data.session.SessionRepository
import com.korashigroup.deal.core.model.User
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/** The signed-in user for the app chrome (the header avatar). Screens keep their own ViewModels. */
@HiltViewModel
class AppSessionViewModel @Inject constructor(sessionRepository: SessionRepository) : ViewModel() {
    val user: StateFlow<User?> =
        sessionRepository.currentUser.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            null
        )

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
