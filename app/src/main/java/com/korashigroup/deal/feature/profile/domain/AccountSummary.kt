package com.korashigroup.deal.feature.profile.domain

import com.korashigroup.deal.core.model.SellRequestStage
import com.korashigroup.deal.core.network.ApiResult

data class SellRequestSummary(
    val code: String,
    val createdAt: String?,
    val stage: SellRequestStage = SellRequestStage.Received,
    /** The team asked the seller for something ("Action needed"). */
    val needsInfo: Boolean = false,
    /** As the seller typed it (Arabic names). */
    val compound: String = "",
    /** "You'll get": paid less the discount and the arrears taken off the price. */
    val payout: Long = 0,
    /** "Details 40%": how much of the request's details are filled, 20 to 100 in steps of 20. */
    val detailsPercent: Int = DETAILS_COMPLETE
) {
    companion object {
        const val DETAILS_COMPLETE = 100
    }
}

/** What the My account tiles and the sell requests list show. */
data class AccountSummary(val sellRequests: List<SellRequestSummary>, val savedCount: Int)

/** A public sell request looked up by code via tracking endpoint. */
data class TrackedSellRequest(
    val code: String,
    val stage: SellRequestStage = SellRequestStage.Received,
    val compound: String = "",
    val developer: String = "",
    val updatedAt: String? = null
)

interface AccountRepository {
    suspend fun getSummary(): ApiResult<AccountSummary>
    suspend fun trackRequest(code: String): ApiResult<TrackedSellRequest>
}
