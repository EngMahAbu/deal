package com.korashigroup.deal.feature.auth.ui

import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.R
import com.korashigroup.deal.core.data.session.SessionRepository
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.core.ui.MviViewModel
import com.korashigroup.deal.core.ui.messageRes
import com.korashigroup.deal.feature.auth.domain.MobileNumber
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class LoginViewModel @Inject constructor(private val sessionRepository: SessionRepository) :
    MviViewModel<LoginState, LoginIntent, LoginEffect>(LoginState()) {
    override fun onIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.MobileChanged -> setState {
                copy(
                    mobile = MobileNumber.normalize(intent.value),
                    mobileError = null,
                    formError = null
                )
            }

            is LoginIntent.PasswordChanged -> setState {
                copy(password = intent.value, passwordError = null, formError = null)
            }

            LoginIntent.Submit -> submit()

            LoginIntent.ForgotPasswordClicked -> sendEffect(LoginEffect.OpenForgotPassword)

            LoginIntent.CreateAccountClicked -> sendEffect(LoginEffect.OpenRegister)

            LoginIntent.CloseClicked -> sendEffect(LoginEffect.Close)
        }
    }

    private fun submit() {
        val state = currentState
        if (state.submitting) return
        val mobileError = when {
            state.mobile.isEmpty() -> R.string.auth_error_mobile_required
            !MobileNumber.isValid(state.mobile) -> R.string.auth_error_mobile_invalid
            else -> null
        }
        val passwordError = R.string.auth_error_password_required.takeIf {
            state.password.isEmpty()
        }
        if (mobileError != null || passwordError != null) {
            setState { copy(mobileError = mobileError, passwordError = passwordError) }
            return
        }
        setState { copy(submitting = true, formError = null) }
        viewModelScope.launch {
            when (val result = sessionRepository.login(state.mobile, state.password)) {
                is ApiResult.Success -> {
                    setState { copy(submitting = false) }
                    sendEffect(LoginEffect.LoggedIn)
                }

                is ApiResult.Failure -> setState {
                    copy(submitting = false, formError = result.error.loginMessageRes())
                }
            }
        }
    }

    // The backend answers wrong details with 401 or 400; both mean the same thing to the user.
    private fun DataError.loginMessageRes(): Int = when (this) {
        DataError.Unauthorized, is DataError.Validation -> R.string.login_error_wrong_credentials
        else -> messageRes()
    }
}
