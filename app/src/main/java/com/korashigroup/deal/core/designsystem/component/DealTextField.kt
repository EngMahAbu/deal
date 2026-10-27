package com.korashigroup.deal.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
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
    keyboardType: KeyboardType = KeyboardType.Text
) {
    val colors = DealTheme.colors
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
            textStyle = MaterialTheme.typography.labelMedium,
            placeholder = placeholder?.let {
                {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.ink.copy(alpha = PLACEHOLDER_ALPHA),
                        // One line with an ellipsis, like iOS ("Compound, devel…"), so a long hint never grows the field.
                        maxLines = if (singleLine) 1 else Int.MAX_VALUE,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            leadingIcon = leadingIcon?.let {
                { Icon(it, contentDescription = null, Modifier.size(DealSize.iconMedium)) }
            },
            trailingIcon = trailingIcon?.let {
                { Icon(it, contentDescription = null, Modifier.size(DealSize.iconMedium)) }
            },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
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
                isError = true,
                errorMessage = "At least 8 characters"
            )
            DealTextField(value = "Disabled", onValueChange = {}, enabled = false)
        }
    }
}
