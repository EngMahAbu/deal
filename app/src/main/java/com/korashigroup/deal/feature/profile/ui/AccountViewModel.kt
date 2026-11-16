package com.korashigroup.deal.feature.profile.ui

import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.core.data.compare.CompareRepository
import com.korashigroup.deal.core.data.session.SessionRepository
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.core.network.onFailure
import com.korashigroup.deal.core.network.onSuccess
import com.korashigroup.deal.core.ui.MviViewModel
import com.korashigroup.deal.feature.profile.domain.AccountRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel
class AccountViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val accountRepository: AccountRepository,
    private val compareRepository: CompareRepository
) : MviViewModel<AccountState, AccountIntent, AccountEffect>(AccountState()) {
    private var summaryJob: Job? = null

    init {
        viewModelScope.launch {
            compareRepository.compareIds.collect { ids ->
                setState { copy(compareCount = ids.size) }
            }
        }
        viewModelScope.launch {
            sessionRepository.currentUser.collect { user ->
                val changed = user?.id != currentState.user?.id
                setState {
                    copy(
                        sessionChecked = true,
                        user = user,
                        summary = if (changed) null else summary,
                        summaryError = null
                    )
                }
                if (user == null) {
                    summaryJob?.cancel()
                    setState { copy(summaryLoading = false) }
                } else if (changed) {
                    loadSummary()
                }
            }
        }
    }

    override fun onIntent(intent: AccountIntent) {
        when (intent) {
            AccountIntent.Refresh -> if (currentState.user != null &&
                !currentState.summaryLoading
            ) {
                loadSummary()
            }

            AccountIntent.LoginClicked -> sendEffect(AccountEffect.OpenLogin)

            AccountIntent.LogoutClicked -> viewModelScope.launch { sessionRepository.logout() }

            AccountIntent.SellRequestsClicked -> sendEffect(AccountEffect.ScrollToSellRequests)

            AccountIntent.SavedClicked -> sendEffect(AccountEffect.OpenFavourites)

            AccountIntent.ComparisonsClicked -> sendEffect(AccountEffect.OpenComparisons)

            AccountIntent.OffersClicked -> sendEffect(AccountEffect.OpenOffers)

            AccountIntent.ListUnitClicked -> sendEffect(AccountEffect.OpenSell)

            is AccountIntent.RequestCodeChanged -> setState {
                copy(requestCode = intent.value, searchError = null, trackedRequest = null)
            }

            AccountIntent.RequestCodeSearch -> {
                val code = currentState.requestCode.trim().uppercase()
                if (code.isEmpty() || currentState.searchLoading) return
                val owned = currentState.summary?.sellRequests?.firstOrNull {
                    it.code.equals(code, ignoreCase = true)
                }
                if (owned != null) {
                    sendEffect(AccountEffect.OpenSellRequest(owned.code))
                    return
                }
                viewModelScope.launch {
                    setState {
                        copy(
                            searchLoading = true,
                            searchError = null,
                            trackedRequest = null
                        )
                    }
                    accountRepository.trackRequest(code)
                        .onSuccess { tracked ->
                            setState { copy(searchLoading = false, trackedRequest = tracked) }
                        }
                        .onFailure { error ->
                            val errorKey = if (error is DataError.NotFound) {
                                "NOT_FOUND"
                            } else {
                                "SERVER_ERROR"
                            }
                            setState { copy(searchLoading = false, searchError = errorKey) }
                        }
                }
            }

            is AccountIntent.SellRequestClicked -> sendEffect(
                AccountEffect.OpenSellRequest(intent.code)
            )
        }
    }

    private fun loadSummary() {
        summaryJob?.cancel()
        summaryJob = viewModelScope.launch {
            setState { copy(summaryLoading = true, summaryError = null) }
            accountRepository.getSummary()
                .onSuccess { summary ->
                    setState { copy(summary = summary, summaryLoading = false) }
                }
                .onFailure { error ->
                    setState { copy(summaryError = error, summaryLoading = false) }
                }
        }
    }
}
