package com.korashigroup.deal.feature.units.ui.buy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealTextField
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.feature.units.domain.ActiveFilter

internal const val SEARCH_ALERT_CARD_TAG = "search_alert_card"

private val TileSize = 56.dp
private val TileIconSize = 28.dp

/**
 * The website's no-results card on the Buy page: a navy bell tile, the "nothing today" copy, the search's
 * filters as plain pills, the WhatsApp alert ("نبّهني") form and a link that clears the filters.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchAlertCard(
    filters: List<ActiveFilter>,
    phone: String,
    isSubmitting: Boolean,
    errorMessage: String?,
    phoneError: String?,
    onPhoneChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.card)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Column(
        modifier
            .fillMaxWidth()
            .testTag(SEARCH_ALERT_CARD_TAG)
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
            .padding(DealSpacing.xxl)
    ) {
        Box(
            Modifier
                .size(TileSize)
                .clip(RoundedCornerShape(DealRadius.xl))
                .background(colors.brand),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                DealIcons.Bell,
                contentDescription = null,
                tint = colors.onBrand,
                modifier = Modifier.size(TileIconSize)
            )
        }
        Text(
            stringResource(R.string.buy_empty_title),
            style = MaterialTheme.typography.headlineSmall,
            color = colors.ink,
            modifier = Modifier.padding(top = DealSpacing.xl)
        )
        Text(
            stringResource(R.string.buy_empty_text),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.inkSoft,
            modifier = Modifier.padding(top = DealSpacing.sm)
        )
        if (filters.isNotEmpty()) {
            FlowRow(
                Modifier.padding(top = DealSpacing.lg),
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
            ) {
                filters.forEach { filter ->
                    Text(
                        filter.label(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSoft,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.paper)
                            .border(BorderStroke(DealSize.border, colors.line), CircleShape)
                            .padding(horizontal = DealSpacing.md, vertical = DealSpacing.xxs)
                    )
                }
            }
        }
        Spacer(Modifier.height(DealSpacing.xxl))
        DealTextField(
            value = phone,
            onValueChange = onPhoneChange,
            placeholder = stringResource(R.string.buy_alert_phone_placeholder),
            keyboardType = KeyboardType.Phone,
            imeAction = ImeAction.Send,
            onImeAction = onSubmit,
            isError = phoneError != null,
            enabled = !isSubmitting,
            // Typed left to right but kept on the right in Arabic, like the website's phone field.
            ltrInput = true,
            textAlign = if (rtl) TextAlign.End else TextAlign.Start,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = onSubmit,
            enabled = !isSubmitting,
            shape = RoundedCornerShape(DealRadius.xl),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.brand,
                contentColor = colors.onBrand,
                disabledContainerColor = colors.brand.copy(alpha = 0.6f),
                disabledContentColor = colors.onBrand
            ),
            modifier = Modifier
                .padding(top = DealSpacing.md)
                .fillMaxWidth()
                .height(DealSize.fieldHeight)
        ) {
            Icon(
                DealIcons.Bell,
                contentDescription = null,
                modifier = Modifier.size(DealSize.iconMedium)
            )
            Spacer(Modifier.width(DealSpacing.sm))
            Text(
                stringResource(
                    if (isSubmitting) R.string.buy_alert_submitting else R.string.buy_alert_submit
                ),
                style = MaterialTheme.typography.labelLarge
            )
        }
        // The website lists the send error and the phone error together under the form.
        listOfNotNull(errorMessage, phoneError).forEach { message ->
            Text(
                message,
                style = MaterialTheme.typography.bodySmall,
                color = colors.danger,
                modifier = Modifier.padding(top = DealSpacing.md)
            )
        }
        Text(
            stringResource(R.string.buy_empty_clear),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.inkSoft,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier
                .padding(top = DealSpacing.xl)
                .heightIn(min = DealSize.headerButton)
                .clickable(role = Role.Button, onClick = onClearAll)
                .padding(vertical = DealSpacing.md)
        )
    }
}

@DealPreviews
@Composable
private fun SearchAlertCardPreview() {
    DealPreviewSurface {
        SearchAlertCard(
            filters = listOf(ActiveFilter.Bedrooms(3)),
            phone = "",
            isSubmitting = false,
            errorMessage = null,
            phoneError = null,
            onPhoneChange = {},
            onSubmit = {},
            onClearAll = {},
            modifier = Modifier.padding(DealSpacing.lg)
        )
    }
}
