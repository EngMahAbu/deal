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

    @GET("api/offers/unit/{unitId}")
    suspend fun unitOffer(@Path("unitId") unitId: String): UnitOfferStateDto

    @POST("api/offers")
    suspend fun createOffer(@Body body: CreateOfferRequest): OfferThreadDto
}

/** Swagger's `UnitOfferStateDto`. */
@Serializable
data class UnitOfferStateDto(
    val negotiable: Boolean = false,
    val isOwner: Boolean = false,
    val canOffer: Boolean = false,
    val reason: String? = null,
    val askingPrice: Double = 0.0,
    val floorPrice: Double = 0.0,
    val maxOffer: Double = 0.0,
    val step: Double = 0.0,
    val buyerFeePercent: Double = 0.0,
    val openThreadsOnUnit: Int = 0,
    val thread: OfferThreadDto? = null
)

/** Swagger's `CreateOfferRequest`. */
@Serializable
data class CreateOfferRequest(val unitId: Int, val amount: Double, val cashPlan: Int)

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
