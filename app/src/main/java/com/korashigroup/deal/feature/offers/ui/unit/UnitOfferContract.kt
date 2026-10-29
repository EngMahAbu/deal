package com.korashigroup.deal.feature.offers.ui.unit

import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.feature.offers.domain.UnitOffer
import com.korashigroup.deal.feature.offers.ui.OfferPanelIntent
import com.korashigroup.deal.feature.offers.ui.OfferPanelState

data class UnitOfferState(
    /** Null while loading or when the call failed: the website then shows nothing. */
    val offer: UnitOffer? = null,
    val signedIn: Boolean = false,
    /** "Negotiate the price" opened the make-offer form. */
    val formOpen: Boolean = false,
    /** The form's slider amount; null = the highest offer, the website's default. */
    val pickedAmount: Long? = null,
    val sending: Boolean = false,
    val error: DataError? = null,
    /** The user's own open offer on this unit: its slider, confirmation and send state. */
    val panel: OfferPanelState = OfferPanelState()
)

/** The amount the make-offer slider shows: the picked one while still allowed, else the highest offer. */
fun UnitOffer.formAmount(picked: Long?): Long? =
    picked?.takeIf { it in offerAmounts } ?: offerAmounts.lastOrNull()

sealed interface UnitOfferIntent {
    /** Opens the form, or Login first when signed out. */
    data object NegotiateClicked : UnitOfferIntent

    data class AmountChanged(val amount: Long) : UnitOfferIntent

    data object SendClicked : UnitOfferIntent

    data object CancelClicked : UnitOfferIntent

    /** Something inside the user's own negotiation on this unit. */
    data class Panel(val intent: OfferPanelIntent) : UnitOfferIntent

    /** The owner's "Offers on your unit". */
    data object OffersOnUnitClicked : UnitOfferIntent

    /** "All my offers" under the user's own offer. */
    data object AllMyOffersClicked : UnitOfferIntent
}

sealed interface UnitOfferEffect {
    data object OpenLogin : UnitOfferEffect

    data class OpenOffers(val offerId: Int?, val received: Boolean) : UnitOfferEffect
}
