package com.korashigroup.deal.core.data.lookups

import kotlinx.serialization.Serializable

// Mirror the live responses (captured 2026-10-26); Swagger does not describe these shapes in detail.

@Serializable
data class LookupsDto(
    val regions: List<LocationDto> = emptyList(),
    val categories: List<LocalizedDto> = emptyList(),
    /** Keyed by the category's Arabic name. */
    val typesByCategory: Map<String, List<LocalizedDto>> = emptyMap(),
    val deliveryStatuses: List<LocalizedDto> = emptyList(),
    val finishings: List<LocalizedDto> = emptyList(),
    val frequencies: List<String> = emptyList(),
    val developers: List<String> = emptyList(),
    val subAreas: List<String> = emptyList()
)

@Serializable
data class LocalizedDto(val ar: String = "", val en: String = "")

/** Regions, sub-areas and districts: `{id, ar, en}`, sub-areas also carry `districtsCount`. */
@Serializable
data class LocationDto(
    val id: Int,
    val ar: String = "",
    val en: String = "",
    val districtsCount: Int = 0
)

@Serializable
data class DeveloperDto(
    val id: Int,
    val ar: String? = null,
    val en: String? = null,
    val compoundsCount: Int = 0,
    val matches: List<String>? = null
)

@Serializable
data class CompoundDto(
    val id: Int,
    val ar: String? = null,
    val en: String? = null,
    val name: String? = null,
    val regionId: Int? = null,
    val subAreaId: Int? = null
)
