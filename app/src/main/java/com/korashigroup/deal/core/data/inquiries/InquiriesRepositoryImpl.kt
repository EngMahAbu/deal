package com.korashigroup.deal.core.data.inquiries

import com.korashigroup.deal.core.model.ContactInquiry
import com.korashigroup.deal.core.model.InquiryCreated
import com.korashigroup.deal.core.model.InquiryStatus
import com.korashigroup.deal.core.model.InquiryType
import com.korashigroup.deal.core.model.SearchAlertInquiry
import com.korashigroup.deal.core.model.StatementInquiry
import com.korashigroup.deal.core.model.UserInquiry
import com.korashigroup.deal.core.model.ViewingInquiry
import com.korashigroup.deal.core.model.intEnumOf
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.safeApiCall
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

@Singleton
class InquiriesRepositoryImpl @Inject constructor(
    private val api: InquiriesApi,
    private val json: Json
) : InquiriesRepository {

    override suspend fun submitViewingInquiry(inquiry: ViewingInquiry): ApiResult<InquiryCreated> =
        safeApiCall(json) {
            api.createInquiry(
                CreateInquiryRequestDto(
                    contactName = inquiry.name.trim(),
                    contactPhone = inquiry.phone.replace(" ", ""),
                    inquiryType = InquiryType.BOOKING.code,
                    unitId = inquiry.unitId.toIntOrNull(),
                    message = inquiry.message?.trim()?.takeIf { it.isNotBlank() },
                    preferredDate = inquiry.preferredDate?.trim()?.takeIf { it.isNotBlank() }
                )
            ).toDomain()
        }

    override suspend fun submitContactInquiry(inquiry: ContactInquiry): ApiResult<InquiryCreated> =
        safeApiCall(json) {
            api.submitContact(
                ContactInquiryRequestDto(
                    topic = inquiry.topic.key,
                    name = inquiry.name.trim(),
                    phone = inquiry.phone.replace(" ", ""),
                    message = inquiry.message.trim()
                )
            ).toDomain()
        }

    override suspend fun submitStatementInquiry(
        inquiry: StatementInquiry
    ): ApiResult<InquiryCreated> = safeApiCall(json) {
        val textMediaType = "text/plain".toMediaType()
        val parts = mutableMapOf<String, RequestBody>(
            "Name" to inquiry.name.trim().toRequestBody(textMediaType),
            "Phone" to inquiry.phone.replace(" ", "").toRequestBody(textMediaType),
            "Developer" to inquiry.developer.trim().toRequestBody(textMediaType),
            "ContractPrice" to formatAmount(inquiry.contractPrice).toRequestBody(textMediaType),
            "PaidAmount" to formatAmount(inquiry.paidAmount).toRequestBody(textMediaType),
            "HasLatePenalties" to
                inquiry.hasLatePenalties.toString().toRequestBody(textMediaType)
        )
        if (!inquiry.compound.isNullOrBlank()) {
            parts["Compound"] = inquiry.compound.trim().toRequestBody(textMediaType)
        }
        val latePenalties = inquiry.latePenaltiesAmount
        if (inquiry.hasLatePenalties && latePenalties != null && latePenalties > 0) {
            parts["LatePenaltiesAmount"] =
                formatAmount(latePenalties).toRequestBody(textMediaType)
        } else {
            parts["LatePenaltiesAmount"] = "0".toRequestBody(textMediaType)
        }

        val filePart = inquiry.attachment?.let { file ->
            val mediaType =
                file.mimeType.toMediaTypeOrNull() ?: "application/octet-stream".toMediaType()
            val requestBody = file.bytes.toRequestBody(mediaType)
            MultipartBody.Part.createFormData("file", file.fileName, requestBody)
        }

        api.submitStatement(parts, filePart).toDomain()
    }

    override suspend fun submitSearchAlert(inquiry: SearchAlertInquiry): ApiResult<InquiryCreated> =
        safeApiCall(json) {
            val filtersElement = inquiry.filtersJson?.let {
                runCatching { json.parseToJsonElement(it) }.getOrNull()
            }
            api.submitAlert(
                SearchAlertRequestDto(
                    phone = inquiry.phone.replace(" ", ""),
                    name = inquiry.name?.trim()?.takeIf { it.isNotBlank() },
                    summary = inquiry.summary?.trim()?.takeIf { it.isNotBlank() },
                    filters = filtersElement
                )
            ).toDomain()
        }

    override suspend fun getMyInquiries(): ApiResult<List<UserInquiry>> = safeApiCall(json) {
        api.myInquiries().map { it.toDomain() }
    }

    private fun formatAmount(amount: Double): String =
        if (amount % 1.0 == 0.0) amount.toLong().toString() else amount.toString()
}

internal fun InquiryCreatedDto.toDomain() = InquiryCreated(
    id = id,
    createdAt = createdAt
)

internal fun MyInquiryDto.toDomain() = UserInquiry(
    id = id,
    unitId = unitId?.toString(),
    unitTitle = unitTitle,
    type = intEnumOf(inquiryType, InquiryType.UNKNOWN),
    status = intEnumOf(status, InquiryStatus.UNKNOWN),
    message = message,
    createdAt = createdAt
)
