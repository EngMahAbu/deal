package com.korashigroup.deal.core.util

import java.util.Locale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

class NumberFormattingTest {
    private val originalLocale = Locale.getDefault()

    @After
    fun restoreLocale() {
        Locale.setDefault(originalLocale)
    }

    @Test
    fun `groups thousands with commas`() {
        assertEquals("1,200,000", formatNumber(1_200_000L))
        assertEquals("34", formatNumber(34))
        assertEquals("0", formatNumber(0))
    }

    @Test
    fun `uses Latin digits even when the app runs in Arabic`() {
        Locale.setDefault(Locale.forLanguageTag("ar-EG"))

        assertEquals("15,000", formatNumber(15_000))
    }
}
