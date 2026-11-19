package com.korashigroup.deal.feature.verify.ui

import com.korashigroup.deal.core.model.UnitVerificationResult
import com.korashigroup.deal.core.network.DataError

/**
 * State of the unit verification screen (doc 05, GET /api/verify/{code}).
 */
data class VerifyUnitState(
    val query: String = "",
    val isLoading: Boolean = false,
    val result: UnitVerificationResult? = null,
    val error: DataError? = null
)

/**
 * User actions and events on the unit verification screen.
 */
sealed interface VerifyUnitIntent {
    data class QueryChanged(val query: String) : VerifyUnitIntent
    data object VerifyClicked : VerifyUnitIntent
    data class UnitClicked(val unitId: String) : VerifyUnitIntent
    data object ContactSupportClicked : VerifyUnitIntent
}

/**
 * One-off side effects handled by the UI.
 */
sealed interface VerifyUnitEffect {
    data class OpenUnit(val unitId: String) : VerifyUnitEffect

    /** "Tell us on WhatsApp" under "not found", with [code] in the website's message. */
    data class ReportOnWhatsApp(val code: String) : VerifyUnitEffect
}
