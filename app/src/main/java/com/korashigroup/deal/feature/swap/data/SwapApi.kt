package com.korashigroup.deal.feature.swap.data

import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.POST

/** Swap inquiries (doc 05, "Inquiries"). Staff see every request in the dashboard. */
interface SwapApi {
    @POST("api/inquiries/swap")
    suspend fun requestSwap(@Body request: SwapRequestDto): InquiryCreatedDto
}

/** Swagger `SwapRequest`. */
@Serializable
data class SwapRequestDto(
    val targetUnitId: Int,
    val name: String,
    val phone: String,
    val myPaid: Double? = null,
    val myMonthly: Double? = null,
    val myContractPrice: Double? = null,
    val notes: String? = null
)

/** Swagger `InquiryCreatedDto`; `status` is a bare enum the app does not read yet. */
@Serializable
data class InquiryCreatedDto(val id: Int = 0, val createdAt: String? = null)
