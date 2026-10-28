package com.korashigroup.deal.feature.offers.data

import kotlinx.serialization.Serializable
import retrofit2.http.GET

/** Read-only offer lists (doc 05, "Offers"). Both are plain arrays, not paged. */
interface OffersApi {
    @GET("api/me/offers")
    suspend fun myOffers(): List<OfferThreadDto>

    @GET("api/me/offers/received")
    suspend fun receivedOffers(): List<OfferThreadDto>
}

/** The fields of Swagger's `OfferThreadDto` the list needs; the rest arrive with the offer detail slice. */
@Serializable
data class OfferThreadDto(
    val id: Int = 0,
    val unitCode: String? = null,
    val unitTitle: String? = null,
    val lastBuyerOffer: Double = 0.0,
    val agreedPrice: Double? = null
)
