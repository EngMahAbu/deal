package com.korashigroup.deal.feature.offers.ui.unit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.core.data.session.SessionRepository
import com.korashigroup.deal.core.network.onFailure
import com.korashigroup.deal.core.network.onSuccess
import com.korashigroup.deal.core.ui.MviViewModel
import com.korashigroup.deal.feature.offers.domain.OfferThread
import com.korashigroup.deal.feature.offers.domain.OffersRepository
import com.korashigroup.deal.feature.offers.ui.OfferMoveRequest
import com.korashigroup.deal.feature.offers.ui.OfferPanelState
import com.korashigroup.deal.feature.offers.ui.reduce
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** Key of `UnitDetailRoute.unitId`: the panel lives in the unit page's back stack entry, so it shares its arguments. */
private const val UNIT_ID_ARG = "unitId"

/** The make-offer panel on the unit page, the website's `s5`. */
@HiltViewModel
class UnitOfferViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val sessionRepository: SessionRepository,
    private val offersRepository: OffersRepository
) : MviViewModel<UnitOfferState, UnitOfferIntent, UnitOfferEffect>(UnitOfferState()) {
    private val unitId: String = checkNotNull(savedStateHandle[UNIT_ID_ARG])
    private var loadJob: Job? = null

    // "Negotiate the price" while signed out goes to Login; back signed in, the form opens by itself.
    private var openFormAfterLogin = false

    init {
        // The answer depends on who asks (owner, buyer with an offer, anyone), so reload when the user changes.
        viewModelScope.launch {
            sessionRepository.currentUser.map { it?.id }.distinctUntilChanged().collect { userId ->
                setState { copy(signedIn = userId != null) }
                load()
            }
        }
    }

    override fun onIntent(intent: UnitOfferIntent) {
        when (intent) {
            UnitOfferIntent.NegotiateClicked -> if (currentState.signedIn) {
                setState { copy(formOpen = true, pickedAmount = null, error = null) }
            } else {
                openFormAfterLogin = true
                sendEffect(UnitOfferEffect.OpenLogin)
            }

            is UnitOfferIntent.AmountChanged -> setState { copy(pickedAmount = intent.amount) }

            UnitOfferIntent.SendClicked -> sendOffer()

            UnitOfferIntent.CancelClicked -> if (!currentState.sending) {
                setState { copy(formOpen = false, pickedAmount = null, error = null) }
            }

            is UnitOfferIntent.Panel -> {
                val thread = currentState.offer?.thread ?: return
                val (panel, request) = currentState.panel.reduce(intent.intent, thread)
                setState { copy(panel = panel) }
                request?.let { sendMove(thread, it) }
            }

            UnitOfferIntent.OffersOnUnitClicked ->
                sendEffect(UnitOfferEffect.OpenOffers(offerId = null, received = true))

            UnitOfferIntent.AllMyOffersClicked -> sendEffect(
                UnitOfferEffect.OpenOffers(currentState.offer?.thread?.id, received = false)
            )
        }
    }

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            offersRepository.getUnitOffer(unitId)
                .onSuccess { offer ->
                    val openForm = openFormAfterLogin && currentState.signedIn && offer.canOffer
                    if (currentState.signedIn) openFormAfterLogin = false
                    setState { copy(offer = offer, formOpen = formOpen || openForm) }
                }
                .onFailure { setState { copy(offer = null) } }
        }
    }

    private fun sendOffer() {
        val state = currentState
        val offer = state.offer ?: return
        val amount = offer.formAmount(state.pickedAmount) ?: return
        val id = unitId.toIntOrNull() ?: return
        if (state.sending || !offer.canOffer) return
        setState { copy(sending = true, error = null) }
        viewModelScope.launch {
            offersRepository.makeOffer(id, amount)
                .onSuccess { thread ->
                    setState {
                        copy(
                            offer = offer.copy(thread = thread, canOffer = false),
                            formOpen = false,
                            pickedAmount = null,
                            sending = false
                        )
                    }
                }
                .onFailure { error -> setState { copy(sending = false, error = error) } }
        }
    }

    private fun sendMove(thread: OfferThread, request: OfferMoveRequest) {
        setState { copy(panel = panel.copy(sending = true, error = null)) }
        viewModelScope.launch {
            offersRepository.act(thread, request.action, request.amount)
                .onSuccess { updated ->
                    setState {
                        copy(offer = offer?.copy(thread = updated), panel = OfferPanelState())
                    }
                }
                .onFailure { error ->
                    setState { copy(panel = panel.copy(sending = false, error = error)) }
                }
        }
    }
}
