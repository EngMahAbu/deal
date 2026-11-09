package com.korashigroup.deal.core.designsystem.component

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.PhoneCountry

/**
 * A mobile number field with the website's country code picker at its start ("+20 ⌄"). [value] is only the number
 * typed after the code; build what the backend gets with `MobileNumber.compose`. Use it wherever the app asks for a
 * phone number.
 */
@Composable
fun DealPhoneField(
    value: String,
    onValueChange: (String) -> Unit,
    country: PhoneCountry,
    onCountryChange: (PhoneCountry) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    isError: Boolean = false,
    errorMessage: String? = null,
    enabled: Boolean = true,
    imeAction: ImeAction = ImeAction.Default,
    onImeAction: (() -> Unit)? = null
) {
    DealTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = label,
        placeholder = stringResource(
            if (country == PhoneCountry.EG) {
                R.string.phone_placeholder_egypt
            } else {
                R.string.phone_placeholder_international
            }
        ),
        isError = isError,
        errorMessage = errorMessage,
        enabled = enabled,
        keyboardType = KeyboardType.Phone,
        imeAction = imeAction,
        onImeAction = onImeAction,
        leadingContent = { CountryCodePicker(country, onCountryChange, enabled) },
        ltrInput = true
    )
}

@Composable
private fun CountryCodePicker(
    country: PhoneCountry,
    onCountryChange: (PhoneCountry) -> Unit,
    enabled: Boolean
) {
    val colors = DealTheme.colors
    var expanded by remember { mutableStateOf(false) }
    val description = stringResource(R.string.phone_country_code)
    Box {
        Row(
            modifier = Modifier
                .clickable(enabled = enabled, role = Role.DropdownList) { expanded = true }
                .semantics { contentDescription = description }
                .padding(horizontal = DealSpacing.md, vertical = DealSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.xxs)
        ) {
            DialCode(country, fontWeight = FontWeight.SemiBold)
            Icon(
                DealIcons.ChevronDown,
                contentDescription = null,
                tint = colors.brand,
                modifier = Modifier.size(DealSize.iconSmall)
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            PhoneCountry.entries.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
                            Text(stringResource(option.nameRes), color = colors.ink)
                            DialCode(option, color = colors.muted)
                        }
                    },
                    onClick = {
                        expanded = false
                        onCountryChange(option)
                    }
                )
            }
        }
    }
}

/** "+966", kept left to right so Arabic text never shows it as "966+". */
@Composable
private fun DialCode(
    country: PhoneCountry,
    fontWeight: FontWeight? = null,
    color: Color = DealTheme.colors.ink
) {
    Text(
        text = "+${country.dial}",
        style = MaterialTheme.typography.labelMedium.copy(textDirection = TextDirection.Ltr),
        fontWeight = fontWeight,
        color = color
    )
}

@get:StringRes
private val PhoneCountry.nameRes: Int
    get() = when (this) {
        PhoneCountry.EG -> R.string.country_eg
        PhoneCountry.SA -> R.string.country_sa
        PhoneCountry.AE -> R.string.country_ae
        PhoneCountry.KW -> R.string.country_kw
        PhoneCountry.QA -> R.string.country_qa
        PhoneCountry.BH -> R.string.country_bh
        PhoneCountry.OM -> R.string.country_om
        PhoneCountry.JO -> R.string.country_jo
        PhoneCountry.LB -> R.string.country_lb
        PhoneCountry.PS -> R.string.country_ps
        PhoneCountry.SY -> R.string.country_sy
        PhoneCountry.IQ -> R.string.country_iq
        PhoneCountry.YE -> R.string.country_ye
        PhoneCountry.SD -> R.string.country_sd
        PhoneCountry.LY -> R.string.country_ly
        PhoneCountry.TN -> R.string.country_tn
        PhoneCountry.DZ -> R.string.country_dz
        PhoneCountry.MA -> R.string.country_ma
        PhoneCountry.US -> R.string.country_us
        PhoneCountry.GB -> R.string.country_gb
        PhoneCountry.DE -> R.string.country_de
        PhoneCountry.FR -> R.string.country_fr
        PhoneCountry.IT -> R.string.country_it
    }

@DealPreviews
@Composable
private fun DealPhoneFieldPreview() {
    DealPreviewSurface {
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)) {
            DealPhoneField(
                value = "",
                onValueChange = {},
                country = PhoneCountry.EG,
                onCountryChange = {},
                label = "رقم الموبايل"
            )
            DealPhoneField(
                value = "501234567",
                onValueChange = {},
                country = PhoneCountry.SA,
                onCountryChange = {},
                label = "Mobile",
                isError = true,
                errorMessage = "Enter a valid mobile number."
            )
        }
    }
}
