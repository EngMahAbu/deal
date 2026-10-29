package com.korashigroup.deal.feature.offers.data

import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/** Offer lists and moves (doc 05, "Offers"). The lists are plain arrays, not paged. */
interface OffersApi {
    @GET("api/me/offers")
    suspend fun myOffers(): List<OfferThreadDto>

    @GET("api/me/offers/received")
    suspend fun receivedOffers(): List<OfferThreadDto>

    /** accept, reject or withdraw: no body. */
    @POST("api/offers/{id}/{action}")
    suspend fun act(@Path("id") id: Int, @Path("action") action: String): OfferThreadDto

    /** raise or counter. */
    @POST("api/offers/{id}/{action}")
    suspend fun actWithAmount(
        @Path("id") id: Int,
        @Path("action") action: String,
        @Body body: OfferAmountRequest
    ): OfferThreadDto
}

/** Swagger's `OfferThreadDto`. */
@Serializable
data class OfferThreadDto(
    val id: Int = 0,
    val unitId: Int = 0,
    val unitCode: String? = null,
    val unitTitle: String? = null,
    val unitImage: String? = null,
    val role: String? = null,
    val buyerLabel: String? = null,
    val status: Int = 0,
    val askingPrice: Double = 0.0,
    val lastBuyerOffer: Double = 0.0,
    val lastSellerCounter: Double? = null,
    val cashPlan: Int = 1,
    val agreedPrice: Double? = null,
    val buyerFee: Double = 0.0,
    val buyerMovesLeft: Int = 0,
    val sellerMovesLeft: Int = 0,
    val deadlineAt: String? = null,
    val closeReason: String? = null,
    val actions: List<String>? = null,
    val nextMin: Double? = null,
    val nextMax: Double? = null,
    val moves: List<OfferMoveDto>? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

/** Swagger's `OfferMoveDto`. */
@Serializable
data class OfferMoveDto(
    val type: Int = 0,
    val actor: Int = 0,
    val amount: Double? = null,
    val note: String? = null,
    val at: String? = null
)

/** Swagger's `OfferAmountRequest`. */
@Serializable
data class OfferAmountRequest(val amount: Double, val cashPlan: Int)
