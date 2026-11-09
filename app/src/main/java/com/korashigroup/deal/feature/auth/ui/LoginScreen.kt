package com.korashigroup.deal.feature.auth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealButton
import com.korashigroup.deal.core.designsystem.component.DealPhoneField
import com.korashigroup.deal.core.designsystem.component.DealTextField
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.ui.CollectEffects
import com.korashigroup.deal.core.ui.PhoneInput

/**
 * Log in with mobile number and password, after the iOS sheet (screenshot IMG_1078). iOS presents it as a sheet;
 * here it is a full screen with the same title bar and close X.
 */
@Composable
fun LoginScreen(
    onLoggedIn: () -> Unit,
    onClose: () -> Unit,
    onOpenForgotPassword: () -> Unit,
    onOpenRegister: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            LoginEffect.LoggedIn -> onLoggedIn()
            LoginEffect.Close -> onClose()
            LoginEffect.OpenForgotPassword -> onOpenForgotPassword()
            LoginEffect.OpenRegister -> onOpenRegister()
        }
    }
    LoginContent(state, viewModel::onIntent)
}

@Composable
fun LoginContent(
    state: LoginState,
    onIntent: (LoginIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val focusManager = LocalFocusManager.current
    val submit = {
        focusManager.clearFocus()
        onIntent(LoginIntent.Submit)
    }
    Column(
        modifier
            .fillMaxSize()
            .background(colors.surface)
            .imePadding()
    ) {
        AuthTopBar(
            title = stringResource(R.string.login_title),
            onClose = { onIntent(LoginIntent.CloseClicked) }
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = DealSpacing.xxl, vertical = DealSpacing.xxl),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
        ) {
            DealPhoneField(
                value = state.mobile.number,
                onValueChange = { onIntent(LoginIntent.MobileChanged(it)) },
                country = state.mobile.country,
                onCountryChange = { onIntent(LoginIntent.CountryChanged(it)) },
                label = stringResource(R.string.auth_mobile_label),
                isError = state.mobileError != null,
                errorMessage = state.mobileError?.let { stringResource(it) },
                enabled = !state.submitting,
                imeAction = ImeAction.Next
            )
            DealTextField(
                value = state.password,
                onValueChange = { onIntent(LoginIntent.PasswordChanged(it)) },
                label = stringResource(R.string.auth_password_label),
                isError = state.passwordError != null,
                errorMessage = state.passwordError?.let { stringResource(it) },
                enabled = !state.submitting,
                isPassword = true,
                imeAction = ImeAction.Done,
                onImeAction = submit
            )
            AuthLink(
                text = stringResource(R.string.login_forgot_password),
                onClick = { onIntent(LoginIntent.ForgotPasswordClicked) }
            )
            state.formError?.let {
                Text(
                    text = stringResource(it),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.danger
                )
            }
            DealButton(
                text = stringResource(R.string.login_submit),
                onClick = submit,
                loading = state.submitting,
                modifier = Modifier.fillMaxWidth()
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.login_no_account),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.muted
                )
                AuthLink(
                    text = stringResource(R.string.login_create_account),
                    onClick = { onIntent(LoginIntent.CreateAccountClicked) }
                )
            }
        }
    }
}

/** The bold navy text links of the iOS auth sheets ("Forgot password?", "Create one", "Log in"). */
@Composable
fun AuthLink(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    // Plain clickable text, not a TextButton, so the link lines up with the field edges as on iOS.
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Bold,
        color = DealTheme.colors.brand,
        modifier = modifier
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = DealSpacing.xs, horizontal = DealSpacing.xxs)
    )
}

@DealPreviews
@Composable
private fun LoginContentPreview() {
    DealPreviewSurface { LoginContent(LoginState(), onIntent = {}) }
}

@Preview(name = "Errors")
@Composable
private fun LoginContentErrorsPreview() {
    DealPreviewSurface {
        LoginContent(
            LoginState(
                mobile = PhoneInput(number = "0115"),
                mobileError = R.string.auth_error_mobile_invalid,
                formError = R.string.login_error_wrong_credentials
            ),
            onIntent = {}
        )
    }
}
