package com.korashigroup.deal.core.ui

import androidx.annotation.StringRes
import com.korashigroup.deal.R
import com.korashigroup.deal.core.model.PhoneCountry
import com.korashigroup.deal.core.util.MobileNumber

/** What a `DealPhoneField` holds: the picked country and the number typed after its code. */
data class PhoneInput(val country: PhoneCountry = PhoneCountry.Default, val number: String = "") {
    /** The number as the backend gets it, see [MobileNumber.compose]. */
    val full: String get() = MobileNumber.compose(country, number)

    /** The typed text changed. A pasted full number (`+966…` or `00966…`) also switches the country. */
    fun typed(input: String): PhoneInput {
        val trimmed = input.trim()
        if (trimmed.startsWith('+') || trimmed.startsWith("00")) {
            val (pasted, local) = MobileNumber.split(trimmed)
            return PhoneInput(pasted, local)
        }
        return copy(number = MobileNumber.normalize(input, country))
    }

    fun withCountry(country: PhoneCountry): PhoneInput =
        PhoneInput(country, MobileNumber.normalize(number, country))

    /** The message for a missing or invalid number, or null when it can be sent. */
    @get:StringRes
    val error: Int?
        get() = when {
            number.isEmpty() -> R.string.auth_error_mobile_required
            MobileNumber.isValid(full) -> null
            country == PhoneCountry.EG -> R.string.auth_error_mobile_invalid
            else -> R.string.auth_error_mobile_invalid_international
        }
}
