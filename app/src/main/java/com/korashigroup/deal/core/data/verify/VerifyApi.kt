package com.korashigroup.deal.core.data.verify

import retrofit2.http.GET
import retrofit2.http.Path

/**
 * Unit verification endpoint (doc 05, "Unit verification").
 * Returns verified contract checks and details for a given verification code.
 */
interface VerifyApi {
    @GET("api/verify/{code}")
    suspend fun verifyUnit(@Path("code") code: String): VerifyResultDto
}
