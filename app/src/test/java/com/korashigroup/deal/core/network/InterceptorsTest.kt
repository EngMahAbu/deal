package com.korashigroup.deal.core.network

import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class InterceptorsTest {
    private val server = MockWebServer()
    private val tokenStore = InMemoryTokenStore()

    @Before
    fun setUp() {
        server.start()
    }

    @After
    fun tearDown() {
        server.close()
    }

    private fun send(language: String = "ar", request: Request.Builder = Request.Builder()) =
        OkHttpClient.Builder()
            .addInterceptor(AcceptLanguageInterceptor { language })
            .addInterceptor(AuthInterceptor(tokenStore))
            .build()
            .newCall(request.url(server.url("/x")).build())
            .execute()
            .use { server.takeRequest() }

    @Test
    fun `adds bearer token when one is stored`() {
        server.enqueue(MockResponse())
        tokenStore.token = "abc"

        assertEquals("Bearer abc", send().headers["Authorization"])
    }

    @Test
    fun `sends no Authorization header without a token`() {
        server.enqueue(MockResponse())

        assertNull(send().headers["Authorization"])
    }

    @Test
    fun `keeps an Authorization header the request already set`() {
        server.enqueue(MockResponse())
        tokenStore.token = "abc"

        val recorded = send(request = Request.Builder().header("Authorization", "Bearer other"))

        assertEquals("Bearer other", recorded.headers["Authorization"])
    }

    @Test
    fun `sends Accept-Language from the provider`() {
        server.enqueue(MockResponse())

        assertEquals("en", send(language = "en").headers["Accept-Language"])
    }
}
