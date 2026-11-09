package com.korashigroup.deal.feature.auth.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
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
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.core.ui.CollectEffects
import com.korashigroup.deal.core.ui.PhoneInput
import com.korashigroup.deal.core.ui.messageRes
import com.korashigroup.deal.core.util.formatNumber

/**
 * Create account, then Confirm your number, after the iOS sheets (screenshots IMG_1080, IMG_1144–1148). Both steps
 * live in one screen so the name and password never travel through navigation arguments.
 */
@Composable
fun RegisterScreen(
    onRegistered: () -> Unit,
    onOpenLogin: () -> Unit,
    onClose: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            RegisterEffect.Registered -> onRegistered()
            RegisterEffect.OpenLogin -> onOpenLogin()
            RegisterEffect.Close -> onClose()
        }
    }
    BackHandler(enabled = state.step == RegisterStep.Code) {
        viewModel.onIntent(RegisterIntent.BackClicked)
    }
    RegisterContent(state, viewModel::onIntent)
}

@Composable
fun RegisterContent(
    state: RegisterState,
    onIntent: (RegisterIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val submit = {
        focusManager.clearFocus()
        onIntent(RegisterIntent.Submit)
    }
    val onCode = state.step == RegisterStep.Code
    Column(
        modifier
            .fillMaxSize()
            .background(DealTheme.colors.surface)
            .imePadding()
    ) {
        AuthTopBar(
            title = stringResource(if (onCode) R.string.verify_title else R.string.register_title),
            onClose = { onIntent(RegisterIntent.CloseClicked) },
            onBack = if (onCode) ({ onIntent(RegisterIntent.BackClicked) }) else null
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = DealSpacing.xxl, vertical = DealSpacing.xxl),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
        ) {
            if (onCode) CodeStep(state, onIntent, submit) else DetailsStep(state, onIntent, submit)
        }
    }
}

@Composable
private fun ColumnScope.DetailsStep(
    state: RegisterState,
    onIntent: (RegisterIntent) -> Unit,
    submit: () -> Unit
) {
    val colors = DealTheme.colors
    DealTextField(
        value = state.name,
        onValueChange = { onIntent(RegisterIntent.NameChanged(it)) },
        label = stringResource(R.string.register_name_label),
        isError = state.nameError != null,
        errorMessage = state.nameError?.let { stringResource(it) },
        enabled = !state.submitting,
        imeAction = ImeAction.Next
    )
    DealPhoneField(
        value = state.mobile.number,
        onValueChange = { onIntent(RegisterIntent.MobileChanged(it)) },
        country = state.mobile.country,
        onCountryChange = { onIntent(RegisterIntent.CountryChanged(it)) },
        label = stringResource(R.string.auth_mobile_label),
        isError = state.mobileError != null,
        errorMessage = state.mobileError?.let { stringResource(it) },
        enabled = !state.submitting,
        imeAction = ImeAction.Next
    )
    DealTextField(
        value = state.password,
        onValueChange = { onIntent(RegisterIntent.PasswordChanged(it)) },
        label = stringResource(R.string.auth_password_label),
        isError = state.passwordError != null,
        errorMessage = state.passwordError?.let { stringResource(it) },
        enabled = !state.submitting,
        isPassword = true,
        imeAction = ImeAction.Next
    )
    DealTextField(
        value = state.confirmPassword,
        onValueChange = { onIntent(RegisterIntent.ConfirmPasswordChanged(it)) },
        label = stringResource(R.string.register_confirm_password_label),
        isError = state.confirmPasswordError != null,
        errorMessage = state.confirmPasswordError?.let { stringResource(it) },
        enabled = !state.submitting,
        isPassword = true,
        imeAction = ImeAction.Done,
        onImeAction = submit
    )
    Text(
        text = stringResource(R.string.register_password_hint),
        style = MaterialTheme.typography.bodySmall,
        color = colors.muted
    )
    FormError(state.formError)
    DealButton(
        text = stringResource(R.string.register_continue),
        onClick = submit,
        loading = state.submitting,
        modifier = Modifier.fillMaxWidth()
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(R.string.register_have_account),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.muted
        )
        AuthLink(
            text = stringResource(R.string.register_log_in),
            onClick = { onIntent(RegisterIntent.LogInClicked) }
        )
    }
}

@Composable
private fun ColumnScope.CodeStep(
    state: RegisterState,
    onIntent: (RegisterIntent) -> Unit,
    submit: () -> Unit
) {
    val colors = DealTheme.colors
    Text(
        text = buildAnnotatedString {
            append(stringResource(R.string.verify_sent_to))
            append(' ')
            // The left-to-right isolate keeps "+966…" from showing as "…966+" inside the Arabic sentence.
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = colors.ink)) {
                append("${LTR_ISOLATE}${state.mobile.full}${POP_ISOLATE}")
            }
        },
        style = MaterialTheme.typography.bodyLarge,
        color = colors.muted
    )
    DealTextField(
        value = state.code,
        onValueChange = { onIntent(RegisterIntent.CodeChanged(it)) },
        label = stringResource(R.string.verify_code_label),
        placeholder = stringResource(R.string.verify_code_placeholder),
        isError = state.codeError != null,
        errorMessage = state.codeError?.let { stringResource(it) },
        enabled = !state.submitting,
        keyboardType = KeyboardType.NumberPassword,
        imeAction = ImeAction.Done,
        onImeAction = submit
    )
    // A countdown in muted text, then the navy link, as on iOS; never a tappable-looking link that does nothing.
    if (state.resendSeconds > 0) {
        Text(
            text = stringResource(R.string.verify_resend_in, formatNumber(state.resendSeconds)),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = colors.muted,
            modifier = Modifier.padding(vertical = DealSpacing.xs, horizontal = DealSpacing.xxs)
        )
    } else {
        AuthLink(
            text = stringResource(R.string.verify_resend),
            onClick = { onIntent(RegisterIntent.ResendClicked) }
        )
    }
    FormError(state.formError)
    DealButton(
        text = stringResource(R.string.verify_submit),
        onClick = submit,
        loading = state.submitting,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun FormError(error: DataError?) {
    if (error == null) return
    Text(
        // The server explains what went wrong (number already registered, wrong code, too soon), like on iOS.
        text = error.message ?: stringResource(error.messageRes()),
        style = MaterialTheme.typography.bodyMedium,
        color = DealTheme.colors.danger
    )
}

// Unicode LEFT-TO-RIGHT ISOLATE and POP DIRECTIONAL ISOLATE, from code points so lint's BidiSpoofing check stays quiet.
private val LTR_ISOLATE = Char(0x2066)
private val POP_ISOLATE = Char(0x2069)

@DealPreviews
@Composable
private fun RegisterDetailsPreview() {
    DealPreviewSurface { RegisterContent(RegisterState(), onIntent = {}) }
}

@DealPreviews
@Composable
private fun RegisterCodePreview() {
    DealPreviewSurface {
        RegisterContent(
            RegisterState(
                step = RegisterStep.Code,
                mobile = PhoneInput(number = "01104581052"),
                resendSeconds = 57
            ),
            onIntent = {}
        )
    }
}

@Preview(name = "Errors")
@Composable
private fun RegisterErrorsPreview() {
    DealPreviewSurface {
        RegisterContent(
            RegisterState(
                name = "H",
                mobile = PhoneInput(number = "0115"),
                nameError = R.string.register_error_name,
                mobileError = R.string.auth_error_mobile_invalid,
                formError = DataError.Validation(message = "الرقم ده عليه حساب بالفعل.")
            ),
            onIntent = {}
        )
    }
}
