package com.korashigroup.deal.feature.units.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealButton
import com.korashigroup.deal.core.designsystem.component.DealButtonVariant
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.ui.messageRes
import com.korashigroup.deal.core.ui.unit.previewUnit

private const val HEADING_ALPHA = 0.8f
private const val CANCEL_ALPHA = 0.7f
private const val TERMS_ALPHA = 0.5f
private const val FIELD_BORDER_ALPHA = 0.3f
private const val PLACEHOLDER_ALPHA = 0.7f

/**
 * The website's "I'm interested in buying" form, inside the navy price card: name and mobile, the red box of
 * what is missing, "Send my interest", and the Terms and Privacy line. Cancel puts the two buttons back.
 */
@Composable
internal fun InterestForm(
    unit: UnitListing,
    form: ViewingBookingForm,
    onIntent: (UnitDetailIntent) -> Unit
) {
    val colors = DealTheme.colors
    val language = appLanguage()
    val nameFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { nameFocus.requestFocus() }
    val message = stringResource(
        R.string.unit_interest_message,
        unit.compound.get(language),
        unit.codeForDisplay
    )
    Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.unit_interest_heading),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.onBrand.copy(alpha = HEADING_ALPHA),
                modifier = Modifier.weight(1f)
            )
            Text(
                stringResource(R.string.unit_interest_cancel),
                style = MaterialTheme.typography.bodySmall,
                textDecoration = TextDecoration.Underline,
                color = colors.onBrand.copy(alpha = CANCEL_ALPHA),
                modifier = Modifier
                    .clickable(role = Role.Button) { onIntent(UnitDetailIntent.BookingDismissed) }
                    .padding(start = DealSpacing.sm)
            )
        }
        CardField(
            value = form.name,
            onValueChange = { onIntent(UnitDetailIntent.BookingNameChanged(it)) },
            placeholder = stringResource(R.string.unit_interest_name_placeholder),
            isError = form.showErrors && form.nameMissing,
            imeAction = ImeAction.Next,
            modifier = Modifier.focusRequester(nameFocus)
        )
        CardField(
            value = form.phone,
            onValueChange = { onIntent(UnitDetailIntent.BookingPhoneChanged(it)) },
            placeholder = stringResource(R.string.unit_interest_phone_placeholder),
            isError = form.showPhoneError,
            keyboardType = KeyboardType.Phone,
            imeAction = ImeAction.Done
        )
        val problems = listOfNotNull(
            stringResource(R.string.unit_interest_name_error)
                .takeIf { form.showErrors && form.nameMissing },
            stringResource(R.string.unit_interest_phone_error).takeIf { form.showPhoneError }
        )
        if (problems.isNotEmpty()) ErrorBox(problems)
        DealButton(
            text = stringResource(
                if (form.isSubmitting) {
                    R.string.unit_interest_sending
                } else {
                    R.string.unit_interest_send
                }
            ),
            onClick = { onIntent(UnitDetailIntent.BookingSubmitClicked(message)) },
            enabled = !form.isSubmitting,
            variant = DealButtonVariant.Accent,
            modifier = Modifier.fillMaxWidth()
        )
        form.submitError?.let { ErrorBox(listOf(stringResource(it.messageRes()))) }
        TermsLine(onIntent)
    }
}

/** White field with a faint white border on the navy card, as the website's inputs; the label is screen-reader only there. */
@Composable
private fun CardField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isError: Boolean,
    imeAction: ImeAction,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    val colors = DealTheme.colors
    val textStyle = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = DealSize.fieldHeight),
        singleLine = true,
        isError = isError,
        textStyle = textStyle,
        placeholder = {
            Text(
                placeholder,
                style = textStyle,
                color = colors.muted.copy(alpha = PLACEHOLDER_ALPHA)
            )
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        shape = RoundedCornerShape(DealRadius.xl),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = colors.ink,
            unfocusedTextColor = colors.ink,
            errorTextColor = colors.ink,
            focusedContainerColor = colors.surface,
            unfocusedContainerColor = colors.surface,
            errorContainerColor = colors.surface,
            focusedBorderColor = colors.accent,
            unfocusedBorderColor = colors.onBrand.copy(alpha = FIELD_BORDER_ALPHA),
            errorBorderColor = colors.danger,
            cursorColor = colors.accent
        )
    )
}

/** The website's red alert box: one message as a line, several as a bulleted list. */
@Composable
private fun ErrorBox(messages: List<String>) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xl)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.dangerSoft)
            .border(BorderStroke(2.dp, colors.danger), shape)
            .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Icon(
            DealIcons.AlertTriangle,
            contentDescription = null,
            tint = colors.danger,
            modifier = Modifier.size(DealSize.iconLarge)
        )
        Text(
            if (messages.size == 1) messages[0] else messages.joinToString("\n") { "• $it" },
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = colors.danger,
            modifier = Modifier.weight(1f)
        )
    }
}

/** "By confirming you agree to the Terms and Privacy", both words underlined links. */
@Composable
private fun TermsLine(onIntent: (UnitDetailIntent) -> Unit) {
    val colors = DealTheme.colors
    val terms = stringResource(R.string.unit_interest_terms)
    val privacy = stringResource(R.string.unit_interest_privacy)
    val line = stringResource(R.string.unit_interest_terms_line, terms, privacy)
    val linkStyle = TextLinkStyles(SpanStyle(textDecoration = TextDecoration.Underline))
    Text(
        buildAnnotatedString {
            append(line)
            listOf(
                terms to UnitDetailIntent.TermsClicked,
                privacy to UnitDetailIntent.PrivacyClicked
            ).forEach { (word, intent) ->
                val start = line.lastIndexOf(word)
                if (start >= 0) {
                    addLink(
                        LinkAnnotation.Clickable(word, linkStyle) { onIntent(intent) },
                        start,
                        start + word.length
                    )
                }
            }
        },
        style = MaterialTheme.typography.bodySmall,
        color = colors.onBrand.copy(alpha = TERMS_ALPHA),
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
}

@DealPreviews
@Composable
private fun InterestFormPreview() {
    DealPreviewSurface {
        Column(
            Modifier
                .background(DealTheme.colors.brand)
                .padding(DealSpacing.xl)
        ) {
            InterestForm(
                unit = previewUnit,
                form = ViewingBookingForm(name = "Houda", phone = "0115", showErrors = true),
                onIntent = {}
            )
        }
    }
}
