package com.korashigroup.deal.core.ui.unit

import com.korashigroup.deal.core.model.LocalizedText
import com.korashigroup.deal.core.model.UnitDelivery
import com.korashigroup.deal.core.model.UnitHighlights
import com.korashigroup.deal.core.model.UnitInstallments
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.model.UnitPlace
import com.korashigroup.deal.core.model.UnitPrice
import com.korashigroup.deal.core.model.UnitSellerTerms
import com.korashigroup.deal.core.model.UnitSpecs
import com.korashigroup.deal.core.model.UnitStatus
import com.korashigroup.deal.core.model.UnitVerification

// Units for @Preview and UI tests, modelled on the live listing WHD-10001 (demo data, no personal details).

private val empty = LocalizedText("", "")

/** Discounted, verified, negotiable: shows every badge. */
internal val previewUnit = UnitListing(
    id = "1",
    publicCode = "WHD-10001",
    status = UnitStatus.LISTED,
    title = LocalizedText(
        "شقة فاخرة في بالم هيلز التجمع",
        "Luxury apartment in Palm Hills New Cairo"
    ),
    description = empty,
    developer = LocalizedText("بالم هيلز للتعمير (Palm Hills)", "Palm Hills Developments"),
    compound = LocalizedText("كمبوند بالم هيلز نيو كايرو", "Palm Hills New Cairo"),
    place = UnitPlace(
        location = LocalizedText("التجمع الخامس، القاهرة الجديدة", "Fifth Settlement, New Cairo"),
        regionId = 1,
        region = LocalizedText("قاهرة", "Cairo"),
        subAreaId = 1,
        subArea = LocalizedText("القاهرة الجديدة", "New Cairo"),
        districtId = null,
        district = empty
    ),
    category = "سكني",
    type = LocalizedText("شقة", "Apartment"),
    specs = UnitSpecs(
        areaM2 = 175.0,
        bedrooms = 3,
        bathrooms = 3,
        floor = empty,
        finishing = LocalizedText("نصف تشطيب", "Semi-Finished"),
        phaseName = null,
        viewOrientation = null,
        views = emptyList(),
        gardenAreaM2 = null,
        roofAreaM2 = null,
        parkingIncluded = false,
        clubhouseIncluded = false,
        hasStorageRoom = false
    ),
    price = UnitPrice(
        originalContract = 4_600_000,
        currentMarket = 8_900_000,
        paidCash = 1_850_000,
        remaining = 2_750_000,
        downPaymentOriginal = null,
        maintenanceFee = 230_000,
        overprice = 0,
        arbitrageYieldPercent = 93
    ),
    installments = UnitInstallments(
        value = 137_500,
        frequency = "ربع سنوي",
        periodYears = 5.0,
        remainingCount = null,
        nextDate = "2026-11-15"
    ),
    delivery = UnitDelivery(LocalizedText("استلام 2027", "Delivery 2027"), "2027-06-30", 82),
    terms = UnitSellerTerms(
        discountAmount = 150_000,
        discountPercent = 8.0,
        negotiable = true,
        acceptsInstallmentsForCash = true,
        cashInstallmentsTerms = null,
        eligibleForSwap = true,
        swapTarget = empty,
        transferFeePolicy = LocalizedText("معفي من رسوم التنازل", "Exempt from Transfer Fees"),
        transferFeePercent = 0.0,
        transferFeeBearer = null,
        hasLatePenalties = false,
        hasOverdueFinesDeducted = false,
        overdueFinesAmount = 0,
        hasMaintenanceDepositPaid = false,
        taxCategory = null,
        taxBearer = null
    ),
    verification = UnitVerification(
        verifiedContract = true,
        code = "WHD-PH-8821",
        developerStatementVerified = true
    ),
    highlights = UnitHighlights(
        isHotDeal = true,
        isFeatured = true,
        urgencyBadge = empty,
        instantLiquidityEligible = true,
        onlineReservationActive = true
    ),
    images = emptyList(),
    features = emptyList(),
    viewsCount = 1424,
    offersCount = 0,
    contractYear = 2022,
    publishedAt = "2026-10-06T09:30:47"
)

/** No discount, not negotiable, not verified: only the basic facts. */
internal val previewUnitPlain = previewUnit.copy(
    id = "2",
    terms = previewUnit.terms.copy(discountAmount = 0, discountPercent = null, negotiable = false),
    verification = previewUnit.verification.copy(verifiedContract = false)
)
