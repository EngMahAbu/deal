package com.korashigroup.deal.core.model

/**
 * Domain result of querying GET /api/verify/{code}.
 */
data class UnitVerificationResult(
    val found: Boolean,
    val verified: Boolean,
    val code: String,
    val unit: UnitListing? = null,
    val checks: List<VerificationCheck> = emptyList()
)

data class VerificationCheck(val key: String, val ok: Boolean) {
    val defaultLabel: LocalizedText
        get() = when (key) {
            "contract" -> LocalizedText(
                ar = "العقد أصلي ومراجَع",
                en = "Contract reviewed"
            )

            "payments" -> LocalizedText(
                ar = "المدفوعات متطابقة مع المطور",
                en = "Payments match the developer"
            )

            "noOverprice" -> LocalizedText(
                ar = "من غير أوفر برايس",
                en = "No overprice"
            )

            else -> LocalizedText(ar = key, en = key)
        }
}
