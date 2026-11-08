package com.korashigroup.deal.feature.units.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealButton
import com.korashigroup.deal.core.designsystem.component.DealTextField
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.model.cashRequired
import com.korashigroup.deal.core.model.monthlyInstallment
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.ui.compactAmount
import com.korashigroup.deal.core.ui.messageRes
import com.korashigroup.deal.core.ui.unit.previewUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ViewingBookingBottomSheet(
    form: ViewingBookingForm,
    unit: UnitListing,
    onIntent: (UnitDetailIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    ModalBottomSheet(
        onDismissRequest = { onIntent(UnitDetailIntent.BookingDismissed) },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DealTheme.colors.paper,
        dragHandle = null,
        modifier = modifier
    ) {
        ViewingBookingContent(
            form = form,
            unit = unit,
            onIntent = onIntent
        )
    }
}

@Composable
internal fun ViewingBookingContent(
    form: ViewingBookingForm,
    unit: UnitListing,
    onIntent: (UnitDetailIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val language = appLanguage()

    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(DealSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        // Top header with title and close X
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.booking_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
            IconButton(
                onClick = { onIntent(UnitDetailIntent.BookingDismissed) },
                modifier = Modifier.size(DealSize.headerButton)
            ) {
                Icon(
                    DealIcons.Close,
                    contentDescription = stringResource(R.string.action_close),
                    tint = colors.muted
                )
            }
        }

        // Subtitle
        Text(
            stringResource(R.string.booking_sheet_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkSoft
        )

        // Unit summary mini-card
        UnitMiniCard(unit, language)

        // Error banner if API submission failed
        if (form.submitError != null) {
            Text(
                stringResource(form.submitError.messageRes()),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.warning,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(DealRadius.lg))
                    .background(colors.warningSoft)
                    .padding(DealSpacing.md)
            )
        }

        // Name input
        DealTextField(
            value = form.name,
            onValueChange = { onIntent(UnitDetailIntent.BookingNameChanged(it)) },
            label = stringResource(R.string.booking_sheet_name),
            placeholder = stringResource(R.string.booking_sheet_name_placeholder),
            isError = form.showErrors && form.nameMissing,
            errorMessage = stringResource(R.string.booking_sheet_name_error)
                .takeIf { form.showErrors && form.nameMissing },
            imeAction = ImeAction.Next
        )

        // Phone input
        DealTextField(
            value = form.phone,
            onValueChange = { onIntent(UnitDetailIntent.BookingPhoneChanged(it)) },
            label = stringResource(R.string.booking_sheet_phone),
            placeholder = stringResource(R.string.booking_sheet_phone_placeholder),
            keyboardType = KeyboardType.Phone,
            isError = form.showErrors && form.phoneInvalid,
            errorMessage = stringResource(R.string.booking_sheet_phone_error)
                .takeIf { form.showErrors && form.phoneInvalid },
            imeAction = ImeAction.Next
        )

        // Optional notes / preferred time input
        DealTextField(
            value = form.notes,
            onValueChange = { onIntent(UnitDetailIntent.BookingNotesChanged(it)) },
            label = stringResource(R.string.booking_sheet_notes),
            placeholder = stringResource(R.string.booking_sheet_notes_placeholder),
            singleLine = false,
            imeAction = ImeAction.Done
        )

        // Submit button
        DealButton(
            text = stringResource(
                if (form.isSubmitting) {
                    R.string.booking_sheet_submitting
                } else {
                    R.string.booking_sheet_submit
                }
            ),
            onClick = { onIntent(UnitDetailIntent.BookingSubmitClicked) },
            enabled = !form.isSubmitting,
            leadingIcon = DealIcons.CalendarPlus,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun UnitMiniCard(unit: UnitListing, language: String) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xl)

    Box(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
            .padding(DealSpacing.lg)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    unit.compound.get(language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    stringResource(R.string.booking_sheet_unit_code, unit.codeForDisplay),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.brand,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(
                        R.string.unit_detail_cash_now
                    ) + ": " + compactAmount(unit.cashRequired),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSoft
                )
                Text(
                    "•",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted
                )
                Text(
                    stringResource(
                        R.string.unit_detail_monthly
                    ) + ": " + compactAmount(unit.monthlyInstallment),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSoft
                )
            }
        }
    }
}

@DealPreviews
@Composable
private fun ViewingBookingSheetPreview() {
    DealPreviewSurface {
        ViewingBookingContent(
            form = ViewingBookingForm(
                name = "أحمد محمد",
                phone = "01012345678",
                notes = "يفضل يوم السبت"
            ),
            unit = previewUnit,
            onIntent = {}
        )
    }
}
