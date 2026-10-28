package com.korashigroup.deal.feature.auth.ui

import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.R
import com.korashigroup.deal.core.data.session.SessionRepository
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.core.ui.MviViewModel
import com.korashigroup.deal.core.util.MobileNumber
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Sign-up with the website's rules (its sign-in sheet `C5`): name, mobile, password twice, then the texted code. */
@HiltViewModel
class RegisterViewModel @Inject constructor(private val sessionRepository: SessionRepository) :
    MviViewModel<RegisterState, RegisterIntent, RegisterEffect>(RegisterState()) {
    private var countdown: Job? = null

    override fun onIntent(intent: RegisterIntent) {
        when (intent) {
            is RegisterIntent.NameChanged -> setState {
                copy(name = intent.value, nameError = null, formError = null)
            }

            is RegisterIntent.MobileChanged -> setState {
                copy(
                    mobile = MobileNumber.normalize(intent.value),
                    mobileError = null,
                    formError = null
                )
            }

            is RegisterIntent.PasswordChanged -> setState {
                copy(password = intent.value, passwordError = null, formError = null)
            }

            is RegisterIntent.ConfirmPasswordChanged -> setState {
                copy(confirmPassword = intent.value, confirmPasswordError = null, formError = null)
            }

            is RegisterIntent.CodeChanged -> setState {
                copy(
                    code = intent.value.filter {
                        it in '0'..'9'
                    }.take(CODE_MAX),
                    codeError = null,
                    formError = null
                )
            }

            RegisterIntent.Submit -> when (currentState.step) {
                RegisterStep.Details -> sendCode()
                RegisterStep.Code -> createAccount()
            }

            RegisterIntent.ResendClicked -> resendCode()

            RegisterIntent.BackClicked -> setState {
                copy(step = RegisterStep.Details, code = "", codeError = null, formError = null)
            }

            RegisterIntent.LogInClicked -> sendEffect(RegisterEffect.OpenLogin)

            RegisterIntent.CloseClicked -> sendEffect(RegisterEffect.Close)
        }
    }

    private fun sendCode() {
        val state = currentState
        if (state.submitting) return
        val nameError = R.string.register_error_name.takeIf { state.name.trim().length < NAME_MIN }
        val mobileError = when {
            state.mobile.isEmpty() -> R.string.auth_error_mobile_required
            !MobileNumber.isValid(state.mobile) -> R.string.auth_error_mobile_invalid
            else -> null
        }
        val passwordError = R.string.register_error_password_short.takeIf {
            state.password.length <
                PASSWORD_MIN
        }
        val confirmError = R.string.register_error_password_mismatch.takeIf {
            passwordError == null && state.confirmPassword != state.password
        }
        if (listOf(nameError, mobileError, passwordError, confirmError).any { it != null }) {
            setState {
                copy(
                    nameError = nameError,
                    mobileError = mobileError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmError
                )
            }
            return
        }
        requestCode()
    }

    private fun resendCode() {
        val state = currentState
        if (state.submitting || state.resendSeconds > 0) return
        requestCode()
    }

    private fun requestCode() {
        val state = currentState
        setState { copy(submitting = true, formError = null) }
        viewModelScope.launch {
            val result = sessionRepository.startRegistration(
                state.name.trim(),
                state.mobile,
                state.password
            )
            when (result) {
                is ApiResult.Success -> {
                    setState { copy(submitting = false, step = RegisterStep.Code) }
                    startCountdown()
                }

                // "Too soon" means a code was already sent a moment ago, so the code step is still the right place
                // (the website does the same).
                is ApiResult.Failure -> setState {
                    copy(
                        submitting = false,
                        formError = result.error,
                        step = if (result.error.isTooManyRequests()) RegisterStep.Code else step
                    )
                }
            }
        }
    }

    private fun createAccount() {
        val state = currentState
        if (state.submitting) return
        if (state.code.length < CODE_MIN) {
            setState { copy(codeError = R.string.register_error_code) }
            return
        }
        setState { copy(submitting = true, formError = null) }
        viewModelScope.launch {
            when (
                val result =
                    sessionRepository.register(
                        state.name.trim(),
                        state.mobile,
                        state.password,
                        state.code
                    )
            ) {
                is ApiResult.Success -> {
                    setState { copy(submitting = false) }
                    sendEffect(RegisterEffect.Registered)
                }

                is ApiResult.Failure -> setState {
                    copy(submitting = false, formError = result.error)
                }
            }
        }
    }

    private fun startCountdown() {
        countdown?.cancel()
        countdown = viewModelScope.launch {
            for (seconds in RESEND_SECONDS downTo 1) {
                setState { copy(resendSeconds = seconds) }
                delay(ONE_SECOND)
            }
            setState { copy(resendSeconds = 0) }
        }
    }

    private fun DataError.isTooManyRequests() =
        this is DataError.Server && code == HTTP_TOO_MANY_REQUESTS

    private companion object {
        const val NAME_MIN = 2
        const val PASSWORD_MIN = 8
        const val CODE_MIN = 4
        const val CODE_MAX = 8
        const val RESEND_SECONDS = 60
        const val ONE_SECOND = 1_000L
        const val HTTP_TOO_MANY_REQUESTS = 429
    }
}
