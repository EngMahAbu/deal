package com.korashigroup.deal.feature.sell.domain

import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.feature.sell.data.SellFormDto

/** Everything the sell form sends. Names are the Arabic ones the website sends; files are content URIs. */
data class SellSubmission(
    val ownerName: String,
    val ownerPhone: String,
    val ownerAltPhone: String?,
    /** The country code the website sends, such as "EG". */
    val ownerNationality: String,
    val regionId: Int?,
    val region: String?,
    val subAreaId: Int?,
    val subArea: String?,
    val districtId: Int?,
    val district: String?,
    val developer: String,
    val compound: String,
    val category: String,
    val type: String,
    val alreadyDelivered: Boolean,
    val deliveryStatus: String,
    /** "2027-06" when not delivered yet. */
    val deliveryDate: String?,
    val contractPrice: Long,
    val paid: Long,
    /** Null when the unit is fully paid. */
    val installments: SellInstallments?,
    val hasFines: Boolean,
    val fines: Long,
    val marketPrice: Long,
    val discount: Boolean,
    val discountAmount: Long,
    val negotiable: Boolean,
    val swap: Boolean,
    val swapTarget: String,
    /** (DocumentType, uri) for every document file. */
    val documents: List<Pair<Int, String>>,
    val photos: List<String>
)

/** What is left to pay the developer: the website's frequency word, one installment, how many and over how many years. */
data class SellInstallments(val frequency: String, val value: Long, val count: Int, val years: Int)

/** The request is in; [failedUploads] files did not make it and can be added later from My account. */
data class SellSent(val code: String, val failedUploads: Int)

/** Draft save result holding the code and optional access token. */
data class SellDraftResult(val code: String, val accessToken: String?)

interface SellRepository {
    /** Saves a server draft of the request. */
    suspend fun saveDraft(
        form: SellFormDto,
        code: String? = null,
        token: String? = null
    ): ApiResult<SellDraftResult>

    /** Creates or finalizes the request, then uploads its documents and photos, as the website does. */
    suspend fun send(
        submission: SellSubmission,
        draftCode: String? = null,
        draftToken: String? = null
    ): ApiResult<SellSent>
}
