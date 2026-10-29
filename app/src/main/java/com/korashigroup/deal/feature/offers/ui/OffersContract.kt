package com.korashigroup.deal.feature.offers.ui

import com.korashigroup.deal.core.network.DataError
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
    /** The opened card's slider, confirmation and send state. */
    val panel: OfferPanelState = OfferPanelState()
) {
    val current: OfferList get() = if (tab == OffersTab.Mine) mine else received

    val expanded: OfferThread?
        get() = expandedId?.let { id ->
            (mine.offers + received.offers).firstOrNull { it.id == id }
        }
}

sealed interface OffersIntent {
    /** The screen came back to the foreground, or the minute poll ticked: an offer may have moved elsewhere. */
    data object Refresh : OffersIntent

    data object Retry : OffersIntent

    data class TabSelected(val tab: OffersTab) : OffersIntent

    data class OfferClicked(val id: Int) : OffersIntent

    /** Something inside the opened card's negotiation. */
    data class Panel(val intent: OfferPanelIntent) : OffersIntent

    data class OpenUnitClicked(val unitId: Int) : OffersIntent
}

sealed interface OffersEffect {
    data class OpenUnit(val unitId: String) : OffersEffect
}
