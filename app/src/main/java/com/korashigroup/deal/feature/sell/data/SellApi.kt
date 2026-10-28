package com.korashigroup.deal.feature.sell.data

import kotlinx.serialization.Serializable
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

/** Sell requests (doc 05, "Sell requests"). Uploads carry the request's own token, as the website sends them. */
interface SellApi {
    /** The signed-in user's requests, in full. */
    @GET("api/me/sell-requests")
    suspend fun mySellRequests(): List<SellRequestDto>

    @POST("api/sell-requests")
    suspend fun create(@Body form: SellFormDto): CreateSellRequestResponseDto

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
    val ownerName: String,
    val ownerPhone: String,
    val regionId: Int? = null,
    val region: String? = null,
    val subAreaId: Int? = null,
    val subArea: String? = null,
    val districtId: Int? = null,
    val district: String? = null,
    val developer: String,
    val compound: String,
    val propertyCategory: String,
    val propertyType: String,
    val alreadyDelivered: Boolean,
    val deliveryStatus: String,
    val deliveryDate: String? = null,
    val contractPrice: Double,
    val paidAmount: Double,
    val hasLatePenalties: Boolean,
    val latePenaltiesAmount: Double,
    val deductPenaltiesFromPrice: Boolean,
    val currentMarketPrice: Double,
    val willingToDiscount: Boolean,
    val discountAmount: Double,
    val negotiable: Boolean,
    val eligibleForSwap: Boolean,
    val swapTargetType: String? = null,
    val ackOwner: Boolean,
    val ackNoOverprice: Boolean,
    val ackDeclareDues: Boolean
)

/** Swagger's `CreateSellRequestResponse`; the full `request` is not needed by the app yet. */
@Serializable
data class CreateSellRequestResponseDto(val code: String? = null, val accessToken: String? = null)
