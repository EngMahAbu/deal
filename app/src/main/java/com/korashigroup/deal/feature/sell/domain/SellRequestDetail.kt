package com.korashigroup.deal.feature.sell.domain

import com.korashigroup.deal.core.model.SellRequestFigures
import com.korashigroup.deal.core.model.SellRequestStage
import com.korashigroup.deal.core.network.ApiResult

/** A file attached to a sent request. [docType] is the backend's DocumentType. */
data class SellRequestFile(val name: String, val docType: Int, val sizeBytes: Long)

/** A sent sell request, as its page shows it. */
data class SellRequestDetail(
    val code: String,
    val createdAt: String?,
    val compound: String,
    val developer: String,
    val needsInfoReason: String?,
    val canEdit: Boolean,
    val stage: SellRequestStage,
    val figures: SellRequestFigures,
    val negotiable: Boolean,
    val swap: Boolean,
    val privateListing: Boolean,
    /** Full URLs; the first is the cover. */
    val photos: List<String>,
    val documents: List<SellRequestFile>
)

interface SellRequestsRepository {
    /** One of the signed-in user's requests; NotFound when the account has no request with [code]. */
    suspend fun getRequest(code: String): ApiResult<SellRequestDetail>
}
