package com.korashigroup.deal.core.data.lookups

import com.korashigroup.deal.core.model.Category
import com.korashigroup.deal.core.model.Compound
import com.korashigroup.deal.core.model.Developer
import com.korashigroup.deal.core.model.District
import com.korashigroup.deal.core.model.LocalizedText
import com.korashigroup.deal.core.model.Lookups
import com.korashigroup.deal.core.model.Region
import com.korashigroup.deal.core.model.SubArea

internal fun LocalizedDto.toDomain() = LocalizedText(ar = ar, en = en)

internal fun LocationDto.toRegion() = Region(id = id, name = LocalizedText(ar, en))

internal fun LocationDto.toSubArea() =
    SubArea(id = id, name = LocalizedText(ar, en), districtsCount = districtsCount)

internal fun LocationDto.toDistrict() = District(id = id, name = LocalizedText(ar, en))

internal fun DeveloperDto.toDomain() = Developer(
    id = id,
    name = LocalizedText(ar = ar.orEmpty(), en = en ?: ar.orEmpty()),
    compoundsCount = compoundsCount,
    matches = matches.orEmpty()
)

internal fun CompoundDto.toDomain() = Compound(
    id = id,
    name = LocalizedText(
        ar = ar ?: name.orEmpty(),
        en = en ?: ar ?: name.orEmpty()
    ),
    regionId = regionId,
    subAreaId = subAreaId
)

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
