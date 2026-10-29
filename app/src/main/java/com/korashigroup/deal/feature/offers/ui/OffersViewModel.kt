package com.korashigroup.deal.feature.offers.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.core.data.session.SessionRepository
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.onFailure
import com.korashigroup.deal.core.network.onSuccess
import com.korashigroup.deal.core.ui.MviViewModel
import com.korashigroup.deal.feature.offers.domain.OfferStatus
import com.korashigroup.deal.feature.offers.domain.OfferThread
import com.korashigroup.deal.feature.offers.domain.OffersRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Key of `OffersRoute.offerId` in the saved state: type-safe routes store arguments under their property names. */
internal const val OFFER_ID_ARG = "offerId"

/** Key of `OffersRoute.received`: open on Offers on my unit (the unit page's owner link). */
internal const val RECEIVED_ARG = "received"

@HiltViewModel
class OffersViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val sessionRepository: SessionRepository,
    private val offersRepository: OffersRepository
) : MviViewModel<OffersState, OffersIntent, OffersEffect>(
    OffersState(
        tab = if (savedStateHandle.get<Boolean>(RECEIVED_ARG) == true) {
            OffersTab.Received
        } else {
            OffersTab.Mine
        }
    )
) {
    private val loadJobs = mutableMapOf<OffersTab, Job>()
    private var signedIn = false

    // A notification opens one offer; once both lists have arrived we open its card on its tab.
    private var targetId: Int? = savedStateHandle.get<String>(OFFER_ID_ARG)?.toIntOrNull()
    private var firstLoadHandled = false

    // A tab asked for by the caller counts as picked, so the first load never switches away from it.
    private var tabPicked = savedStateHandle.get<Boolean>(RECEIVED_ARG) == true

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
                            received = OfferList(loading = false),
                            expandedId = null
                        )
                    }
                }
            }
        }
    }

    override fun onIntent(intent: OffersIntent) {
        when (intent) {
            OffersIntent.Refresh -> if (signedIn) refreshIdle()

            OffersIntent.Retry -> if (signedIn) load(currentState.tab)

            is OffersIntent.TabSelected -> {
                tabPicked = true
                setState { copy(tab = intent.tab) }
            }

            is OffersIntent.OfferClicked -> setState {
                copy(
                    expandedId = if (expandedId == intent.id) null else intent.id,
                    panel = OfferPanelState()
                )
            }

            is OffersIntent.Panel -> {
                val thread = currentState.expanded ?: return
                val (panel, request) = currentState.panel.reduce(intent.intent, thread)
                setState { copy(panel = panel) }
                request?.let { send(thread, it) }
            }

            is OffersIntent.OpenUnitClicked -> sendEffect(
                OffersEffect.OpenUnit(intent.unitId.toString())
            )
        }
    }

    private fun send(thread: OfferThread, request: OfferMoveRequest) {
        setState { copy(panel = panel.copy(sending = true, error = null)) }
        viewModelScope.launch {
            offersRepository.act(thread, request.action, request.amount)
                .onSuccess { updated ->
                    setState {
                        copy(
                            mine = mine.replace(updated),
                            received = received.replace(updated),
                            panel = OfferPanelState()
                        )
                    }
                    // An agreement reserves the unit, which closes the user's other offers on it.
                    if (updated.status == OfferStatus.AGREED) refreshIdle()
                }
                .onFailure { error ->
                    setState { copy(panel = panel.copy(sending = false, error = error)) }
                }
        }
    }

    private fun refreshIdle() {
        OffersTab.entries.filter { loadJobs[it]?.isActive != true }.forEach(::load)
    }

    // A refresh keeps the current cards on screen; only the first load shows the spinner.
    private fun load(tab: OffersTab) {
        loadJobs[tab]?.cancel()
        loadJobs[tab] = viewModelScope.launch {
            updateList(tab) { copy(loading = loading || offers.isEmpty(), error = null) }
            fetch(tab)
                .onSuccess { offers ->
                    updateList(tab) { copy(loading = false, offers = offers.sortedWith(cardOrder)) }
                }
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
            openTargetOnce()
        }
    }

    // The website's first-load rules: open the notification's offer on its tab, else show Received when only it has offers.
    private fun openTargetOnce() {
        val state = currentState
        if (firstLoadHandled || state.mine.loading || state.received.loading) return
        firstLoadHandled = true
        val target = targetId
        targetId = null
        val inReceived = target != null && state.received.offers.any { it.id == target }
        val inMine = target != null && state.mine.offers.any { it.id == target }
        val tab = when {
            tabPicked -> state.tab
            inReceived -> OffersTab.Received
            inMine -> OffersTab.Mine
            state.mine.offers.isEmpty() && state.received.offers.isNotEmpty() -> OffersTab.Received
            else -> state.tab
        }
        setState { copy(tab = tab, expandedId = if (inReceived || inMine) target else expandedId) }
    }

    private suspend fun fetch(tab: OffersTab): ApiResult<List<OfferThread>> = when (tab) {
        OffersTab.Mine -> offersRepository.getMyOffers()
        OffersTab.Received -> offersRepository.getReceivedOffers()
    }

    private fun updateList(tab: OffersTab, reduce: OfferList.() -> OfferList) = setState {
        when (tab) {
            OffersTab.Mine -> copy(mine = mine.reduce())
            OffersTab.Received -> copy(received = received.reduce())
        }
    }

    private fun OfferList.replace(thread: OfferThread) =
        copy(offers = offers.map { if (it.id == thread.id) thread else it }.sortedWith(cardOrder))

    private companion object {
        // The website's `Kw`: offers waiting on the user first, then open ones, then the most recently moved.
        val cardOrder = compareByDescending<OfferThread> { it.isYourTurn }
            .thenByDescending { it.isOpen }
            .thenByDescending { it.updatedAt ?: Instant.EPOCH }
    }
}
