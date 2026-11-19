package com.korashigroup.deal.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme

private const val PLACEHOLDER_ALPHA = 0.4f
private const val DISABLED_BORDER_ALPHA = 0.5f
private const val DISABLED_FILL_ALPHA = 0.2f

/** Text field from doc 02 section 4, with the label above the field as on the website. */
@Composable
fun DealTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    isError: Boolean = false,
    errorMessage: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Default,
    onImeAction: (() -> Unit)? = null,
    isPassword: Boolean = false,
    /** Muted text at the end of the field, such as a currency ("EGP"). */
    suffix: String? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    /** Content at the start of the field, such as a country code; replaces [leadingIcon]. */
    leadingContent: (@Composable () -> Unit)? = null,
    /** Lays the text out left to right in Arabic too, for numbers such as phones. */
    ltrInput: Boolean = false,
    /** Overrides the text alignment, e.g. an LTR code kept on the right in Arabic like the website. */
    textAlign: TextAlign? = null
) {
    val colors = DealTheme.colors
    val textStyle = MaterialTheme.typography.labelMedium.let {
        if (ltrInput) it.copy(textDirection = TextDirection.Ltr) else it
    }.let { if (textAlign != null) it.copy(textAlign = textAlign) else it }
    // A password field brings its own show/hide eye (iOS), which replaces any trailing icon.
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    val trailing: (@Composable () -> Unit)? = when {
        isPassword -> {
            {
                val description = if (passwordVisible) {
                    R.string.action_hide_password
                } else {
                    R.string.action_show_password
                }
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        if (passwordVisible) DealIcons.EyeOff else DealIcons.Eye,
                        contentDescription = stringResource(description),
                        modifier = Modifier.size(DealSize.iconMedium)
                    )
                }
            }
        }

        trailingIcon != null -> {
            { Icon(trailingIcon, contentDescription = null, Modifier.size(DealSize.iconMedium)) }
        }

        suffix != null -> {
            {
                Text(
                    suffix,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.muted,
                    modifier = Modifier.padding(end = DealSpacing.lg)
                )
            }
        }

        else -> null
    }
    Column(modifier = modifier) {
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.inkSoft,
                modifier = Modifier.padding(bottom = DealSpacing.sm)
            )
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = DealSize.fieldHeight),
            enabled = enabled,
            singleLine = singleLine,
            isError = isError,
            textStyle = textStyle,
            placeholder = placeholder?.let {
                {
                    Text(
                        text = it,
                        style = textStyle,
                        color = colors.ink.copy(alpha = PLACEHOLDER_ALPHA),
                        // One line with an ellipsis, like iOS ("Compound, devel…"), so a long hint never grows the field.
                        maxLines = if (singleLine) 1 else Int.MAX_VALUE,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            leadingIcon = leadingContent ?: leadingIcon?.let {
                { Icon(it, contentDescription = null, Modifier.size(DealSize.iconMedium)) }
            },
            trailingIcon = trailing,
            visualTransformation = if (isPassword && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                visualTransformation
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isPassword) KeyboardType.Password else keyboardType,
                imeAction = imeAction
            ),
            keyboardActions = KeyboardActions(onAny = {
                onImeAction?.invoke()
                    ?: defaultKeyboardAction(imeAction)
            }),
            shape = MaterialTheme.shapes.medium,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = colors.ink,
                unfocusedTextColor = colors.ink,
                focusedContainerColor = colors.surface,
                unfocusedContainerColor = colors.field,
                errorContainerColor = colors.field,
                disabledContainerColor = colors.line.copy(alpha = DISABLED_FILL_ALPHA),
                focusedBorderColor = colors.brand,
                unfocusedBorderColor = colors.fieldBorder,
                errorBorderColor = colors.danger,
                disabledBorderColor = colors.line.copy(alpha = DISABLED_BORDER_ALPHA),
                cursorColor = colors.brand,
                focusedLeadingIconColor = colors.brand,
                unfocusedLeadingIconColor = colors.muted,
                focusedTrailingIconColor = colors.brand,
                unfocusedTrailingIconColor = colors.muted
            )
        )
        if (isError && errorMessage != null) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = colors.danger,
                modifier = Modifier.padding(top = DealSpacing.xs)
            )
        }
    }
}

@DealPreviews
@Composable
private fun DealTextFieldPreview() {
    DealPreviewSurface {
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)) {
            DealTextField(value = "", onValueChange = {
            }, label = "رقم الهاتف", placeholder = "01xxxxxxxxx")
            DealTextField(value = "Madinaty", onValueChange = {
            }, label = "Search", leadingIcon = DealIcons.Inbox)
            DealTextField(
                value = "123",
                onValueChange = {},
                label = "Password",
                isPassword = true,
                isError = true,
                errorMessage = "At least 8 characters"
            )
            DealTextField(value = "Disabled", onValueChange = {}, enabled = false)
        }
    }
}
