package com.korashigroup.deal.feature.offers.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.core.data.session.SessionRepository
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.onFailure
import com.korashigroup.deal.core.network.onSuccess
import com.korashigroup.deal.core.ui.MviViewModel
import com.korashigroup.deal.feature.offers.domain.OfferAction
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

@HiltViewModel
class OffersViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val sessionRepository: SessionRepository,
    private val offersRepository: OffersRepository
) : MviViewModel<OffersState, OffersIntent, OffersEffect>(OffersState()) {
    private val loadJobs = mutableMapOf<OffersTab, Job>()
    private var signedIn = false

    // A notification opens one offer; once both lists have arrived we open its card on its tab.
    private var targetId: Int? = savedStateHandle.get<String>(OFFER_ID_ARG)?.toIntOrNull()
    private var firstLoadHandled = false
    private var tabPicked = false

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
                closeComposer().copy(expandedId = if (expandedId == intent.id) null else intent.id)
            }

            OffersIntent.ComposeClicked -> setState {
                copy(composing = true, pickedAmount = null, confirming = null, actionError = null)
            }

            is OffersIntent.AmountChanged -> setState { copy(pickedAmount = intent.amount) }

            OffersIntent.SendAmountClicked -> {
                val thread = currentState.expanded ?: return
                val action = thread.amountAction ?: return
                val amount = thread.sliderAmount(currentState.pickedAmount) ?: return
                send(thread, action, amount)
            }

            is OffersIntent.ActionClicked -> setState {
                copy(confirming = intent.action, composing = false, actionError = null)
            }

            OffersIntent.ConfirmClicked -> {
                val thread = currentState.expanded ?: return
                val action = currentState.confirming ?: return
                send(thread, action, amount = null)
            }

            OffersIntent.CancelClicked -> if (!currentState.sending) setState { closeComposer() }

            is OffersIntent.OpenUnitClicked -> sendEffect(
                OffersEffect.OpenUnit(intent.unitId.toString())
            )
        }
    }

    private fun send(thread: OfferThread, action: OfferAction, amount: Long?) {
        if (currentState.sending || action !in thread.actions) return
        setState { copy(sending = true, actionError = null) }
        viewModelScope.launch {
            offersRepository.act(thread, action, amount)
                .onSuccess { updated ->
                    setState {
                        closeComposer().copy(
                            mine = mine.replace(updated),
                            received = received.replace(updated)
                        )
                    }
                    // An agreement reserves the unit, which closes the user's other offers on it.
                    if (updated.status == OfferStatus.AGREED) refreshIdle()
                }
                .onFailure { error -> setState { copy(sending = false, actionError = error) } }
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

    private fun OffersState.closeComposer() = copy(
        composing = false,
        pickedAmount = null,
        confirming = null,
        sending = false,
        actionError = null
    )

    private fun OfferList.replace(thread: OfferThread) =
        copy(offers = offers.map { if (it.id == thread.id) thread else it }.sortedWith(cardOrder))

    private companion object {
        // The website's `Kw`: offers waiting on the user first, then open ones, then the most recently moved.
        val cardOrder = compareByDescending<OfferThread> { it.isYourTurn }
            .thenByDescending { it.isOpen }
            .thenByDescending { it.updatedAt ?: Instant.EPOCH }
    }
}
