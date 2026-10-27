package com.korashigroup.deal.feature.profile.data

import kotlinx.serialization.Serializable
import retrofit2.http.GET

/** Read-only lists behind the My account counts (doc 05, "Sell requests" and favourites). */
interface AccountApi {
    @GET("api/me/sell-requests")
    suspend fun mySellRequests(): List<SellRequestSummaryDto>

    /** Ids of the saved units. */
    @GET("api/me/favorites")
    suspend fun myFavoriteIds(): List<Int>
}

/** The fields of `SellRequestDto` the account list needs; the full form arrives with the sell flow (M6). */
@Serializable
data class SellRequestSummaryDto(
    val code: String = "",
    val createdAt: String? = null,
    val stage: Int = 0,
    val status: Int = 0
)
