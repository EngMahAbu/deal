package com.korashigroup.deal.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class LocalizedTextTest {
    private val cairo = LocalizedText(ar = "قاهرة", en = "Cairo")

    @Test
    fun `picks the app language`() {
        assertEquals("قاهرة", cairo.get("ar"))
        assertEquals("Cairo", cairo.get("en"))
    }

    @Test
    fun `falls back to Arabic when English is blank or the language is unknown`() {
        assertEquals("قاهرة", cairo.copy(en = "").get("en"))
        assertEquals("قاهرة", cairo.get("fr"))
    }
}
