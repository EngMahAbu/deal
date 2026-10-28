package com.korashigroup.deal.feature.profile.data

import kotlinx.serialization.Serializable
import retrofit2.http.GET

/** Read-only lists behind the My account counts (doc 05, "Sell requests" and favourites). */
interface AccountApi {
    @GET("api/me/sell-requests")
    suspend fun mySellRequests(): List<SellRequestSummaryDto>

    /** Ids of the saved units. */
    @GET("api/me/favorites")
    suspend fun myFavoriteIds(): List<Int>
}

/** The fields of Swagger's `SellRequestDto` the account list needs. `stage` is a word (`received`, …), not a number. */
@Serializable
data class SellRequestSummaryDto(
    val code: String = "",
    val createdAt: String? = null,
    val stage: String? = null,
    val needsInfoReason: String? = null,
    val form: SellRequestFormDto? = null,
    val documents: List<SellRequestDocumentDto> = emptyList()
)

/** The parts of `SellFormDto` behind "You'll get" and "Details %". */
@Serializable
data class SellRequestFormDto(
    val compound: String? = null,
    val contractPrice: Double = 0.0,
    val paidAmount: Double = 0.0,
    val hasLatePenalties: Boolean = false,
    val latePenaltiesAmount: Double = 0.0,
    val deductPenaltiesFromPrice: Boolean = true,
    val willingToDiscount: Boolean = false,
    val discountAmount: Double = 0.0,
    val areaM2: Double = 0.0,
    val finishing: String? = null,
    val deliveryStatus: String? = null,
    val installmentValue: Double = 0.0,
    val installmentFrequency: String? = null,
    val duesConfirmed: Boolean = false
)

@Serializable
data class SellRequestDocumentDto(val docType: Int = 0)
