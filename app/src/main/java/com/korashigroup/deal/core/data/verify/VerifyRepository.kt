package com.korashigroup.deal.core.data.verify

import com.korashigroup.deal.core.model.UnitVerificationResult
import com.korashigroup.deal.core.network.ApiResult

/**
 * Access to unit verification data (GET /api/verify/{code}).
 */
interface VerifyRepository {
    suspend fun verifyUnit(code: String): ApiResult<UnitVerificationResult>
}
