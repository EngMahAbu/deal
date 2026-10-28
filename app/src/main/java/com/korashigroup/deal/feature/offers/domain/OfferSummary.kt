package com.korashigroup.deal.feature.offers.domain

import com.korashigroup.deal.core.network.ApiResult

/** One negotiation in the Offers lists. Only what the simple card shows until the detail screenshots arrive. */
data class OfferSummary(
    val id: Int,
    val unitTitle: String,
    val unitCode: String,
    /** Set once both sides agreed. */
    val agreedAmount: Long?,
    /** The buyer's latest offer. The seller's counter is left out: without the moves we can't tell which came last. */
    val buyerOffer: Long
)

interface OffersRepository {
    /** Offers the user made on other people's units. */
    suspend fun getMyOffers(): ApiResult<List<OfferSummary>>

    /** Offers other people made on the user's units. */
    suspend fun getReceivedOffers(): ApiResult<List<OfferSummary>>
}
