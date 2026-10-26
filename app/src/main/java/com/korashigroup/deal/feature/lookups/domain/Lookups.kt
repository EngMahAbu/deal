package com.korashigroup.deal.feature.lookups.domain

import com.korashigroup.deal.core.model.LocalizedText

/** Reference data for filters and forms, from `GET /api/lookups`. */
data class Lookups(
    val regions: List<Region>,
    val categories: List<Category>,
    val deliveryStatuses: List<LocalizedText>,
    val finishings: List<LocalizedText>,
    /** Installment frequencies; the backend sends these in Arabic only. */
    val frequencies: List<String>,
    /** Developer names as the backend writes them (Arabic with the English name in brackets). */
    val developers: List<String>,
    /** Sub-area names used by the search filter; Arabic only. */
    val subAreaNames: List<String>
)

data class Region(val id: Int, val name: LocalizedText)

/**
 * A unit category with its types. The backend identifies categories and types by their Arabic name (there is no id),
 * so [LocalizedText.ar] is the value to send back in filters.
 */
data class Category(val name: LocalizedText, val types: List<LocalizedText>)

data class SubArea(val id: Int, val name: LocalizedText, val districtsCount: Int)

data class District(val id: Int, val name: LocalizedText)
