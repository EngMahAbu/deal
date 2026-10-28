package com.korashigroup.deal.feature.sell.data

import com.korashigroup.deal.BuildConfig
import com.korashigroup.deal.core.model.SellRequestFigures
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.core.network.safeApiCall
import com.korashigroup.deal.feature.sell.domain.SellRequestDetail
import com.korashigroup.deal.feature.sell.domain.SellRequestFile
import com.korashigroup.deal.feature.sell.domain.SellRequestsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import kotlin.math.roundToLong
import kotlinx.serialization.json.Json

/**
 * Reads a request from the account's list (`/api/me/sell-requests`), which needs only the sign-in; the single
 * request endpoint wants the token the request was sent with, which only the sending device has.
 */
class SellRequestsRepositoryImpl @Inject constructor(
    private val api: SellApi,
    private val json: Json
) : SellRequestsRepository {
    override suspend fun getRequest(code: String): ApiResult<SellRequestDetail> {
        val result = safeApiCall(json) { api.mySellRequests() }
        if (result is ApiResult.Failure) return result
        val request = (result as ApiResult.Success).data.firstOrNull { it.code == code }
            ?: return ApiResult.Failure(DataError.NotFound())
        return ApiResult.Success(request.toDomain())
    }
}

private fun SellRequestDto.toDomain(): SellRequestDetail {
    val form = form ?: SellRequestFormDto()
    val figures = SellRequestFigures(
        contractPrice = form.contractPrice.roundToLong(),
        paid = form.paidAmount.roundToLong(),
        hasFines = form.hasLatePenalties,
        fines = form.latePenaltiesAmount.roundToLong(),
        deductFines = form.deductPenaltiesFromPrice,
        discountOn = form.willingToDiscount,
        discount = form.discountAmount.roundToLong(),
        areaM2 = form.areaM2,
        finishing = form.finishing,
        deliveryStatus = form.deliveryStatus,
        installmentValue = form.installmentValue.roundToLong(),
        installmentFrequency = form.installmentFrequency,
        duesConfirmed = form.duesConfirmed,
        hasContractDocument = documents.any { it.docType == SellRequestFigures.CONTRACT_DOC_TYPE }
    )
    return SellRequestDetail(
        code = code,
        createdAt = createdAt,
        compound = form.compound.orEmpty(),
        developer = form.developer.orEmpty(),
        needsInfoReason = needsInfoReason?.takeIf { it.isNotBlank() },
        canEdit = canEdit,
        stage = figures.stage(stage),
        figures = figures,
        negotiable = form.negotiable,
        swap = form.eligibleForSwap,
        privateListing = form.privateListing,
        photos = photos.map(::absoluteUrl),
        documents = documents.map {
            SellRequestFile(it.originalName.orEmpty(), it.docType, it.fileSizeBytes)
        }
    )
}

// The server lists uploads as site paths ("/uploads/…"), as the website loads them from its own host.
private fun absoluteUrl(path: String): String =
    if (path.startsWith("/")) BuildConfig.API_BASE_URL.trimEnd('/') + path else path

@Module
@InstallIn(SingletonComponent::class)
abstract class SellRequestsModule {
    @Binds
    abstract fun bindSellRequestsRepository(
        impl: SellRequestsRepositoryImpl
    ): SellRequestsRepository
}
