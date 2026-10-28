package com.korashigroup.deal.feature.profile.domain

import com.korashigroup.deal.core.network.ApiResult

/**
 * Where a sell request is, as the website names its stages (`received` … `transferred`). [Closed] is the server's
 * own `closed`; anything else unknown reads as [Received], as on the website.
 */
enum class SellRequestStage { Received, Reviewing, Listed, Matched, Transferred, Closed }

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

interface AccountRepository {
    suspend fun getSummary(): ApiResult<AccountSummary>
}
