package com.korashigroup.deal.feature.sell.domain

import com.korashigroup.deal.core.model.SellRequestFigures
import com.korashigroup.deal.core.model.SellRequestStage
import com.korashigroup.deal.core.network.ApiResult

/** A file attached to a sent request. [docType] is the backend's DocumentType. */
data class SellRequestFile(val name: String, val docType: Int, val sizeBytes: Long)

/** The editable unit details form data matching Swagger's `SellFormDto`. */
data class SellRequestFormData(
    val areaM2: Double = 0.0,
    val bedrooms: Int = 0,
    val bathrooms: Int = 0,
    val floor: String = "",
    val phaseName: String = "",
    val unitNumber: String = "",
    val gardenAreaM2: Double = 0.0,
    val roofAreaM2: Double = 0.0,
    val finishing: String = "",
    val deliveryStatus: String = "",
    val viewOrientation: String = "",
    val parkingIncluded: Boolean = false,
    val clubhouseIncluded: Boolean = false,
    val hasStorageRoom: Boolean = false,
    val installmentValue: Long = 0L,
    val nextInstallmentDate: String = "",
    val installmentFrequency: String = "",
    val installmentsRemainingCount: Int = 0,
    val downPaymentOriginal: Long = 0L,
    val currentMarketPrice: Long = 0L,
    val hasLatePenalties: Boolean = false,
    val latePenaltiesAmount: Long = 0L,
    val deductPenaltiesFromPrice: Boolean = true,
    val maintenanceDepositPaid: Boolean = false,
    val taxCategory: String = "",
    val taxBearer: String = "",
    val willingToDiscount: Boolean = false,
    val discountAmount: Long = 0L,
    val negotiable: Boolean = false,
    val acceptsCashInstallments: Boolean = false,
    val cashInstallmentNotes: String = "",
    val eligibleForSwap: Boolean = false,
    val swapTargetType: String = "",
    val duesConfirmed: Boolean = false,
    val contractPrice: Long = 0L,
    val paidAmount: Long = 0L
)

/** A sent sell request, as its page shows it. */
data class SellRequestDetail(
    val code: String,
    val createdAt: String?,
    val compound: String,
    val developer: String,
    val needsInfoReason: String?,
    val canEdit: Boolean,
    val stage: SellRequestStage,
    val figures: SellRequestFigures,
    val negotiable: Boolean,
    val swap: Boolean,
    val privateListing: Boolean,
    val form: SellRequestFormData = SellRequestFormData(),
    /** Full URLs; the first is the cover. */
    val photos: List<String>,
    val documents: List<SellRequestFile>
)

interface SellRequestsRepository {
    /** One of the signed-in user's requests; NotFound when the account has no request with [code]. */
    suspend fun getRequest(code: String): ApiResult<SellRequestDetail>
}
