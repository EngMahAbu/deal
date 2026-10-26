package com.korashigroup.deal.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class IntEnumTest {
    private enum class Sample(override val code: Int) : IntEnum {
        FIRST(1),
        SECOND(2),
        UNKNOWN(-1)
    }

    @Test
    fun `known code maps to its entry`() {
        assertEquals(Sample.SECOND, intEnumOf(2, Sample.UNKNOWN))
    }

    @Test
    fun `unknown or missing code maps to UNKNOWN`() {
        assertEquals(Sample.UNKNOWN, intEnumOf(99, Sample.UNKNOWN))
        assertEquals(Sample.UNKNOWN, intEnumOf<Sample>(null, Sample.UNKNOWN))
    }
}
