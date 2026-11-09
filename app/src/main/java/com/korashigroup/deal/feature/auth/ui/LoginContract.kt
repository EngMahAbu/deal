package com.korashigroup.deal.feature.auth.ui

import androidx.annotation.StringRes
import com.korashigroup.deal.core.model.PhoneCountry
import com.korashigroup.deal.core.ui.PhoneInput

data class LoginState(
    val mobile: PhoneInput = PhoneInput(),
    val password: String = "",
    @StringRes val mobileError: Int? = null,
    @StringRes val passwordError: Int? = null,
    /** A failed sign-in (wrong details, no connection, server error), shown above the button. */
    @StringRes val formError: Int? = null,
    val submitting: Boolean = false
)

sealed interface LoginIntent {
    data class MobileChanged(val value: String) : LoginIntent

    data class CountryChanged(val country: PhoneCountry) : LoginIntent

    data class PasswordChanged(val value: String) : LoginIntent

    data object Submit : LoginIntent

    data object ForgotPasswordClicked : LoginIntent

    data object CreateAccountClicked : LoginIntent

    data object CloseClicked : LoginIntent
}

sealed interface LoginEffect {
    data object LoggedIn : LoginEffect

    data object OpenForgotPassword : LoginEffect

    data object OpenRegister : LoginEffect

    data object Close : LoginEffect
}
