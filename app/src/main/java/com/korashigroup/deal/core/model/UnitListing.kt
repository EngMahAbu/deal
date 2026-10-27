package com.korashigroup.deal.core.model

/**
 * A unit offered for resale, from `UnitDto`. Named `UnitListing` because `Unit` is taken by Kotlin. Money is in
 * whole Egyptian pounds. Values the backend sends in Arabic only (category, installment frequency) stay plain strings
 * and are also the keys used in filters.
 */
data class UnitListing(
    /** Digits as a string; `GET /api/units/{idOrCode}` also accepts [publicCode]. */
    val id: String,
    val publicCode: String,
    val status: UnitStatus,
    val title: LocalizedText,
    val description: LocalizedText,
    val developer: LocalizedText,
    val compound: LocalizedText,
    val place: UnitPlace,
    /** Arabic category name, e.g. "سكني". */
    val category: String,
    val type: LocalizedText,
    val specs: UnitSpecs,
    val price: UnitPrice,
    val installments: UnitInstallments,
    val delivery: UnitDelivery,
    val terms: UnitSellerTerms,
    val verification: UnitVerification,
    val highlights: UnitHighlights,
    val images: List<String>,
    val features: List<LocalizedText>,
    val viewsCount: Int,
    val offersCount: Int,
    val contractYear: Int,
    /** ISO date-time without zone, as sent. */
    val publishedAt: String?
)

data class UnitPlace(
    val location: LocalizedText,
    val regionId: Int?,
    val region: LocalizedText,
    val subAreaId: Int?,
    val subArea: LocalizedText,
    val districtId: Int?,
    val district: LocalizedText
)

data class UnitSpecs(
    val areaM2: Double,
    val bedrooms: Int,
    val bathrooms: Int,
    val floor: LocalizedText,
    val finishing: LocalizedText,
    val phaseName: String?,
    val viewOrientation: String?,
    val views: List<String>,
    val gardenAreaM2: Double?,
    val roofAreaM2: Double?,
    val parkingIncluded: Boolean,
    val clubhouseIncluded: Boolean,
    val hasStorageRoom: Boolean
)

data class UnitPrice(
    val originalContract: Long,
    /** The developer's price for a comparable unit today. */
    val currentMarket: Long,
    val paidCash: Long,
    val remaining: Long,
    val downPaymentOriginal: Long?,
    val maintenanceFee: Long,
    val overprice: Long,
    val arbitrageYieldPercent: Int?
)

data class UnitInstallments(
    val value: Long,
    /** Arabic only: "شهري", "ربع سنوي", "نصف سنوي", "سنوي". */
    val frequency: String,
    val periodYears: Double,
    val remainingCount: Int?,
    /** ISO date (yyyy-MM-dd), as sent. */
    val nextDate: String?
)

data class UnitDelivery(
    val status: LocalizedText,
    /** ISO date (yyyy-MM-dd), as sent. */
    val date: String?,
    val constructionProgress: Int?
)

data class UnitSellerTerms(
    val discountAmount: Long,
    val discountPercent: Double?,
    val negotiable: Boolean,
    val acceptsInstallmentsForCash: Boolean,
    val cashInstallmentsTerms: String?,
    val eligibleForSwap: Boolean,
    val swapTarget: LocalizedText,
    val transferFeePolicy: LocalizedText,
    val transferFeePercent: Double,
    val transferFeeBearer: String?,
    val hasLatePenalties: Boolean,
    val hasOverdueFinesDeducted: Boolean,
    val overdueFinesAmount: Long,
    val hasMaintenanceDepositPaid: Boolean,
    val taxCategory: String?,
    val taxBearer: String?
)

data class UnitVerification(
    val verifiedContract: Boolean,
    val code: String?,
    val developerStatementVerified: Boolean
)

data class UnitHighlights(
    val isHotDeal: Boolean,
    val isFeatured: Boolean,
    /** Short sales line, e.g. "خصم 150 ألف ج كاش"; blank when there is none. */
    val urgencyBadge: LocalizedText,
    val instantLiquidityEligible: Boolean,
    val onlineReservationActive: Boolean
)

/**
 * Swagger declares codes 1–10 without names (doc 05, open item 1). Public unit endpoints only return 4, so that is
 * the one named here; add the rest when the backend team sends the names.
 */
enum class UnitStatus(override val code: Int) : IntEnum {
    LISTED(4),
    UNKNOWN(-1)
}
