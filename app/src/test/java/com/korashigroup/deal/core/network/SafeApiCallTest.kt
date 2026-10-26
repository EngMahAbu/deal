package com.korashigroup.deal.core.network

import com.korashigroup.deal.core.network.di.dealJson
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET

class SafeApiCallTest {
    @Serializable
    data class ThingDto(val id: Int, val name: String)

    interface TestApi {
        @GET("thing")
        suspend fun thing(): ThingDto
    }

    private val server = MockWebServer()
    private lateinit var api: TestApi

    @Before
    fun setUp() {
        server.start()
        api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient())
            .addConverterFactory(dealJson.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(TestApi::class.java)
    }

    @After
    fun tearDown() {
        server.close()
    }

    private fun enqueue(code: Int, body: String = "") {
        server.enqueue(MockResponse.Builder().code(code).body(body).build())
    }

    private suspend fun call() = safeApiCall(dealJson) { api.thing() }

    @Test
    fun `200 returns parsed data and ignores unknown fields`() = runTest {
        enqueue(200, """{"id":7,"name":"x","extra":true}""")

        assertEquals(ApiResult.Success(ThingDto(7, "x")), call())
    }

    @Test
    fun `400 with live error body maps field errors`() = runTest {
        enqueue(
            400,
            """{"message":"في بيانات ناقصة أو غلط.",""" +
                """"errors":["Page: The value 'abc' is not valid for Page.",""" +
                """"PageSize: bad","Something general"]}"""
        )

        val expected = DataError.Validation(
            fieldErrors = mapOf(
                "Page" to listOf("The value 'abc' is not valid for Page."),
                "PageSize" to listOf("bad"),
                "" to listOf("Something general")
            ),
            message = "في بيانات ناقصة أو غلط."
        )
        assertEquals(ApiResult.Failure(expected), call())
    }

    @Test
    fun `400 with ProblemDetails body maps field errors`() = runTest {
        enqueue(
            400,
            """{"title":"One or more validation errors occurred.","errors":{"Phone":["Required"]}}"""
        )

        val expected = DataError.Validation(
            fieldErrors = mapOf("Phone" to listOf("Required")),
            message = "One or more validation errors occurred."
        )
        assertEquals(ApiResult.Failure(expected), call())
    }

    @Test
    fun `401 with empty body maps to Unauthorized`() = runTest {
        enqueue(401)

        assertEquals(ApiResult.Failure(DataError.Unauthorized), call())
    }

    @Test
    fun `404 keeps the server message`() = runTest {
        enqueue(404, """{"message":"الوحدة دي مش موجودة أو اتشالت.","errors":[]}""")

        assertEquals(
            ApiResult.Failure(DataError.NotFound("الوحدة دي مش موجودة أو اتشالت.")),
            call()
        )
    }

    @Test
    fun `500 with non-JSON body maps to Server`() = runTest {
        enqueue(500, "<html>oops</html>")

        assertEquals(ApiResult.Failure(DataError.Server(500)), call())
    }

    @Test
    fun `connection failure maps to Network`() = runTest {
        server.close()

        assertEquals(ApiResult.Failure(DataError.Network), call())
    }

    @Test
    fun `malformed success body maps to Unknown`() = runTest {
        enqueue(200, """{"id":"not a number"}""")

        assertEquals(ApiResult.Failure(DataError.Unknown), call())
    }
}
