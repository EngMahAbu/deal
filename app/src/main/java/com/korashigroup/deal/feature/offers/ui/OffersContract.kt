package com.korashigroup.deal.feature.offers.ui

import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.feature.offers.domain.OfferSummary

enum class OffersTab { Mine, Received }

/** One tab's list. Each tab loads on its own, so a failure in one never hides the other. */
data class OfferList(
    /** True until the first list arrives, so the empty card never flashes before the offers. */
    val loading: Boolean = true,
    val offers: List<OfferSummary> = emptyList(),
    val error: DataError? = null
)

data class OffersState(
    val tab: OffersTab = OffersTab.Mine,
    val mine: OfferList = OfferList(),
    val received: OfferList = OfferList()
) {
    val current: OfferList get() = if (tab == OffersTab.Mine) mine else received
}

sealed interface OffersIntent {
    /** The screen came back to the foreground: an offer may have moved elsewhere. */
    data object Refresh : OffersIntent

    data object Retry : OffersIntent

    data class TabSelected(val tab: OffersTab) : OffersIntent
}

/** Nothing one-off yet; opening an offer arrives with the detail slice. */
sealed interface OffersEffect
