package com.korashigroup.deal.core.data.verify

import com.korashigroup.deal.core.data.units.toDomain
import com.korashigroup.deal.core.model.UnitVerificationResult
import com.korashigroup.deal.core.model.VerificationCheck
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.safeApiCall
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json

@Singleton
class VerifyRepositoryImpl @Inject constructor(private val api: VerifyApi, private val json: Json) :
    VerifyRepository {
    override suspend fun verifyUnit(code: String): ApiResult<UnitVerificationResult> =
        safeApiCall(json) {
            val trimmedCode = code.trim()
            api.verifyUnit(trimmedCode).toDomain(trimmedCode)
        }
}

internal fun VerifyResultDto.toDomain(fallbackCode: String): UnitVerificationResult =
    UnitVerificationResult(
        found = found,
        verified = verified,
        code = code?.takeIf { it.isNotBlank() } ?: fallbackCode,
        unit = unit?.toDomain(),
        checks = checks.orEmpty().mapNotNull { check ->
            val key = check.key?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            VerificationCheck(key = key, ok = check.ok)
        }
    )
