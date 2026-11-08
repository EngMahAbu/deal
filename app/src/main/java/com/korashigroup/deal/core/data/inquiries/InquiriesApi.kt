package com.korashigroup.deal.core.data.inquiries

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.PartMap

/**
 * Retrofit interface for DEAL inquiry endpoints (doc 05, "Inquiries, favourites, notifications").
 */
interface InquiriesApi {
    @POST("api/inquiries")
    suspend fun createInquiry(@Body request: CreateInquiryRequestDto): InquiryCreatedDto

    @POST("api/inquiries/contact")
    suspend fun submitContact(@Body request: ContactInquiryRequestDto): InquiryCreatedDto

    @POST("api/inquiries/alert")
    suspend fun submitAlert(@Body request: SearchAlertRequestDto): InquiryCreatedDto

    @POST("api/inquiries/swap")
    suspend fun submitSwap(@Body request: SwapInquiryRequestDto): InquiryCreatedDto

    @Multipart
    @POST("api/inquiries/statement")
    suspend fun submitStatement(
        @PartMap parts: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part file: MultipartBody.Part? = null
    ): InquiryCreatedDto

    @GET("api/me/inquiries")
    suspend fun myInquiries(): List<MyInquiryDto>
}
