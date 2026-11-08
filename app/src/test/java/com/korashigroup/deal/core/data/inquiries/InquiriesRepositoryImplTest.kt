package com.korashigroup.deal.core.data.inquiries

import com.korashigroup.deal.core.model.ContactInquiry
import com.korashigroup.deal.core.model.ContactTopic
import com.korashigroup.deal.core.model.InquiryStatus
import com.korashigroup.deal.core.model.InquiryType
import com.korashigroup.deal.core.model.SearchAlertInquiry
import com.korashigroup.deal.core.model.StatementAttachment
import com.korashigroup.deal.core.model.StatementInquiry
import com.korashigroup.deal.core.model.ViewingInquiry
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class InquiriesRepositoryImplTest {
    private val server = MockWebServer()
    private lateinit var repository: InquiriesRepositoryImpl

    @Before
    fun setUp() {
        server.start()
        val api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient())
            .addConverterFactory(dealJson.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(InquiriesApi::class.java)
        repository = InquiriesRepositoryImpl(api, dealJson)
    }

    @After
    fun tearDown() {
        server.close()
    }

    private fun fixture(name: String) =
        requireNotNull(javaClass.classLoader?.getResource("fixtures/inquiries/$name")).readText()

    private fun enqueueFixture(name: String, code: Int = 200) {
        server.enqueue(MockResponse.Builder().code(code).body(fixture(name)).build())
    }

    private fun takeTarget(): String = URLDecoder.decode(server.takeRequest().target, "UTF-8")

    private fun <T> ApiResult<T>.data(): T = (this as ApiResult.Success).data

    @Test
    fun `submitViewingInquiry posts to api inquiries and returns Success with id`() = runTest {
        enqueueFixture("inquiry_created.json")

        val result = repository.submitViewingInquiry(
            ViewingInquiry(
                unitId = "1",
                name = "أحمد",
                phone = "01012345678",
                message = "معاينة يوم السبت",
                preferredDate = "2026-11-20"
            )
        ).data()

        val recorded = server.takeRequest()
        assertEquals("/api/inquiries", recorded.target)
        val body = recorded.body?.utf8().orEmpty()
        assertTrue(body.contains("\"contactName\":\"أحمد\""))
        assertTrue(body.contains("\"contactPhone\":\"01012345678\""))
        assertTrue(body.contains("\"inquiryType\":9"))
        assertTrue(body.contains("\"unitId\":1"))
        assertTrue(body.contains("\"preferredDate\":\"2026-11-20\""))
        assertEquals(101, result.id)
    }

    @Test
    fun `submitContactInquiry posts to api inquiries contact and returns Success`() = runTest {
        enqueueFixture("inquiry_created.json")

        val result = repository.submitContactInquiry(
            ContactInquiry(
                name = "محمود",
                phone = "01123456789",
                topic = ContactTopic.SELL,
                message = "عايز أبيع وحدتي بالتجمع"
            )
        ).data()

        val recorded = server.takeRequest()
        assertEquals("/api/inquiries/contact", recorded.target)
        val body = recorded.body?.utf8().orEmpty()
        assertTrue(body.contains("\"topic\":\"sell\""))
        assertTrue(body.contains("\"name\":\"محمود\""))
        assertTrue(body.contains("\"phone\":\"01123456789\""))
        assertTrue(body.contains("\"message\":\"عايز أبيع وحدتي بالتجمع\""))
        assertEquals(101, result.id)
    }

    @Test
    fun `submitSearchAlert posts to api inquiries alert with filters`() = runTest {
        enqueueFixture("inquiry_created.json")

        val result = repository.submitSearchAlert(
            SearchAlertInquiry(
                phone = "01234567890",
                name = "سارة",
                summary = "شقة 3 غرف في التجمع",
                filtersJson = """{"category":"سكني","bedrooms":3}"""
            )
        ).data()

        val recorded = server.takeRequest()
        assertEquals("/api/inquiries/alert", recorded.target)
        val body = recorded.body?.utf8().orEmpty()
        assertTrue(body.contains("\"phone\":\"01234567890\""))
        assertTrue(body.contains("\"name\":\"سارة\""))
        assertTrue(body.contains("\"summary\":\"شقة 3 غرف في التجمع\""))
        assertTrue(body.contains("\"category\":\"سكني\""))
        assertEquals(101, result.id)
    }

    @Test
    fun `submitStatementInquiry sends multipart form data with file`() = runTest {
        enqueueFixture("inquiry_created.json")

        val attachment = StatementAttachment(
            fileName = "statement.pdf",
            mimeType = "application/pdf",
            bytes = "test-pdf-bytes".toByteArray()
        )
        val result = repository.submitStatementInquiry(
            StatementInquiry(
                name = "طارق",
                phone = "01512345678",
                developer = "بالم هيلز",
                compound = "بادية",
                contractPrice = 5_000_000.0,
                paidAmount = 2_000_000.0,
                hasLatePenalties = true,
                latePenaltiesAmount = 50_000.0,
                attachment = attachment
            )
        ).data()

        val recorded = server.takeRequest()
        assertEquals("/api/inquiries/statement", recorded.target)
        val contentType = recorded.headers["Content-Type"].orEmpty()
        assertTrue(contentType.startsWith("multipart/form-data"))
        val body = recorded.body?.utf8().orEmpty()
        assertTrue(body.contains("name=\"Name\""))
        assertTrue(body.contains("طارق"))
        assertTrue(body.contains("name=\"Phone\""))
        assertTrue(body.contains("01512345678"))
        assertTrue(body.contains("name=\"Developer\""))
        assertTrue(body.contains("بالم هيلز"))
        assertTrue(body.contains("name=\"Compound\""))
        assertTrue(body.contains("بادية"))
        assertTrue(body.contains("name=\"ContractPrice\""))
        assertTrue(body.contains("5000000"))
        assertTrue(body.contains("name=\"PaidAmount\""))
        assertTrue(body.contains("2000000"))
        assertTrue(body.contains("name=\"HasLatePenalties\""))
        assertTrue(body.contains("true"))
        assertTrue(body.contains("name=\"LatePenaltiesAmount\""))
        assertTrue(body.contains("50000"))
        assertTrue(body.contains("filename=\"statement.pdf\""))
        assertEquals(101, result.id)
    }

    @Test
    fun `getMyInquiries fetches user past inquiries`() = runTest {
        enqueueFixture("my_inquiries.json")

        val list = repository.getMyInquiries().data()

        assertEquals("/api/me/inquiries", takeTarget())
        assertEquals(2, list.size)

        val first = list[0]
        assertEquals(101, first.id)
        assertEquals("1", first.unitId)
        assertEquals("شقة فاخرة بالتجمع", first.unitTitle)
        assertEquals(InquiryType.BOOKING, first.type)
        assertEquals(InquiryStatus.IN_REVIEW, first.status)

        val second = list[1]
        assertEquals(102, second.id)
        assertEquals(InquiryType.CONTACT, second.type)
        assertEquals(InquiryStatus.PENDING, second.status)
    }

    @Test
    fun `validation error response maps to DataError Validation`() = runTest {
        val errorBody = """{"message":"بيانات غير صحيحة","errors":["Phone: invalid"]}"""
        server.enqueue(MockResponse.Builder().code(400).body(errorBody).build())

        val result = repository.submitContactInquiry(
            ContactInquiry("محمود", "123", ContactTopic.OTHER, "مرحبا")
        )

        assertTrue(result is ApiResult.Failure)
        val failure = result as ApiResult.Failure
        assertTrue(failure.error is DataError.Validation)
        assertNotNull((failure.error as DataError.Validation).fieldErrors)
    }
}
