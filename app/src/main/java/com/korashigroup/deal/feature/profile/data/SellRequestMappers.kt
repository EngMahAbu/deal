package com.korashigroup.deal.feature.profile.data

import com.korashigroup.deal.feature.profile.domain.SellRequestStage
import com.korashigroup.deal.feature.profile.domain.SellRequestSummary
import kotlin.math.roundToLong

// The website's DocumentType for contract pages; having one counts as the "docs" part of the details.
private const val CONTRACT_DOC_TYPE = 1
private const val DETAILS_BASE = 20
private const val DETAILS_PART = 20

internal fun SellRequestSummaryDto.toDomain(): SellRequestSummary {
    val form = form ?: SellRequestFormDto()
    val details = detailsPercent(form)
    return SellRequestSummary(
        code = code,
        createdAt = createdAt,
        stage = stage(stage, details),
        needsInfo = !needsInfoReason.isNullOrBlank(),
        compound = form.compound.orEmpty(),
        payout = payout(form),
        detailsPercent = details
    )
}

// The website's `l0`: the server's stage, but a request with every detail in counts as being reviewed.
private fun stage(raw: String?, details: Int): SellRequestStage {
    val stage = when (raw) {
        "closed" -> return SellRequestStage.Closed
        "reviewing" -> SellRequestStage.Reviewing
        "listed" -> SellRequestStage.Listed
        "matched" -> SellRequestStage.Matched
        "transferred" -> SellRequestStage.Transferred
        else -> SellRequestStage.Received
    }
    val complete = details == SellRequestSummary.DETAILS_COMPLETE
    return if (stage == SellRequestStage.Received && complete) {
        SellRequestStage.Reviewing
    } else {
        stage
    }
}

// The website's `Km`: paid, less the discount and the arrears when they come off the price.
private fun payout(form: SellRequestFormDto): Long {
    val deducted = form.hasLatePenalties && form.deductPenaltiesFromPrice
    val fines = if (deducted) form.latePenaltiesAmount else 0.0
    val discount = if (form.willingToDiscount) form.discountAmount else 0.0
    return (form.paidAmount - fines - discount).coerceAtLeast(0.0).roundToLong()
}

// The website's `Jm`: 20% to start, plus 20% each for specs, installments, dues and the contract document.
private fun SellRequestSummaryDto.detailsPercent(form: SellRequestFormDto): Int {
    val specs =
        form.areaM2 > 0 && !form.finishing.isNullOrBlank() && !form.deliveryStatus.isNullOrBlank()
    val installments = (form.installmentValue > 0 && !form.installmentFrequency.isNullOrBlank()) ||
        form.paidAmount >= form.contractPrice
    val docs = documents.any { it.docType == CONTRACT_DOC_TYPE }
    return DETAILS_BASE +
        listOf(specs, installments, form.duesConfirmed, docs).count { it } * DETAILS_PART
}
