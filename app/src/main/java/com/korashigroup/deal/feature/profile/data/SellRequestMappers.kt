package com.korashigroup.deal.feature.profile.data

import com.korashigroup.deal.core.model.SellRequestFigures
import com.korashigroup.deal.feature.profile.domain.SellRequestSummary
import kotlin.math.roundToLong

internal fun SellRequestSummaryDto.toDomain(): SellRequestSummary {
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
    return SellRequestSummary(
        code = code,
        createdAt = createdAt,
        stage = figures.stage(stage),
        needsInfo = !needsInfoReason.isNullOrBlank(),
        compound = form.compound.orEmpty(),
        payout = figures.payout,
        detailsPercent = figures.detailsPercent
    )
}
