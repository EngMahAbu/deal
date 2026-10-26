package com.korashigroup.deal.feature.lookups.data

import com.korashigroup.deal.core.model.LocalizedText
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.core.network.di.dealJson
import com.korashigroup.deal.feature.lookups.domain.Lookups
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class LookupsRepositoryImplTest {
    private val server = MockWebServer()
    private lateinit var repository: LookupsRepositoryImpl

    @Before
    fun setUp() {
        server.start()
        val api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient())
            .addConverterFactory(dealJson.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(LookupsApi::class.java)
        repository = LookupsRepositoryImpl(api, dealJson)
    }

    @After
    fun tearDown() {
        server.close()
    }

    private fun fixture(name: String) =
        requireNotNull(javaClass.classLoader?.getResource("fixtures/lookups/$name")).readText()

    private fun enqueueFixture(name: String) {
        server.enqueue(MockResponse.Builder().body(fixture(name)).build())
    }

    private fun <T> ApiResult<T>.data(): T = (this as ApiResult.Success).data

    @Test
    fun `parses the live lookups response`() = runTest {
        enqueueFixture("lookups.json")

        val lookups: Lookups = repository.getLookups().data()

        assertEquals("/api/lookups", server.takeRequest().target)
        assertEquals(10, lookups.regions.size)
        assertEquals(LocalizedText("قاهرة", "Cairo"), lookups.regions.first().name)
        assertEquals(6, lookups.categories.size)
        val residential = lookups.categories.first()
        assertEquals(LocalizedText("سكني", "Residential"), residential.name)
        assertEquals(9, residential.types.size)
        assertTrue(lookups.categories.all { it.types.isNotEmpty() })
        assertEquals(5, lookups.deliveryStatuses.size)
        assertEquals(listOf("شهري", "ربع سنوي", "نصف سنوي", "سنوي"), lookups.frequencies)
        assertEquals(8, lookups.developers.size)
        assertEquals(5, lookups.subAreaNames.size)
    }

    @Test
    fun `lookups are cached for the session`() = runTest {
        enqueueFixture("lookups.json")

        val first = repository.getLookups().data()
        val second = repository.getLookups().data()

        assertEquals(first, second)
        assertEquals(1, server.requestCount)
    }

    @Test
    fun `force refresh fetches again`() = runTest {
        enqueueFixture("lookups.json")
        enqueueFixture("lookups.json")

        repository.getLookups()
        repository.getLookups(forceRefresh = true)

        assertEquals(2, server.requestCount)
    }

    @Test
    fun `a failure is not cached`() = runTest {
        server.enqueue(MockResponse.Builder().code(500).build())
        enqueueFixture("lookups.json")

        assertEquals(ApiResult.Failure(DataError.Server(500)), repository.getLookups())
        assertEquals(10, repository.getLookups().data().regions.size)
    }

    @Test
    fun `parses regions, sub-areas and districts and caches each`() = runTest {
        enqueueFixture("regions.json")
        enqueueFixture("region_1_sub_areas.json")
        enqueueFixture("sub_area_1_districts.json")

        val regions = repository.getRegions().data()
        val subAreas = repository.getSubAreas(1).data()
        val districts = repository.getDistricts(1).data()
        repository.getRegions()
        repository.getSubAreas(1)
        repository.getDistricts(1)

        assertEquals("/api/locations/regions", server.takeRequest().target)
        assertEquals("/api/locations/regions/1/sub-areas", server.takeRequest().target)
        assertEquals("/api/locations/sub-areas/1/districts", server.takeRequest().target)
        assertEquals(3, server.requestCount)
        assertEquals(10, regions.size)
        assertEquals(27, subAreas.size)
        assertEquals(LocalizedText("القاهرة الجديدة", "New Cairo"), subAreas.first().name)
        assertEquals(34, subAreas.first().districtsCount)
        assertEquals(LocalizedText("التجمع الأول", "The 1st Settlement"), districts.first().name)
    }
}
