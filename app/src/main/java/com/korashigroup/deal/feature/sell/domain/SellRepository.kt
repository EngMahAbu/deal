package com.korashigroup.deal.feature.sell.domain

import com.korashigroup.deal.core.network.ApiResult

/** Everything the sell form sends. Names are the Arabic ones the website sends; files are content URIs. */
data class SellSubmission(
    val ownerName: String,
    val ownerPhone: String,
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

/** The request is in; [failedUploads] files did not make it and can be added later from My account. */
data class SellSent(val code: String, val failedUploads: Int)

interface SellRepository {
    /** Creates the request, then uploads its documents and photos, as the website does. */
    suspend fun send(submission: SellSubmission): ApiResult<SellSent>
}
