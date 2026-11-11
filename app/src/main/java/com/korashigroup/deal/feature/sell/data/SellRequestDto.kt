package com.korashigroup.deal.feature.sell.data

import kotlinx.serialization.Serializable

/** The fields of Swagger's `SellRequestDto` the request page shows. `stage` is a word (`received`, …). */
@Serializable
data class SellRequestDto(
    val code: String = "",
    val createdAt: String? = null,
    val stage: String? = null,
    val needsInfoReason: String? = null,
    val canEdit: Boolean = false,
    val form: SellRequestFormDto? = null,
    val documents: List<SellRequestDocumentDto> = emptyList(),
    val photos: List<String> = emptyList()
)

@Serializable
data class SellRequestFormDto(
    val compound: String? = null,
    val developer: String? = null,
    val contractPrice: Double = 0.0,
    val paidAmount: Double = 0.0,
    val hasLatePenalties: Boolean = false,
    val latePenaltiesAmount: Double = 0.0,
    val deductPenaltiesFromPrice: Boolean = true,
    val willingToDiscount: Boolean = false,
    val discountAmount: Double = 0.0,
    val negotiable: Boolean = false,
    val eligibleForSwap: Boolean = false,
    val privateListing: Boolean = false,
    val areaM2: Double = 0.0,
    val finishing: String? = null,
    val deliveryStatus: String? = null,
    val installmentValue: Double = 0.0,
    val installmentFrequency: String? = null,
    val duesConfirmed: Boolean = false,
    val bedrooms: Int = 0,
    val bathrooms: Int = 0,
    val floor: String? = null,
    val phaseName: String? = null,
    val unitNumber: String? = null,
    val gardenAreaM2: Double = 0.0,
    val roofAreaM2: Double = 0.0,
    val viewOrientation: String? = null,
    val parkingIncluded: Boolean = false,
    val clubhouseIncluded: Boolean = false,
    val hasStorageRoom: Boolean = false,
    val downPaymentOriginal: Double = 0.0,
    val currentMarketPrice: Double = 0.0,
    val installmentsRemainingCount: Int = 0,
    val nextInstallmentDate: String? = null,
    val maintenanceDepositPaid: Boolean = false,
    val taxCategory: String? = null,
    val taxBearer: String? = null,
    val acceptsCashInstallments: Boolean = false,
    val cashInstallmentNotes: String? = null,
    val swapTargetType: String? = null
)

/** Swagger's `SellRequestDocumentDto`. */
@Serializable
data class SellRequestDocumentDto(
    val id: Int = 0,
    val docType: Int = 0,
    val originalName: String? = null,
    val fileSizeBytes: Long = 0
)
