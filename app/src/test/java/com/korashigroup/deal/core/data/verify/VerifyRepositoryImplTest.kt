package com.korashigroup.deal.core.data.verify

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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class VerifyRepositoryImplTest {
    private val server = MockWebServer()
    private lateinit var repository: VerifyRepositoryImpl

    @Before
    fun setUp() {
        server.start()
        val api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient())
            .addConverterFactory(dealJson.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(VerifyApi::class.java)
        repository = VerifyRepositoryImpl(api, dealJson)
    }

    @After
    fun tearDown() {
        server.close()
    }

    private fun fixture(name: String) =
        requireNotNull(javaClass.classLoader?.getResource("fixtures/verify/$name")).readText()

    private fun enqueueFixture(name: String, code: Int = 200) {
        server.enqueue(MockResponse.Builder().code(code).body(fixture(name)).build())
    }

    private fun takeTarget(): String = URLDecoder.decode(server.takeRequest().target, "UTF-8")

    private fun <T> ApiResult<T>.data(): T = (this as ApiResult.Success).data

    @Test
    fun `verifyUnit for existing verified unit returns Success with details and checks`() =
        runTest {
            enqueueFixture("verify_found.json")

            val result = repository.verifyUnit("WHD-PH-8821").data()

            assertEquals("/api/verify/WHD-PH-8821", takeTarget())
            assertTrue(result.found)
            assertTrue(result.verified)
            assertEquals("WHD-PH-8821", result.code)
            assertNotNull(result.unit)
            assertEquals("WHD-10001", result.unit?.publicCode)
            assertEquals(3, result.checks.size)
            assertTrue(result.checks.all { it.ok })
            assertEquals("contract", result.checks[0].key)
            assertEquals("العقد أصلي ومراجَع", result.checks[0].defaultLabel.ar)
        }

    @Test
    fun `verifyUnit for unknown code returns Success with found false and null unit`() = runTest {
        enqueueFixture("verify_not_found.json")

        val result = repository.verifyUnit("WHD-PH-0000").data()

        assertEquals("/api/verify/WHD-PH-0000", takeTarget())
        assertFalse(result.found)
        assertFalse(result.verified)
        assertEquals("WHD-PH-0000", result.code)
        assertNull(result.unit)
        assertTrue(result.checks.isEmpty())
    }

    @Test
    fun `server error maps to DataError Server`() = runTest {
        server.enqueue(MockResponse.Builder().code(500).body("Internal server error").build())

        val result = repository.verifyUnit("WHD-PH-8821")

        assertTrue(result is ApiResult.Failure)
        val failure = result as ApiResult.Failure
        assertTrue(failure.error is DataError.Server)
    }
}
