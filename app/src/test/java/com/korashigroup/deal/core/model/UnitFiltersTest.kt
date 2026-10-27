package com.korashigroup.deal.core.model

import com.korashigroup.deal.core.data.units.UnitDto
import com.korashigroup.deal.core.data.units.toDomain
import com.korashigroup.deal.core.network.PagedDto
import com.korashigroup.deal.core.network.di.dealJson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UnitFiltersTest {
    // All 55 live units (read-only GET, 2026-10-27). The expected counts are what the API's own filters returned
    // for the same filters that day, so the client rules agree with the server and the website.
    private val units: List<UnitListing> by lazy {
        val json = requireNotNull(
            javaClass.classLoader?.getResource("fixtures/units/units_all.json")
        ).readText()
        dealJson.decodeFromString<PagedDto<UnitDto>>(json).items.map { it.toDomain() }
    }

    private fun count(filters: UnitFilters) = units.count { it.matches(filters) }

    @Test
    fun `filter counts match the API for the same filters`() {
        assertEquals(55, units.size)
        assertEquals(55, count(UnitFilters()))
        assertEquals(35, count(UnitFilters(regionIds = listOf(1))))
        assertEquals(13, count(UnitFilters(regionIds = listOf(2))))
        assertEquals(13, count(UnitFilters(discounted = true)))
        assertEquals(18, count(UnitFilters(negotiable = true)))
        assertEquals(34, count(UnitFilters(swappable = true)))
        assertEquals(11, count(UnitFilters(bedrooms = 3)))
        assertEquals(38, count(UnitFilters(priceMin = 5_000_000)))
        assertEquals(7, count(UnitFilters(areaMin = 300.0)))
        assertEquals(41, count(UnitFilters(categories = listOf("سكني"))))
        assertEquals(14, count(UnitFilters(types = listOf("شقة"))))
        assertEquals(10, count(UnitFilters(delivery = listOf(DELIVERY_READY_NOW))))
        assertEquals(16, count(UnitFilters(noTransferFee = true)))
    }

    @Test
    fun `text search looks in compound, developer, places and verification code`() {
        val palm = units.filter { it.matches(UnitFilters(query = " PALM hills ")) }
        assertTrue(palm.isNotEmpty())
        assertTrue(
            palm.all {
                "palm hills" in (it.compound.en + " " + it.developer.en).lowercase()
            }
        )
        assertEquals(
            listOf("1"),
            units.filter {
                it.matches(UnitFilters(query = "WHD-PH-8821"))
            }.map { it.id }
        )
        assertEquals(0, count(UnitFilters(query = "zzzzqq")))
    }

    @Test
    fun `five bedrooms means five or more`() {
        val fivePlus = units.filter { it.matches(UnitFilters(bedrooms = 5)) }
        assertTrue(fivePlus.all { it.specs.bedrooms >= 5 })
        assertEquals(units.count { it.specs.bedrooms >= 5 }, fivePlus.size)
    }

    @Test
    fun `budget needs both the cash and the monthly to fit`() {
        val unit = units.first { it.id == "1" } // cash 1,700,000, monthly 45,833
        assertTrue(unit.fitsBudget(Budget(cash = 1_700_000, monthly = 45_833)))
        assertFalse(unit.fitsBudget(Budget(cash = 1_699_999, monthly = 150_000)))
        assertFalse(unit.fitsBudget(Budget(cash = 6_000_000, monthly = 45_832)))
    }

    @Test
    fun `sorts follow the website`() {
        assertEquals(units, units.sortedFor(UnitSort.NEWEST))
        assertSorted(units.sortedFor(UnitSort.CASH).map { it.cashRequired })
        assertSorted(units.sortedFor(UnitSort.MONTHLY).map { it.monthlyInstallment })
        assertSorted(units.sortedFor(UnitSort.DEALS).map { -it.sellerDiscount })
        assertSorted(units.sortedFor(UnitSort.SAVINGS).map { -it.savingsPercent.toLong() })
        assertSorted(units.sortedFor(UnitSort.POPULAR).map { -it.viewsCount.toLong() })
        assertSorted(units.sortedFor(UnitSort.AREA).map { -it.specs.areaM2 })
        val byDelivery = units.sortedFor(UnitSort.DELIVERY)
        assertTrue(byDelivery.first().delivery.status.ar == DELIVERY_READY_NOW)
    }

    @Test
    fun `filter and sort together`() {
        val result = units.filterAndSort(UnitFilters(discounted = true), UnitSort.DEALS)
        assertEquals(13, result.size)
        assertSorted(result.map { -it.sellerDiscount })
    }

    private fun <T : Comparable<T>> assertSorted(values: List<T>) {
        assertEquals(values.sorted(), values)
    }
}
