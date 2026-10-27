package com.korashigroup.deal.core.model

import com.korashigroup.deal.core.data.units.UnitDto
import com.korashigroup.deal.core.data.units.toDomain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UnitPricingTest {
    // Unit WHD-10001 as the API sends it; the website card shows "Deal · 8% off", EGP 1,700,000 and −49%.
    private val palmHills = UnitDto(
        originalContractPrice = 4_600_000.0,
        currentMarketPrice = 8_900_000.0,
        paidCashAmount = 1_850_000.0,
        sellerWillingDiscountAmount = 150_000.0,
        installmentValue = 137_500.0,
        installmentFrequency = "ربع سنوي"
    ).toDomain()

    @Test
    fun `matches the website card for a discounted unit`() {
        assertTrue(palmHills.hasSellerDiscount)
        assertEquals(1_700_000L, palmHills.cashRequired)
        assertEquals(8, palmHills.discountPercent)
        assertEquals(57_500L, palmHills.buyerFee)
        assertEquals(4_392_500L, palmHills.savings)
        assertEquals(49, palmHills.savingsPercent)
        assertEquals(45_833L, palmHills.monthlyInstallment)
    }

    @Test
    fun `no discount keeps the paid cash and shows no badge`() {
        val unit = UnitDto(paidCashAmount = 2_000_000.0).toDomain()

        assertFalse(unit.hasSellerDiscount)
        assertEquals(2_000_000L, unit.cashRequired)
        assertEquals(0, unit.discountPercent)
    }

    @Test
    fun `savings never go negative and need a market price for a percent`() {
        val overpriced = UnitDto(
            originalContractPrice = 5_000_000.0,
            currentMarketPrice = 4_000_000.0
        ).toDomain()
        val noMarket = UnitDto(originalContractPrice = 5_000_000.0).toDomain()

        assertEquals(0L, overpriced.savings)
        assertEquals(0, noMarket.savingsPercent)
    }

    @Test
    fun `monthly installment follows the frequency and assumes quarterly when unknown`() {
        fun monthly(frequency: String?) = UnitDto(
            installmentValue = 120_000.0,
            installmentFrequency = frequency
        ).toDomain().monthlyInstallment

        assertEquals(120_000L, monthly("شهري"))
        assertEquals(20_000L, monthly("نصف سنوي"))
        assertEquals(10_000L, monthly("سنوي"))
        assertEquals(40_000L, monthly(null))
    }

    @Test
    fun `ready now comes from the Arabic delivery status`() {
        assertTrue(UnitDto(deliveryStatus = "استلام فوري").toDomain().isReadyNow)
        assertFalse(UnitDto(deliveryStatus = "استلام 2027").toDomain().isReadyNow)
    }
}
