package com.korashigroup.deal.core.model

import kotlin.math.abs

/**
 * The website's similar-units pick (its JS `D0`): other units in the same district first, then the same sub-area,
 * then the same region, then the closest cash now. Used by the unit page and the viewing confirmation.
 */
fun UnitListing.similarUnits(allUnits: List<UnitListing>, count: Int = 3): List<UnitListing> =
    allUnits
        .filter { it.id != id }
        .sortedWith(
            compareByDescending<UnitListing> { other ->
                place.districtId != null && other.place.districtId == place.districtId
            }.thenByDescending { other ->
                place.subAreaId != null && other.place.subAreaId == place.subAreaId
            }.thenByDescending { other ->
                other.place.region.ar.equals(place.region.ar, ignoreCase = true) ||
                    other.place.region.en.equals(place.region.en, ignoreCase = true)
            }.thenBy { other ->
                abs(other.cashRequired - cashRequired)
            }
        )
        .take(count)
