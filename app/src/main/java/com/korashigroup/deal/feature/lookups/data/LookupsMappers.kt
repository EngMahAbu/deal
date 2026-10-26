package com.korashigroup.deal.feature.lookups.data

import com.korashigroup.deal.core.model.LocalizedText
import com.korashigroup.deal.feature.lookups.domain.Category
import com.korashigroup.deal.feature.lookups.domain.District
import com.korashigroup.deal.feature.lookups.domain.Lookups
import com.korashigroup.deal.feature.lookups.domain.Region
import com.korashigroup.deal.feature.lookups.domain.SubArea

internal fun LocalizedDto.toDomain() = LocalizedText(ar = ar, en = en)

internal fun LocationDto.toRegion() = Region(id = id, name = LocalizedText(ar, en))

internal fun LocationDto.toSubArea() =
    SubArea(id = id, name = LocalizedText(ar, en), districtsCount = districtsCount)

internal fun LocationDto.toDistrict() = District(id = id, name = LocalizedText(ar, en))

internal fun LookupsDto.toDomain() = Lookups(
    regions = regions.map { it.toRegion() },
    categories = categories.map { category ->
        Category(
            name = category.toDomain(),
            types = typesByCategory[category.ar].orEmpty().map { it.toDomain() }
        )
    },
    deliveryStatuses = deliveryStatuses.map { it.toDomain() },
    finishings = finishings.map { it.toDomain() },
    frequencies = frequencies,
    developers = developers,
    subAreaNames = subAreas
)
