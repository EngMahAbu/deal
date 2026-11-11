package com.korashigroup.deal.feature.profile.ui

import com.korashigroup.deal.core.model.User
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.feature.profile.domain.AccountSummary
import com.korashigroup.deal.feature.profile.domain.TrackedSellRequest

data class AccountState(
    /** False until the stored session has been read, so a signed-in user never sees the signed-out card flash. */
    val sessionChecked: Boolean = false,
    val user: User? = null,
    val summary: AccountSummary? = null,
    val summaryLoading: Boolean = false,
    val summaryError: DataError? = null,
    val requestCode: String = "",
    val compareCount: Int = 0,
    val searchLoading: Boolean = false,
    val searchError: String? = null,
    val trackedRequest: TrackedSellRequest? = null
)

sealed interface AccountIntent {
    /** The screen came back to the foreground: counts may have changed elsewhere. */
    data object Refresh : AccountIntent

    data object LoginClicked : AccountIntent

    data object LogoutClicked : AccountIntent

    data object SellRequestsClicked : AccountIntent

    data object SavedClicked : AccountIntent

    data object ComparisonsClicked : AccountIntent

    data object OffersClicked : AccountIntent

    data object ListUnitClicked : AccountIntent

    data class RequestCodeChanged(val value: String) : AccountIntent

    data object RequestCodeSearch : AccountIntent

    data class SellRequestClicked(val code: String) : AccountIntent
}

sealed interface AccountEffect {
    data object OpenLogin : AccountEffect

    data object ScrollToSellRequests : AccountEffect

    data object OpenSellRequests : AccountEffect

    data object OpenFavourites : AccountEffect

    data object OpenComparisons : AccountEffect

    data object OpenOffers : AccountEffect

    data object OpenSell : AccountEffect

    /** The request tracker for [code] (M6); a placeholder until then. */
    data class OpenSellRequest(val code: String) : AccountEffect
}
