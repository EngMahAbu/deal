package com.korashigroup.deal.feature.offers.ui

import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.feature.offers.domain.OfferAction
import com.korashigroup.deal.feature.offers.domain.OfferThread

/** The negotiation panel's own state: the open slider or confirmation, and the send state. */
data class OfferPanelState(
    /** The price slider is open, at [pickedAmount] (null = the thread's default). */
    val composing: Boolean = false,
    val pickedAmount: Long? = null,
    /** Accept, reject or withdraw waiting for "Yes, confirm". */
    val confirming: OfferAction? = null,
    val sending: Boolean = false,
    val error: DataError? = null
)

/** What the user does inside a negotiation panel; the Offers page and the unit page both host one. */
sealed interface OfferPanelIntent {
    /** "Counter with another price" or "Raise your offer". */
    data object ComposeClicked : OfferPanelIntent

    data class AmountChanged(val amount: Long) : OfferPanelIntent

    data object SendAmountClicked : OfferPanelIntent

    /** Accept, reject or withdraw: asks to confirm first. */
    data class ActionClicked(val action: OfferAction) : OfferPanelIntent

    data object ConfirmClicked : OfferPanelIntent

    /** Closes the slider or the confirmation. */
    data object CancelClicked : OfferPanelIntent
}

/** A move the panel asks its screen to send. */
data class OfferMoveRequest(val action: OfferAction, val amount: Long?)

/** The amount the slider shows: the picked one while the server still allows it, else the thread's default. */
fun OfferThread.sliderAmount(picked: Long?): Long? =
    picked?.takeIf { it in nextAmounts } ?: defaultNextAmount

/**
 * The pure reduce step both hosts share: the panel's next state, and the move to send when the user confirmed one.
 * A move the server did not list in `actions` is never requested.
 */
fun OfferPanelState.reduce(
    intent: OfferPanelIntent,
    thread: OfferThread
): Pair<OfferPanelState, OfferMoveRequest?> = when (intent) {
    OfferPanelIntent.ComposeClicked -> OfferPanelState(composing = true) to null

    is OfferPanelIntent.AmountChanged -> copy(pickedAmount = intent.amount) to null

    OfferPanelIntent.SendAmountClicked -> {
        val action = thread.amountAction
        val amount = thread.sliderAmount(pickedAmount)
        val request = if (!sending && action != null && amount != null) {
            OfferMoveRequest(action, amount)
        } else {
            null
        }
        this to request
    }

    is OfferPanelIntent.ActionClicked -> OfferPanelState(confirming = intent.action) to null

    OfferPanelIntent.ConfirmClicked ->
        this to confirming?.takeIf { !sending }?.let { OfferMoveRequest(it, amount = null) }

    OfferPanelIntent.CancelClicked -> (if (sending) this else OfferPanelState()) to null
}.let { (state, request) -> state to request?.takeIf { it.action in thread.actions } }
