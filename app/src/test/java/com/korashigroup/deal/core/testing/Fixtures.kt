package com.korashigroup.deal.core.testing

import com.korashigroup.deal.core.data.lookups.LookupsDto
import com.korashigroup.deal.core.data.lookups.toDomain
import com.korashigroup.deal.core.data.units.UnitDto
import com.korashigroup.deal.core.data.units.toDomain
import com.korashigroup.deal.core.model.Lookups
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.network.PagedDto
import com.korashigroup.deal.core.network.di.dealJson

/** Live read-only responses captured into `src/test/resources/fixtures` (demo listings, no personal data). */
object Fixtures {
    private fun read(path: String) =
        requireNotNull(Fixtures::class.java.classLoader?.getResource("fixtures/$path")).readText()

    /** All 55 published units, newest first (2026-10-27). */
    val units: List<UnitListing> by lazy {
        dealJson.decodeFromString<PagedDto<UnitDto>>(read("units/units_all.json")).items.map {
            it.toDomain()
        }
    }

    val lookups: Lookups by lazy {
        dealJson.decodeFromString<LookupsDto>(read("lookups/lookups.json")).toDomain()
    }
}
