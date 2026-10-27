package com.korashigroup.deal.feature.auth.domain

/** Egyptian mobile numbers as the backend expects them: 11 digits, `01` then 0, 1, 2 or 5 (Vodafone, Etisalat…). */
object MobileNumber {
    private const val LENGTH = 11
    private val VALID = Regex("01[0125]\\d{8}")

    /**
     * Keeps only digits, turning Arabic-Indic and Persian digits (typed from an Arabic keyboard) into Latin ones, and
     * caps the length so the field cannot grow past a full number.
     */
    fun normalize(input: String): String = input
        .map(::toLatinDigit)
        .filter { it in '0'..'9' }
        .joinToString("")
        .take(LENGTH)

    fun isValid(number: String): Boolean = VALID.matches(number)

    private fun toLatinDigit(c: Char): Char = when (c) {
        in '٠'..'٩' -> '0' + (c - '٠')
        in '۰'..'۹' -> '0' + (c - '۰')
        else -> c
    }
}
