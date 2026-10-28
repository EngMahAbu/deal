package com.korashigroup.deal.feature.swap.domain

import com.korashigroup.deal.core.network.ApiResult

/** A swap request for one unit, with what the user said about their own. */
data class SwapRequest(val targetUnitId: Int, val name: String, val phone: String, val mine: MyUnit)

interface SwapRepository {
    /** Sends the request; staff follow it up. Succeeds with the new inquiry's id. */
    suspend fun requestSwap(request: SwapRequest): ApiResult<Int>
}
