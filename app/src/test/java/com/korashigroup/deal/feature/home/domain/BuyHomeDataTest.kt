package com.korashigroup.deal.feature.home.domain

import com.korashigroup.deal.core.data.lookups.LookupsDto
import com.korashigroup.deal.core.data.lookups.toDomain
import com.korashigroup.deal.core.data.units.UnitDto
import com.korashigroup.deal.core.data.units.toDomain
import com.korashigroup.deal.core.model.Budget
import com.korashigroup.deal.core.model.Lookups
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.model.fitsBudget
import com.korashigroup.deal.core.model.sellerDiscount
import com.korashigroup.deal.core.network.PagedDto
import com.korashigroup.deal.core.network.di.dealJson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BuyHomeDataTest {
    private fun fixture(path: String) =
        requireNotNull(javaClass.classLoader?.getResource(path)).readText()

    private val units: List<UnitListing> by lazy {
        dealJson.decodeFromString<PagedDto<UnitDto>>(
            fixture("fixtures/units/units_all.json")
        ).items.map {
            it.toDomain()
        }
    }
    private val lookups: Lookups by lazy {
        dealJson.decodeFromString<LookupsDto>(fixture("fixtures/lookups/lookups.json")).toDomain()
    }

    @Test
    fun `region deals match the iOS screenshots for Cairo and Giza`() {
        val deals = regionDeals(units, lookups.regions)

        assertEquals(lookups.regions.size, deals.size)
        val cairo = deals.first { it.region.id == 1 }
        assertEquals(35, cairo.count)
        assertEquals(200L, cairo.minCash)
        assertEquals(160_000L, cairo.maxDiscount)
        val giza = deals.first { it.region.id == 2 }
        assertEquals(13, giza.count)
        assertEquals(2_130_000L, giza.minCash)
    }

    @Test
    fun `default budget finds the 17 offers the iOS app shows`() {
        assertEquals(17, budgetMatches(units, Budget.Default).size)
        assertEquals(13, discountedUnits(units).size)
    }

    @Test
    fun `offers come from the budget, biggest discount first, at most six`() {
        val view =
            offersView(
                units,
                Budget.Default,
                OffersFilter(),
                lookups.regions,
                null,
                lookups.categories
            )

        assertEquals(17, view.regions.allCount)
        assertEquals(OFFERS_SHOWN, view.units.size)
        assertTrue(view.units.all { it.fitsBudget(Budget.Default) })
        assertEquals(view.units.sortedByDescending { it.sellerDiscount }, view.units)
        assertEquals(17, view.regions.options.sumOf { it.count })
    }

    @Test
    fun `dropdowns cascade and count what is left`() {
        val all =
            offersView(
                units,
                Budget.Default,
                OffersFilter(),
                lookups.regions,
                null,
                lookups.categories
            )
        val cairo = all.regions.options.first { it.label.en == "Cairo" }

        val view = offersView(
            units,
            Budget.Default,
            OffersFilter(region = cairo.key),
            lookups.regions,
            null,
            lookups.categories
        )

        assertEquals(cairo.count, view.subAreas.allCount)
        assertEquals(cairo.count, view.categories.allCount)
        assertTrue(view.units.all { it.place.region.ar == cairo.key })
        assertEquals(cairo.count, view.subAreas.options.sumOf { it.count })
    }

    @Test
    fun `an impossible budget falls back to all units`() {
        val view =
            offersView(
                units,
                Budget(cash = 0, monthly = 0),
                OffersFilter(),
                lookups.regions,
                null,
                lookups.categories
            )

        assertEquals(units.size, view.regions.allCount)
    }
}
