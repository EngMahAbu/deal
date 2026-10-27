package com.korashigroup.deal.core.data.units

import com.korashigroup.deal.core.model.LocalizedText
import com.korashigroup.deal.core.model.UnitStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UnitsMappersTest {
    @Test
    fun `missing optional fields map to empty values`() {
        val unit = UnitDto(id = "7").toDomain()

        assertEquals("7", unit.id)
        assertEquals("", unit.publicCode)
        assertEquals(LocalizedText("", ""), unit.title)
        assertTrue(unit.images.isEmpty())
        assertTrue(unit.features.isEmpty())
        assertNull(unit.publishedAt)
    }

    @Test
    fun `unknown and missing status codes map to UNKNOWN`() {
        assertEquals(UnitStatus.UNKNOWN, UnitDto(status = 99).toDomain().status)
        assertEquals(UnitStatus.UNKNOWN, UnitDto(status = null).toDomain().status)
        assertEquals(UnitStatus.LISTED, UnitDto(status = 4).toDomain().status)
    }

    @Test
    fun `features pair with English by position, missing English stays blank`() {
        val unit = UnitDto(
            features = listOf("حديقة", "جراج"),
            featuresEn = listOf("Garden")
        ).toDomain()

        assertEquals(
            listOf(LocalizedText("حديقة", "Garden"), LocalizedText("جراج", "")),
            unit.features
        )
    }

    @Test
    fun `prices round to whole pounds`() {
        val unit = UnitDto(
            paidCashAmount = 1_850_000.4,
            sellerWillingDiscountAmount = 149_999.6
        ).toDomain()

        assertEquals(1_850_000L, unit.price.paidCash)
        assertEquals(150_000L, unit.terms.discountAmount)
    }
}
