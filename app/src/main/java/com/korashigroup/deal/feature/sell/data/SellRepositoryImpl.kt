package com.korashigroup.deal.feature.sell.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.core.network.safeApiCall
import com.korashigroup.deal.feature.sell.domain.SellDraftResult
import com.korashigroup.deal.feature.sell.domain.SellRepository
import com.korashigroup.deal.feature.sell.domain.SellSubmission
import com.korashigroup.deal.feature.sell.domain.SellUploads
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Retrofit

private const val FALLBACK_TYPE = "application/octet-stream"

/**
 * The website's send (its `createRequest`) in three calls the ViewModel runs in order: save the form as a draft,
 * upload the papers and photos to it, then submit it. The server checks the required papers on submit, so they
 * must be up first. A file that fails to upload is counted, not fatal; the submit then says what is missing.
 */
class SellRepositoryImpl @Inject constructor(
    private val api: SellApi,
    private val json: Json,
    @ApplicationContext private val context: Context
) : SellRepository {

    override suspend fun saveDraft(
        form: SellFormDto,
        code: String?,
        token: String?
    ): ApiResult<SellDraftResult> {
        return if (code.isNullOrBlank()) {
            when (val created = safeApiCall(json) { api.create(form, draft = true) }) {
                is ApiResult.Success -> {
                    val respCode = created.data.code ?: return ApiResult.Failure(DataError.Unknown)
                    ApiResult.Success(SellDraftResult(respCode, created.data.accessToken))
                }

                is ApiResult.Failure -> created
            }
        } else {
            when (
                val updated = safeApiCall(json) {
                    api.update(code, form, draft = true, token = token)
                }
            ) {
                is ApiResult.Success -> ApiResult.Success(SellDraftResult(code, token))
                is ApiResult.Failure -> updated
            }
        }
    }

    override suspend fun uploadFiles(
        code: String,
        token: String?,
        documents: List<Pair<Int, String>>,
        photos: List<String>
    ): SellUploads {
        val documentResults = coroutineScope {
            documents.map { (docType, uri) ->
                async {
                    uri to upload(uri) { part ->
                        api.uploadDocument(code, token, docType.toString().toRequestBody(), part)
                    }
                }
            }.awaitAll()
        }
        // One by one, as the website does, so the first photo stays the card photo.
        val photoResults = photos.map { uri ->
            uri to
                upload(uri) { api.uploadPhoto(code, token, it) }
        }
        val all = documentResults + photoResults
        return SellUploads(
            uploaded = all.filter { it.second }.mapTo(mutableSetOf()) { it.first },
            failed = all.count { !it.second }
        )
    }

    override suspend fun submit(
        code: String,
        token: String?,
        submission: SellSubmission
    ): ApiResult<Unit> = when (
        val result = safeApiCall(json) {
            api.update(code, submission.toDto(), draft = false, token = token)
        }
    ) {
        is ApiResult.Success -> ApiResult.Success(Unit)
        is ApiResult.Failure -> result
    }

    /** Reads the picked file and sends it as the `file` part; false when it could not be read or sent. */
    private suspend fun upload(uri: String, send: suspend (MultipartBody.Part) -> Unit): Boolean {
        val part = withContext(Dispatchers.IO) { filePart(Uri.parse(uri)) } ?: return false
        return safeApiCall(json) { send(part) } is ApiResult.Success
    }

    private fun filePart(uri: Uri): MultipartBody.Part? = runCatching {
        val resolver = context.contentResolver
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        val type = resolver.getType(uri) ?: FALLBACK_TYPE
        val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { if (it.moveToFirst()) it.getString(0) else null }
            ?: uri.lastPathSegment.orEmpty()
        MultipartBody.Part.createFormData(
            "file",
            name,
            bytes.toRequestBody(type.toMediaTypeOrNull())
        )
    }.getOrNull()
}

private fun SellSubmission.toDto() = SellFormDto(
    ownerName = ownerName,
    ownerPhone = ownerPhone,
    ownerAltPhone = ownerAltPhone,
    ownerNationality = ownerNationality,
    regionId = regionId,
    region = region,
    subAreaId = subAreaId,
    subArea = subArea,
    districtId = districtId,
    district = district,
    developer = developer,
    compound = compound,
    propertyCategory = category,
    propertyType = type,
    alreadyDelivered = alreadyDelivered,
    deliveryStatus = deliveryStatus,
    deliveryDate = deliveryDate,
    contractPrice = contractPrice.toDouble(),
    paidAmount = paid.toDouble(),
    installmentFrequency = installments?.frequency,
    installmentValue = (installments?.value ?: 0L).toDouble(),
    installmentsRemainingCount = installments?.count ?: 0,
    installmentPeriodYears = (installments?.years ?: 0).toDouble(),
    hasLatePenalties = hasFines,
    latePenaltiesAmount = fines.toDouble(),
    // The website's default: arrears come off the seller's payout on transfer day.
    deductPenaltiesFromPrice = true,
    currentMarketPrice = marketPrice.toDouble(),
    willingToDiscount = discount,
    discountAmount = discountAmount.toDouble(),
    negotiable = negotiable,
    eligibleForSwap = swap,
    swapTargetType = swapTarget.ifBlank { null },
    // The form cannot be sent without the three rules ticked.
    ackOwner = true,
    ackNoOverprice = true,
    ackDeclareDues = true
)

@Module
@InstallIn(SingletonComponent::class)
abstract class SellModule {
    @Binds
    abstract fun bindSellRepository(impl: SellRepositoryImpl): SellRepository

    companion object {
        @Provides
        @Singleton
        fun provideSellApi(retrofit: Retrofit): SellApi = retrofit.create(SellApi::class.java)
    }
}
