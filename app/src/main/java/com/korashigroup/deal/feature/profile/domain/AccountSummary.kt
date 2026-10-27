package com.korashigroup.deal.feature.profile.domain

import com.korashigroup.deal.core.network.ApiResult

data class SellRequestSummary(val code: String, val createdAt: String?)

/** What the My account tiles and the sell requests list show. */
data class AccountSummary(val sellRequests: List<SellRequestSummary>, val savedCount: Int)

interface AccountRepository {
    suspend fun getSummary(): ApiResult<AccountSummary>
}
