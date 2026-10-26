package com.korashigroup.deal.feature.lookups.data

import com.korashigroup.deal.core.model.LocalizedText
import org.junit.Assert.assertEquals
import org.junit.Test

class LookupsMappersTest {
    @Test
    fun `categories pick their types by Arabic name and tolerate missing ones`() {
        val dto = LookupsDto(
            categories = listOf(
                LocalizedDto("سكني", "Residential"),
                LocalizedDto("طبي", "Medical")
            ),
            typesByCategory = mapOf("سكني" to listOf(LocalizedDto("شقة", "Apartment")))
        )

        val categories = dto.toDomain().categories

        assertEquals(listOf(LocalizedText("شقة", "Apartment")), categories[0].types)
        assertEquals(emptyList<LocalizedText>(), categories[1].types)
    }

    @Test
    fun `sub-area keeps its districts count`() {
        val subArea = LocationDto(
            id = 3,
            ar = "الشروق",
            en = "El Shorouk",
            districtsCount = 27
        ).toSubArea()

        assertEquals(27, subArea.districtsCount)
        assertEquals(LocalizedText("الشروق", "El Shorouk"), subArea.name)
    }
}
