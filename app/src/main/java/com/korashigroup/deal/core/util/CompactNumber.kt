package com.korashigroup.deal.core.util

import java.math.BigDecimal
import java.math.RoundingMode

// The website's short amounts ("2.13M", "160K"; its JS helper `me`): at most two decimals, trailing zeros dropped,
// Latin digits. The words around the number ("M"/"مليون") come from string resources.

enum class CompactUnit { None, Thousand, Million }

data class CompactNumber(val number: String, val unit: CompactUnit)

private const val THOUSAND = 1_000L
private const val MILLION = 1_000_000L

fun compactNumber(value: Long): CompactNumber {
    val size = kotlin.math.abs(value)
    return when {
        size >= MILLION -> CompactNumber(twoDecimals(value, MILLION), CompactUnit.Million)
        size >= THOUSAND -> CompactNumber(twoDecimals(value, THOUSAND), CompactUnit.Thousand)
        else -> CompactNumber(value.toString(), CompactUnit.None)
    }
}

private fun twoDecimals(value: Long, divisor: Long): String = BigDecimal(value)
    .divide(BigDecimal(divisor))
    .setScale(2, RoundingMode.HALF_UP)
    .stripTrailingZeros()
    .toPlainString()
