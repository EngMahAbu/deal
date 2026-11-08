package com.korashigroup.deal.core.data.inquiries

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/**
 * DTO matching Swagger `Aqar.Application.Inquiries.CreateInquiryRequest`.
 */
@Serializable
data class CreateInquiryRequestDto(
    val contactName: String? = null,
    val contactPhone: String? = null,
    val inquiryType: Int,
    val unitId: Int? = null,
    val contactEmail: String? = null,
    val message: String? = null,
    val offerAmount: Double? = null,
    val preferredDate: String? = null
)

/**
 * DTO matching Swagger `Aqar.Application.Inquiries.ContactRequest`.
 */
@Serializable
data class ContactInquiryRequestDto(
    val topic: String? = null,
    val name: String? = null,
    val phone: String? = null,
    val message: String? = null
)

/**
 * DTO matching Swagger `Aqar.Application.Inquiries.SearchAlertRequest`.
 */
@Serializable
data class SearchAlertRequestDto(
    val phone: String? = null,
    val name: String? = null,
    val summary: String? = null,
    val filters: JsonElement? = null
)

/**
 * DTO matching Swagger `Aqar.Application.Inquiries.SwapRequest`.
 */
@Serializable
data class SwapInquiryRequestDto(
    val targetUnitId: Int,
    val name: String? = null,
    val phone: String? = null,
    val myPaid: Double? = null,
    val myMonthly: Double? = null,
    val notes: String? = null
)

/**
 * DTO matching Swagger `Aqar.Application.Inquiries.InquiryCreatedDto`.
 */
@Serializable
data class InquiryCreatedDto(
    val id: Int = 0,
    val status: Int? = null,
    val createdAt: String? = null
)

/**
 * DTO matching Swagger `Aqar.Application.Inquiries.MyInquiryDto`.
 */
@Serializable
data class MyInquiryDto(
    val id: Int = 0,
    val unitId: Int? = null,
    val unitTitle: String? = null,
    val inquiryType: Int? = null,
    val status: Int? = null,
    val message: String? = null,
    val createdAt: String? = null
)
