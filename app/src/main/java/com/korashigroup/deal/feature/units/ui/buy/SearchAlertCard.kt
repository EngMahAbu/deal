package com.korashigroup.deal.feature.units.ui.buy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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

internal const val SEARCH_ALERT_CARD_TAG = "search_alert_card"

/**
 * Search Alert ("نبّهني") inquiry card displayed under the empty search state (website component o5).
 * Enables the user to register their WhatsApp number for automated notifications when matching units are listed.
 */
@Composable
fun SearchAlertCard(
    phone: String,
    isSubmitting: Boolean,
    errorMessage: String?,
    phoneError: String?,
    onPhoneChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag(SEARCH_ALERT_CARD_TAG)
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.surface)
            .border(
                BorderStroke(DealSize.border, colors.line),
                RoundedCornerShape(DealRadius.xxxl)
            )
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(colors.sandSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    DealIcons.Bell,
                    contentDescription = null,
                    tint = colors.brand,
                    modifier = Modifier.size(DealSize.iconLarge)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.buy_alert_card_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.ink
                )
                Text(
                    text = stringResource(R.string.buy_alert_card_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSoft
                )
            }
        }

        DealTextField(
            value = phone,
            onValueChange = onPhoneChange,
            label = stringResource(R.string.buy_alert_phone_label),
            placeholder = stringResource(R.string.buy_alert_phone_placeholder),
            leadingIcon = DealIcons.MessageCircle,
            keyboardType = KeyboardType.Phone,
            isError = phoneError != null,
            errorMessage = phoneError,
            enabled = !isSubmitting,
            modifier = Modifier.fillMaxWidth()
        )

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = colors.danger
            )
        }

        Button(
            onClick = onSubmit,
            enabled = !isSubmitting && phone.isNotBlank(),
            shape = RoundedCornerShape(DealRadius.xl),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.brand,
                contentColor = colors.onBrand
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(DealSize.buttonHeight)
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(DealSize.iconMedium),
                    color = colors.onBrand,
                    strokeWidth = 2.dp
                )
                Spacer(Modifier.width(DealSpacing.sm))
                Text(
                    text = stringResource(R.string.buy_alert_submitting),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Icon(
                    DealIcons.Bell,
                    contentDescription = null,
                    modifier = Modifier.size(DealSize.iconMedium)
                )
                Spacer(Modifier.width(DealSpacing.sm))
                Text(
                    text = stringResource(R.string.buy_alert_submit),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@DealPreviews
@Composable
private fun SearchAlertCardInputPreview() {
    DealPreviewSurface {
        SearchAlertCard(
            phone = "01000000000",
            isSubmitting = false,
            errorMessage = null,
            phoneError = null,
            onPhoneChange = {},
            onSubmit = {},
            modifier = Modifier.padding(DealSpacing.lg)
        )
    }
}
