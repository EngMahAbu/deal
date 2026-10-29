package com.korashigroup.deal.feature.offers.ui

import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.feature.offers.domain.OfferAction
import com.korashigroup.deal.feature.offers.domain.OfferThread

enum class OffersTab { Mine, Received }

/** One tab's list. Each tab loads on its own, so a failure in one never hides the other. */
data class OfferList(
    /** True until the first list arrives, so the empty card never flashes before the offers. */
    val loading: Boolean = true,
    val offers: List<OfferThread> = emptyList(),
    val error: DataError? = null
) {
    /** The tab badge: offers waiting on the user. */
    val yourTurnCount: Int get() = offers.count { it.isYourTurn }
}

data class OffersState(
    val tab: OffersTab = OffersTab.Mine,
    val mine: OfferList = OfferList(),
    val received: OfferList = OfferList(),
    /** The card opened to its negotiation, as on the website only one at a time. */
    val expandedId: Int? = null,
    /** The price slider is open on the expanded offer, at this amount (null = its default). */
    val composing: Boolean = false,
    val pickedAmount: Long? = null,
    /** Accept, reject or withdraw waiting for "Yes, confirm". */
    val confirming: OfferAction? = null,
    val sending: Boolean = false,
    val actionError: DataError? = null
) {
    val current: OfferList get() = if (tab == OffersTab.Mine) mine else received

    val expanded: OfferThread?
        get() = expandedId?.let { id ->
            (mine.offers + received.offers).firstOrNull { it.id == id }
        }
}

/** The amount the slider shows: the picked one while the server still allows it, else the thread's default. */
fun OfferThread.sliderAmount(picked: Long?): Long? =
    picked?.takeIf { it in nextAmounts } ?: defaultNextAmount

sealed interface OffersIntent {
    /** The screen came back to the foreground, or the minute poll ticked: an offer may have moved elsewhere. */
    data object Refresh : OffersIntent

    data object Retry : OffersIntent

    data class TabSelected(val tab: OffersTab) : OffersIntent

    data class OfferClicked(val id: Int) : OffersIntent

    /** "Counter with another price" or "Raise your offer". */
    data object ComposeClicked : OffersIntent

    data class AmountChanged(val amount: Long) : OffersIntent

    data object SendAmountClicked : OffersIntent

    /** Accept, reject or withdraw: asks to confirm first. */
    data class ActionClicked(val action: OfferAction) : OffersIntent

    data object ConfirmClicked : OffersIntent

    /** Closes the slider or the confirmation. */
    data object CancelClicked : OffersIntent

    data class OpenUnitClicked(val unitId: Int) : OffersIntent
}

sealed interface OffersEffect {
    data class OpenUnit(val unitId: String) : OffersEffect
}
