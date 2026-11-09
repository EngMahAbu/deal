package com.korashigroup.deal.feature.auth.ui

import androidx.annotation.StringRes
import com.korashigroup.deal.core.model.PhoneCountry
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.core.ui.PhoneInput

/** The two sheets of sign-up on iOS: the details form, then the texted code. */
enum class RegisterStep { Details, Code }

data class RegisterState(
    val step: RegisterStep = RegisterStep.Details,
    val name: String = "",
    val mobile: PhoneInput = PhoneInput(),
    val password: String = "",
    val confirmPassword: String = "",
    val code: String = "",
    @StringRes val nameError: Int? = null,
    @StringRes val mobileError: Int? = null,
    @StringRes val passwordError: Int? = null,
    @StringRes val confirmPasswordError: Int? = null,
    @StringRes val codeError: Int? = null,
    /** A failed call, shown in red above the button. The server's own text wins when it sent one, as on iOS. */
    val formError: DataError? = null,
    val submitting: Boolean = false,
    /** Seconds until "Resend code" can be tapped again; 0 when it can. */
    val resendSeconds: Int = 0
)

sealed interface RegisterIntent {
    data class NameChanged(val value: String) : RegisterIntent

    data class MobileChanged(val value: String) : RegisterIntent

    data class CountryChanged(val country: PhoneCountry) : RegisterIntent

    data class PasswordChanged(val value: String) : RegisterIntent

    data class ConfirmPasswordChanged(val value: String) : RegisterIntent

    data class CodeChanged(val value: String) : RegisterIntent

    /** Continue on the details step, Create account on the code step. */
    data object Submit : RegisterIntent

    data object ResendClicked : RegisterIntent

    /** The back arrow (or system back) on the code step, which returns to the details. */
    data object BackClicked : RegisterIntent

    data object LogInClicked : RegisterIntent

    data object CloseClicked : RegisterIntent
}

sealed interface RegisterEffect {
    data object Registered : RegisterEffect

    data object OpenLogin : RegisterEffect

    data object Close : RegisterEffect
}
