package com.korashigroup.deal.feature.sell.data

import kotlinx.serialization.Serializable
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

/** Sell requests (doc 05, "Sell requests"). Uploads carry the request's own token, as the website sends them. */
interface SellApi {
    /** The signed-in user's requests, in full. */
    @GET("api/me/sell-requests")
    suspend fun mySellRequests(): List<SellRequestDto>

    @POST("api/sell-requests")
    suspend fun create(
        @Body form: SellFormDto,
        @Query("draft") draft: Boolean = false
    ): CreateSellRequestResponseDto

    @PUT("api/sell-requests/{code}")
    suspend fun update(
        @Path("code") code: String,
        @Body form: SellFormDto,
        @Query("draft") draft: Boolean = false,
        @Header(REQUEST_TOKEN) token: String? = null
    ): SellRequestDto

    @GET("api/sell-requests/{code}/track")
    suspend fun track(@Path("code") code: String): SellRequestTrackerDto

    @Multipart
    @POST("api/sell-requests/{code}/documents")
    suspend fun uploadDocument(
        @Path("code") code: String,
        @Header(REQUEST_TOKEN) token: String?,
        @Part("docType") docType: RequestBody,
        @Part file: MultipartBody.Part
    )

    @Multipart
    @POST("api/sell-requests/{code}/photos")
    suspend fun uploadPhoto(
        @Path("code") code: String,
        @Header(REQUEST_TOKEN) token: String?,
        @Part file: MultipartBody.Part
    )

    private companion object {
        const val REQUEST_TOKEN = "X-Request-Token"
    }
}

/** The fields of Swagger's `SellFormDto` the app fills; the rest keep the server's defaults. */
@Serializable
data class SellFormDto(
    val ownerName: String? = null,
    val ownerPhone: String? = null,
    val ownerAltPhone: String? = null,
    val ownerNationality: String? = null,
    val regionId: Int? = null,
    val region: String? = null,
    val subAreaId: Int? = null,
    val subArea: String? = null,
    val districtId: Int? = null,
    val district: String? = null,
    val developer: String? = null,
    val compound: String? = null,
    val propertyCategory: String? = null,
    val propertyType: String? = null,
    val alreadyDelivered: Boolean? = null,
    val deliveryStatus: String? = null,
    val deliveryDate: String? = null,
    val contractPrice: Double = 0.0,
    val paidAmount: Double = 0.0,
    val installmentFrequency: String? = null,
    val installmentValue: Double = 0.0,
    val installmentsRemainingCount: Int = 0,
    val installmentPeriodYears: Double = 0.0,
    val hasLatePenalties: Boolean = false,
    val latePenaltiesAmount: Double = 0.0,
    val deductPenaltiesFromPrice: Boolean = true,
    val currentMarketPrice: Double = 0.0,
    val willingToDiscount: Boolean = false,
    val discountAmount: Double = 0.0,
    val negotiable: Boolean = false,
    val eligibleForSwap: Boolean = false,
    val swapTargetType: String? = null,
    val ackOwner: Boolean = false,
    val ackNoOverprice: Boolean = false,
    val ackDeclareDues: Boolean = false
)

/** Swagger's `CreateSellRequestResponse`; the full `request` is not needed by the app yet. */
@Serializable
data class CreateSellRequestResponseDto(val code: String? = null, val accessToken: String? = null)

/** Swagger's `SellRequestTrackerDto`. */
@Serializable
data class SellRequestTrackerDto(
    val code: String? = null,
    val stage: String? = null,
    val compound: String? = null,
    val developer: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)
