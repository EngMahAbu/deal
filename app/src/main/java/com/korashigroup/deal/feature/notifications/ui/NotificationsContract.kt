package com.korashigroup.deal.feature.notifications.ui

import com.korashigroup.deal.core.model.AppNotification
import com.korashigroup.deal.core.model.NotificationsInbox
import com.korashigroup.deal.core.network.DataError

data class NotificationsState(
    /** False until the session is known, so the sign-in card never flashes for a signed-in user. */
    val sessionChecked: Boolean = false,
    val signedIn: Boolean = false,
    /** True until the first inbox arrives, so "Nothing yet" never flashes before the list. */
    val loading: Boolean = true,
    val error: DataError? = null,
    val inbox: NotificationsInbox? = null
)

sealed interface NotificationsIntent {
    /** The screen came back to the foreground. */
    data object Refresh : NotificationsIntent

    data object Retry : NotificationsIntent

    data object LoginClicked : NotificationsIntent

    data object MarkAllReadClicked : NotificationsIntent

    data class NotificationClicked(val notification: AppNotification) : NotificationsIntent

    data class RequestClicked(val code: String) : NotificationsIntent
}

sealed interface NotificationsEffect {
    data object OpenLogin : NotificationsEffect

    /** Every notification is about an offer: Offers opens with that offer's card open, when the server names it. */
    data class OpenOffers(val offerId: Int?) : NotificationsEffect

    data class OpenSellRequest(val code: String) : NotificationsEffect
}
