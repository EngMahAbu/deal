package com.korashigroup.deal.core.data.notifications

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/** The bell's data (doc 05, "Inquiries, favourites, notifications" and "Sell requests"). */
interface NotificationsApi {
    @GET("api/me/notifications")
    suspend fun notifications(@Query("take") take: Int = DEFAULT_TAKE): NotificationListDto

    @POST("api/me/notifications/{id}/read")
    suspend fun markRead(@Path("id") id: Long)

    @POST("api/me/notifications/read-all")
    suspend fun markAllRead()

    @GET("api/me/sell-requests")
    suspend fun mySellRequests(): List<SellRequestStageDto>

    companion object {
        /** Swagger's default; the website asks for the same. */
        const val DEFAULT_TAKE = 30
    }
}

@Serializable
data class NotificationListDto(val items: List<NotificationDto>? = null, val unreadCount: Int = 0)

@Serializable
data class NotificationDto(
    val id: Long = 0,
    val type: Int = 0,
    val title: String? = null,
    val body: String? = null,
    val unitId: Int? = null,
    val unitCode: String? = null,
    val offerThreadId: Int? = null,
    val amount: Double? = null,
    val createdAt: String = "",
    val isRead: Boolean = false
)

/** The fields of Swagger's `SellRequestDto` the bell needs. `stage` is a word (`received`, `reviewing`, ...). */
@Serializable
data class SellRequestStageDto(
    val code: String = "",
    val stage: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)
