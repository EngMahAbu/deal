package com.korashigroup.deal.core.data.units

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
import com.korashigroup.deal.core.model.UnitsQuery
import com.korashigroup.deal.core.model.intEnumOf
import kotlin.math.roundToLong

private fun text(ar: String?, en: String?) = LocalizedText(ar = ar.orEmpty(), en = en.orEmpty())

// Prices arrive as decimals with two zero places (4600000.00); the app works in whole pounds.
private fun Double.pounds(): Long = roundToLong()

internal fun UnitDto.toDomain() = UnitListing(
    id = id,
    publicCode = publicCode.orEmpty(),
    status = intEnumOf(status, UnitStatus.UNKNOWN),
    title = text(title, titleEn),
    description = text(description, descriptionEn),
    developer = text(developer, developerEn),
    compound = text(compound, compoundEn),
    place = UnitPlace(
        location = text(location, locationEn),
        regionId = regionId,
        region = text(region, regionEn),
        subAreaId = subAreaId,
        subArea = text(subArea, subAreaEn),
        districtId = districtId,
        district = text(district, districtEn)
    ),
    category = propertyCategory.orEmpty(),
    type = text(propertyType, propertyTypeEn),
    specs = UnitSpecs(
        areaM2 = areaM2,
        bedrooms = bedrooms,
        bathrooms = bathrooms,
        floor = text(floor, floorEn),
        finishing = text(finishing, finishingEn),
        phaseName = phaseName,
        viewOrientation = viewOrientation,
        views = views.orEmpty(),
        gardenAreaM2 = gardenAreaM2,
        roofAreaM2 = roofAreaM2,
        parkingIncluded = parkingIncluded,
        clubhouseIncluded = clubhouseIncluded,
        hasStorageRoom = hasStorageRoom
    ),
    price = UnitPrice(
        originalContract = originalContractPrice.pounds(),
        currentMarket = currentMarketPrice.pounds(),
        paidCash = paidCashAmount.pounds(),
        remaining = remainingAmount.pounds(),
        downPaymentOriginal = downPaymentOriginal?.pounds(),
        maintenanceFee = maintenanceFee.pounds(),
        overprice = overpriceAmount.pounds(),
        arbitrageYieldPercent = arbitrageYieldPercent
    ),
    installments = UnitInstallments(
        value = installmentValue.pounds(),
        frequency = installmentFrequency.orEmpty(),
        periodYears = installmentPeriodYears,
        remainingCount = installmentsRemainingCount,
        nextDate = nextInstallmentDate
    ),
    delivery = UnitDelivery(
        status = text(deliveryStatus, deliveryStatusEn),
        date = deliveryDate,
        constructionProgress = constructionProgress
    ),
    terms = UnitSellerTerms(
        discountAmount = sellerWillingDiscountAmount.pounds(),
        discountPercent = sellerWillingDiscountPercent,
        negotiable = negotiable,
        acceptsInstallmentsForCash = acceptsInstallmentsForCash,
        cashInstallmentsTerms = cashInstallmentsTerms,
        eligibleForSwap = eligibleForSwap,
        swapTarget = text(swapTargetType, swapTargetTypeEn),
        transferFeePolicy = text(transferFeePolicy, transferFeePolicyEn),
        transferFeePercent = transferFeePercent,
        transferFeeBearer = transferFeeBearer,
        hasLatePenalties = hasLatePenalties,
        hasOverdueFinesDeducted = hasOverdueFinesDeducted,
        overdueFinesAmount = overdueFinesAmount.pounds(),
        hasMaintenanceDepositPaid = hasMaintenanceDepositPaid,
        taxCategory = taxCategory,
        taxBearer = taxBearer
    ),
    verification = UnitVerification(
        verifiedContract = verifiedContract,
        code = verificationCode,
        developerStatementVerified = developerAccountStatementVerified
    ),
    highlights = UnitHighlights(
        isHotDeal = isHotDeal,
        isFeatured = isFeatured,
        urgencyBadge = text(urgencyBadge, urgencyBadgeEn),
        instantLiquidityEligible = instantLiquidityEligible,
        onlineReservationActive = onlineReservationActive
    ),
    images = images.orEmpty(),
    features = features.orEmpty().mapIndexed { index, ar ->
        LocalizedText(ar, featuresEn?.getOrNull(index).orEmpty())
    },
    viewsCount = viewsCount,
    offersCount = offersCount,
    contractYear = contractYear,
    publishedAt = publishedAt
)

// Empty lists and false flags are left out, so the URL only carries the filters the user set.
private fun <T> List<T>.orNull(): List<T>? = ifEmpty { null }

private fun Boolean.orNull(): Boolean? = takeIf { it }

internal suspend fun UnitsApi.getUnitsPage(query: UnitsQuery, page: Int, pageSize: Int) = getUnits(
    query = query.query?.takeIf { it.isNotBlank() },
    regionIds = query.regionIds.orNull(),
    subAreaIds = query.subAreaIds.orNull(),
    districtIds = query.districtIds.orNull(),
    categories = query.categories.orNull(),
    types = query.types.orNull(),
    developers = query.developers.orNull(),
    bedrooms = query.bedrooms,
    areaMin = query.areaMin,
    areaMax = query.areaMax,
    priceMin = query.priceMin,
    priceMax = query.priceMax,
    maxCash = query.maxCash,
    delivery = query.delivery.orNull(),
    finishing = query.finishing.orNull(),
    frequency = query.frequency.orNull(),
    discounted = query.discounted.orNull(),
    negotiable = query.negotiable.orNull(),
    swappable = query.swappable.orNull(),
    noTransferFee = query.noTransferFee.orNull(),
    noPenalties = query.noPenalties.orNull(),
    featuredOnly = query.featuredOnly.orNull(),
    sort = query.sort.key,
    page = page,
    pageSize = pageSize
)
