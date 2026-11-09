package com.korashigroup.deal.core.util

import com.korashigroup.deal.core.model.PhoneCountry

/**
 * Mobile numbers as the backend expects them, following the website: Egyptian numbers as 11 digits (`01` then 0, 1,
 * 2 or 5), any other country as `+<code><number>`.
 */
object MobileNumber {
    private const val LENGTH = 11

    /** The longest number the website accepts after the `+` (E.164 allows 15 with the code). */
    private const val INTERNATIONAL_MAX = 14
    private val VALID = Regex("01[0125]\\d{8}")
    private val VALID_INTERNATIONAL = Regex("\\+[1-9]\\d{7,13}")

    /**
     * Keeps only digits, turning Arabic-Indic and Persian digits (typed from an Arabic keyboard) into Latin ones, and
     * caps the length so the field cannot grow past a full number.
     */
    fun normalize(input: String): String = digits(input).take(LENGTH)

    /** [normalize] for the number typed after a country code; non-Egyptian numbers may be longer. */
    fun normalize(input: String, country: PhoneCountry): String =
        if (country == PhoneCountry.EG) normalize(input) else digits(input).take(INTERNATIONAL_MAX)

    fun isValid(number: String): Boolean =
        VALID.matches(number) || VALID_INTERNATIONAL.matches(number)

    /**
     * The number to send for [local] typed after [country]'s code, built like the website does: Egypt gets its
     * leading 0 back (`1012345678` → `01012345678`), other countries drop it (`0501234567` → `+966501234567`).
     */
    fun compose(country: PhoneCountry, local: String): String = when {
        local.isEmpty() -> ""
        country == PhoneCountry.EG -> if (local.startsWith('0')) local else "0$local"
        else -> "+${country.dial}${local.trimStart('0')}"
    }

    /**
     * The country and local part of a full number, such as a pasted `+966501234567` or a saved phone. A number without
     * a `+` (or `00`) is Egyptian; an unknown code also falls back to Egypt, as on the website.
     */
    fun split(number: String): Pair<PhoneCountry, String> {
        val trimmed = number.trim()
        val international = when {
            trimmed.startsWith('+') -> digits(trimmed)
            trimmed.startsWith("00") -> digits(trimmed).drop(2)
            else -> return PhoneCountry.EG to normalize(trimmed)
        }
        // The longest matching code wins, so "+1" never swallows a longer one that starts the same way.
        val country = PhoneCountry.entries
            .filter { international.startsWith(it.dial) }
            .maxByOrNull { it.dial.length }
            ?: return PhoneCountry.EG to normalize(international)
        return country to normalize(international.drop(country.dial.length), country)
    }

    private fun digits(input: String): String = input
        .map(::toLatinDigit)
        .filter { it in '0'..'9' }
        .joinToString("")

    private fun toLatinDigit(c: Char): Char = when (c) {
        in '٠'..'٩' -> '0' + (c - '٠')
        in '۰'..'۹' -> '0' + (c - '۰')
        else -> c
    }
}
