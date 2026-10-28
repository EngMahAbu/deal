package com.korashigroup.deal.core.model

/** Swagger's `NotificationType` 1 to 12, named as the website names them (`_a` in its bundle, 2026-10-28). */
enum class NotificationType(override val code: Int) : IntEnum {
    OfferReceived(1),
    OfferCountered(2),
    OfferRaised(3),
    OfferAccepted(4),
    OfferRejected(5),
    OfferExpired(6),
    OfferWithdrawn(7),
    UnitReserved(8),
    OfferClosed(9),
    OfferExtended(10),
    OfferReopened(11),
    StaffCallParties(12),
    UNKNOWN(0)
}

/** One server notification. Every type so far is about an offer. */
data class AppNotification(
    val id: Long,
    val type: NotificationType,
    /** Arabic only, whatever the request language; English shows the type's own label instead (website rule). */
    val title: String,
    val body: String,
    val unitCode: String?,
    val offerThreadId: Int?,
    val createdAt: String,
    val isRead: Boolean
)

/** A sent sell request as the bell lists it: its stage with the date it last changed. */
data class SellRequestUpdate(val code: String, val stage: SellRequestStage, val updatedAt: String?)

/** What the bell shows: the server notifications, then the user's sell requests. */
data class NotificationsInbox(
    val notifications: List<AppNotification> = emptyList(),
    val unreadCount: Int = 0,
    val requests: List<SellRequestUpdate> = emptyList()
) {
    /** The website counts every sell request on the bell, next to the unread notifications. */
    val badgeCount: Int get() = unreadCount + requests.size

    val isEmpty: Boolean get() = notifications.isEmpty() && requests.isEmpty()
}
