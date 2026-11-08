package com.korashigroup.deal.core.data.verify

import com.korashigroup.deal.core.data.units.UnitDto
import kotlinx.serialization.Serializable

/**
 * DTO matching Swagger `Aqar.Application.Units.VerifyCodeResult`.
 */
@Serializable
data class VerifyResultDto(
    val found: Boolean = false,
    val verified: Boolean = false,
    val code: String? = null,
    val unit: UnitDto? = null,
    val checks: List<VerifyCheckDto>? = null
)

/**
 * DTO matching Swagger `Aqar.Application.Units.VerifyCheck`.
 */
@Serializable
data class VerifyCheckDto(val key: String? = null, val ok: Boolean = false)
