package com.korashigroup.deal.feature.offers.ui

import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.core.data.session.SessionRepository
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.onFailure
import com.korashigroup.deal.core.network.onSuccess
import com.korashigroup.deal.core.ui.MviViewModel
import com.korashigroup.deal.feature.offers.domain.OfferSummary
import com.korashigroup.deal.feature.offers.domain.OffersRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel
class OffersViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val offersRepository: OffersRepository
) : MviViewModel<OffersState, OffersIntent, OffersEffect>(OffersState()) {
    private val loadJobs = mutableMapOf<OffersTab, Job>()
    private var signedIn = false

    init {
        // Offers belong to an account; signed out both tabs simply show their empty cards.
        viewModelScope.launch {
            sessionRepository.currentUser.collect { user ->
                signedIn = user != null
                if (signedIn) {
                    OffersTab.entries.forEach(::load)
                } else {
                    loadJobs.values.forEach { it.cancel() }
                    setState {
                        copy(
                            mine = OfferList(loading = false),
                            received = OfferList(loading = false)
                        )
                    }
                }
            }
        }
    }

    override fun onIntent(intent: OffersIntent) {
        when (intent) {
            OffersIntent.Refresh -> if (signedIn) {
                OffersTab.entries.filter { loadJobs[it]?.isActive != true }.forEach(::load)
            }

            OffersIntent.Retry -> if (signedIn) load(currentState.tab)

            is OffersIntent.TabSelected -> setState { copy(tab = intent.tab) }
        }
    }

    // A refresh keeps the current cards on screen; only the first load shows the spinner.
    private fun load(tab: OffersTab) {
        loadJobs[tab]?.cancel()
        loadJobs[tab] = viewModelScope.launch {
            updateList(tab) { copy(loading = loading || offers.isEmpty(), error = null) }
            fetch(tab)
                .onSuccess { offers -> updateList(tab) { copy(loading = false, offers = offers) } }
                .onFailure { error ->
                    // A failed background refresh keeps the list; only an empty tab shows the error.
                    updateList(tab) {
                        if (offers.isEmpty()) {
                            copy(
                                loading = false,
                                error = error
                            )
                        } else {
                            copy(loading = false)
                        }
                    }
                }
        }
    }

    private suspend fun fetch(tab: OffersTab): ApiResult<List<OfferSummary>> = when (tab) {
        OffersTab.Mine -> offersRepository.getMyOffers()
        OffersTab.Received -> offersRepository.getReceivedOffers()
    }

    private fun updateList(tab: OffersTab, reduce: OfferList.() -> OfferList) = setState {
        when (tab) {
            OffersTab.Mine -> copy(mine = mine.reduce())
            OffersTab.Received -> copy(received = received.reduce())
        }
    }
}
