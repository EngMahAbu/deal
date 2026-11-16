package com.korashigroup.deal.feature.units.domain

import com.korashigroup.deal.core.model.Budget
import com.korashigroup.deal.core.model.LocalizedText
import com.korashigroup.deal.core.model.UnitFilters
import com.korashigroup.deal.core.testing.Fixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ActiveFiltersTest {
    private val lookups = Fixtures.lookups
    private val units = Fixtures.units

    @Test
    fun `no filters, no pills, and the deals flag makes a discounted pill`() {
        assertTrue(activeFilters(UnitFilters(), null, lookups, units).isEmpty())
        assertEquals(
            listOf(ActiveFilter.Discounted),
            activeFilters(UnitFilters(discounted = true), null, lookups, units)
        )
    }

    @Test
    fun `pills take their names from lookups and units`() {
        val filters = UnitFilters(
            regionIds = listOf(1),
            subAreaIds = listOf(1),
            categories = listOf("سكني"),
            bedrooms = 3,
            negotiable = true,
            maxMonthly = 50_000
        )

        val pills = activeFilters(filters, Budget.Default, lookups, units)

        assertEquals(
            listOf(
                ActiveFilter.InBudget(Budget.Default),
                ActiveFilter.Region(1, LocalizedText("قاهرة", "Cairo")),
                ActiveFilter.SubArea(1, LocalizedText("القاهرة الجديدة", "New Cairo")),
                ActiveFilter.Category("سكني", LocalizedText("سكني", "Residential")),
                ActiveFilter.Bedrooms(3),
                ActiveFilter.Negotiable,
                ActiveFilter.MaxMonthly(50_000)
            ),
            pills
        )
    }

    @Test
    fun `removing every pill clears every filter`() {
        val filters = UnitFilters(
            regionIds = listOf(1, 2),
            types = listOf("شقة"),
            areaMin = 100.0,
            priceMax = 5_000_000,
            delivery = listOf("استلام فوري"),
            swappable = true,
            noTransferFee = true,
            noPenalties = true
        )

        val cleared = activeFilters(filters, null, lookups, units).fold(filters) { acc, pill ->
            acc.without(pill)
        }

        assertEquals(UnitFilters(), cleared)
    }
}
