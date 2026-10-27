package com.korashigroup.deal.core.data.units

import com.korashigroup.deal.core.model.LocalizedText
import com.korashigroup.deal.core.model.UnitSort
import com.korashigroup.deal.core.model.UnitStatus
import com.korashigroup.deal.core.model.UnitsQuery
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.core.network.di.dealJson
import java.net.URLDecoder
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class UnitsRepositoryImplTest {
    private val server = MockWebServer()
    private lateinit var repository: UnitsRepositoryImpl

    @Before
    fun setUp() {
        server.start()
        val api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient())
            .addConverterFactory(dealJson.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(UnitsApi::class.java)
        repository = UnitsRepositoryImpl(api, dealJson)
    }

    @After
    fun tearDown() {
        server.close()
    }

    private fun fixture(name: String) =
        requireNotNull(javaClass.classLoader?.getResource("fixtures/units/$name")).readText()

    private fun enqueueFixture(name: String, code: Int = 200) {
        server.enqueue(MockResponse.Builder().code(code).body(fixture(name)).build())
    }

    private fun takeTarget(): String = URLDecoder.decode(server.takeRequest().target, "UTF-8")

    private fun <T> ApiResult<T>.data(): T = (this as ApiResult.Success).data

    @Test
    fun `parses a live page of units`() = runTest {
        enqueueFixture("units_page_1.json")

        val page = repository.getUnits(page = 1, pageSize = 2).data()

        assertEquals("/api/units?Sort=newest&Page=1&PageSize=2", takeTarget())
        assertEquals(2, page.items.size)
        assertEquals(55, page.totalCount)
        assertEquals(28, page.totalPages)
        assertTrue(page.hasNext)
        assertEquals(listOf("1", "2"), page.items.map { it.id })
    }

    @Test
    fun `sends only the filters that are set, lists as repeated keys`() = runTest {
        enqueueFixture("units_page_1.json")

        repository.getUnits(
            UnitsQuery(
                regionIds = listOf(1, 2),
                categories = listOf("سكني"),
                bedrooms = 3,
                priceMax = 5_000_000,
                discounted = true,
                negotiable = false,
                sort = UnitSort.CASH
            ),
            page = 2,
            pageSize = 12
        )

        assertEquals(
            "/api/units?RegionIds=1&RegionIds=2&Categories=سكني&Bedrooms=3&PriceMax=5000000" +
                "&Discounted=true&Sort=cash&Page=2&PageSize=12",
            takeTarget()
        )
    }

    @Test
    fun `page size is capped at the API maximum`() = runTest {
        enqueueFixture("units_page_1.json")

        repository.getUnits(pageSize = 500)

        assertTrue(takeTarget().endsWith("PageSize=100"))
    }

    @Test
    fun `all units walks every page and is cached`() = runTest {
        enqueueFixture("units_page_1.json")
        enqueueFixture("units_page_28.json")

        val units = repository.getAllUnits().data()
        repository.getAllUnits()

        assertEquals("/api/units?Sort=newest&Page=1&PageSize=100", takeTarget())
        assertEquals("/api/units?Sort=newest&Page=2&PageSize=100", takeTarget())
        assertEquals(2, server.requestCount)
        assertEquals(listOf("1", "2", "55"), units.map { it.id })
    }

    @Test
    fun `a failed page fails all units and is not cached`() = runTest {
        enqueueFixture("units_page_1.json")
        server.enqueue(MockResponse.Builder().code(500).build())
        enqueueFixture("units_page_28.json")

        assertEquals(ApiResult.Failure(DataError.Server(500)), repository.getAllUnits())
        assertEquals(1, repository.getAllUnits().data().size)
    }

    @Test
    fun `parses a unit fetched by public code`() = runTest {
        enqueueFixture("unit_whd_10001.json")

        val unit = repository.getUnit("WHD-10001").data()

        assertEquals("/api/units/WHD-10001", takeTarget())
        assertEquals("1", unit.id)
        assertEquals("WHD-10001", unit.publicCode)
        assertEquals(UnitStatus.LISTED, unit.status)
        assertEquals("Palm Hills New Cairo", unit.compound.en)
        assertEquals(LocalizedText("قاهرة", "Cairo"), unit.place.region)
        assertEquals(1, unit.place.subAreaId)
        assertNull(unit.place.districtId)
        assertEquals("", unit.place.district.ar)
        assertEquals("سكني", unit.category)
        assertEquals(LocalizedText("شقة", "Apartment"), unit.type)
        assertEquals(4_600_000L, unit.price.originalContract)
        assertEquals(8_900_000L, unit.price.currentMarket)
        assertEquals(1_850_000L, unit.price.paidCash)
        assertEquals(2_750_000L, unit.price.remaining)
        assertEquals(137_500L, unit.installments.value)
        assertEquals("ربع سنوي", unit.installments.frequency)
        assertEquals("2026-11-15", unit.installments.nextDate)
        assertEquals(LocalizedText("استلام 2027", "Delivery 2027"), unit.delivery.status)
        assertEquals(82, unit.delivery.constructionProgress)
        assertEquals(175.0, unit.specs.areaM2, 0.0)
        assertEquals(3, unit.specs.bedrooms)
        assertEquals(150_000L, unit.terms.discountAmount)
        assertFalse(unit.terms.negotiable)
        assertTrue(unit.terms.eligibleForSwap)
        assertTrue(unit.verification.verifiedContract)
        assertEquals("WHD-PH-8821", unit.verification.code)
        assertTrue(unit.highlights.isHotDeal)
        assertTrue(unit.highlights.isFeatured)
        assertEquals("Fire Sale: 150K EGP Discount", unit.highlights.urgencyBadge.en)
        assertEquals(3, unit.images.size)
        assertEquals(
            LocalizedText("إطلالة مباشرة على بحيرة", "Direct Lake View"),
            unit.features.first()
        )
    }

    @Test
    fun `a unit that does not exist maps to NotFound`() = runTest {
        enqueueFixture("unit_not_found.json", code = 404)

        val result = repository.getUnit("999999")

        assertTrue((result as ApiResult.Failure).error is DataError.NotFound)
    }

    @Test
    fun `parses similar units`() = runTest {
        enqueueFixture("units_1_similar.json")

        val similar = repository.getSimilarUnits("1", take = 2).data()

        assertEquals("/api/units/1/similar?take=2", takeTarget())
        assertEquals(2, similar.size)
        assertTrue(similar.none { it.id == "1" })
    }
}
