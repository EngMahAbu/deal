package com.korashigroup.deal.core.network

import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RedactingLoggerTest {
    // Made-up values that only have to be recognisable in the log output.
    private val phone = "01012345678"
    private val password = "S3cret-pass"
    private val accessToken = "eyJhbGciOiJIUzI1NiJ9.access"
    private val refreshToken = "refresh-123"
    private val otp = "482913"

    private val server = MockWebServer()
    private val lines = mutableListOf<String>()

    @Before
    fun setUp() {
        server.start()
    }

    @After
    fun tearDown() {
        server.close()
    }

    private fun client(debug: Boolean) = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(InMemoryTokenStore().apply { token = accessToken }))
        .addInterceptor(dealLoggingInterceptor(debug = debug) { lines += it })
        .build()

    private fun login(debug: Boolean) {
        server.enqueue(
            MockResponse.Builder()
                .body(
                    """{"accessToken":"$accessToken","refreshToken":"$refreshToken",""" +
                        """"user":{"fullName":"Test","phone":"+2$phone","sellerPhone":"$phone"}}"""
                )
                .build()
        )
        val body = """{"phone":"$phone","password":"$password","code":$otp}"""
        client(debug).newCall(
            Request.Builder()
                .url(server.url("/api/auth/login?phone=$phone"))
                .post(body.toRequestBody("application/json".toMediaType()))
                .build()
        ).execute().use { it.body.string() }
    }

    @Test
    fun `debug body logging never shows tokens, passwords, OTPs or phone numbers`() {
        login(debug = true)

        val log = lines.joinToString("\n")
        assertTrue("body logging should be on in debug", log.contains("fullName"))
        listOf(phone, password, accessToken, refreshToken, otp).forEach { secret ->
            assertFalse("log leaked $secret:\n$log", log.contains(secret))
        }
    }

    @Test
    fun `release builds log nothing`() {
        login(debug = false)

        assertEquals(emptyList<String>(), lines)
    }

    @Test
    fun `redact keeps harmless fields`() {
        val redacted = RedactingLogger.redact("""{"id":5,"phone":"$phone","name":"شقة"}""")

        assertEquals("""{"id":5,"phone":"██","name":"شقة"}""", redacted)
    }
}
