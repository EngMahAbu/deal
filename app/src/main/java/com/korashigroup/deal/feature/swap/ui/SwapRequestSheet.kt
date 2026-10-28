package com.korashigroup.deal.feature.swap.ui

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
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
import com.korashigroup.deal.core.model.buyerFee
import com.korashigroup.deal.core.model.monthlyInstallment
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.ui.compactAmount
import com.korashigroup.deal.core.ui.messageRes
import com.korashigroup.deal.core.ui.unit.previewUnit
import com.korashigroup.deal.feature.swap.domain.MyUnit
import com.korashigroup.deal.feature.swap.domain.SwapMatch
import kotlin.math.abs

/** "Request the swap" (iOS IMG_1135–1136): the new unit and its figures, then name, mobile and Send. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SwapRequestSheetHost(state: SwapState, onIntent: (SwapIntent) -> Unit) {
    val form = state.request ?: return
    ModalBottomSheet(
        onDismissRequest = { onIntent(SwapIntent.RequestDismissed) },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DealTheme.colors.paper,
        dragHandle = null
    ) {
        SwapRequestContent(form, state.mine, onIntent)
    }
}

@Composable
private fun SwapRequestContent(
    form: SwapRequestForm,
    mine: MyUnit,
    onIntent: (SwapIntent) -> Unit
) {
    val colors = DealTheme.colors
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(DealSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        TitleRow(onClose = { onIntent(SwapIntent.RequestDismissed) })
        Summary(form.match, mine)
        DealTextField(
            value = form.name,
            onValueChange = { onIntent(SwapIntent.NameChanged(it)) },
            label = stringResource(R.string.swap_request_name),
            placeholder = stringResource(R.string.swap_request_name),
            isError = form.showErrors && form.nameMissing,
            errorMessage = stringResource(R.string.swap_request_name_error)
                .takeIf { form.showErrors && form.nameMissing },
            imeAction = ImeAction.Next
        )
        DealTextField(
            value = form.mobile,
            onValueChange = { onIntent(SwapIntent.MobileChanged(it)) },
            label = stringResource(R.string.swap_request_mobile),
            placeholder = MOBILE_PLACEHOLDER,
            isError = form.showErrors && form.mobileInvalid,
            errorMessage = stringResource(R.string.swap_request_mobile_error)
                .takeIf { form.showErrors && form.mobileInvalid },
            keyboardType = KeyboardType.Phone,
            imeAction = ImeAction.Done
        )
        DealButton(
            text = stringResource(
                if (form.isSending) R.string.swap_request_sending else R.string.swap_request_send
            ),
            onClick = { onIntent(SwapIntent.SendClicked) },
            enabled = !form.isSending,
            leadingIcon = DealIcons.ArrowLeftRight,
            modifier = Modifier.fillMaxWidth()
        )
        form.sendError?.let { error ->
            Text(
                stringResource(error.messageRes()),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.danger
            )
        }
        Text(
            stringResource(R.string.swap_request_footnote),
            style = MaterialTheme.typography.bodySmall,
            color = colors.muted
        )
    }
}

private const val MOBILE_PLACEHOLDER = "01xxxxxxxxx"

@Composable
private fun TitleRow(onClose: () -> Unit) {
    val colors = DealTheme.colors
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        TextButton(onClick = onClose, modifier = Modifier.align(Alignment.CenterStart)) {
            Text(
                stringResource(R.string.action_close),
                style = MaterialTheme.typography.titleMedium,
                color = colors.brand
            )
        }
        Text(
            stringResource(R.string.swap_request_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = DealSpacing.giant + DealSpacing.xxl)
        )
    }
}

/** New unit, the difference (once "Paid so far" is in) and the new monthly, as on the website. */
@Composable
private fun Summary(match: SwapMatch, mine: MyUnit) {
    val colors = DealTheme.colors
    val unit = match.unit
    val egp = stringResource(R.string.currency_egp)
    val shape = RoundedCornerShape(DealRadius.xxl)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
            .padding(DealSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        SummaryRow(
            stringResource(R.string.swap_request_new_unit),
            unit.compound.get(appLanguage())
        )
        match.difference?.let { difference ->
            SummaryRow(
                stringResource(
                    when {
                        difference > 0 -> R.string.swap_request_you_pay
                        difference < 0 -> R.string.swap_request_you_get
                        else -> R.string.swap_request_difference
                    }
                ),
                if (difference == 0L) {
                    stringResource(R.string.swap_even)
                } else {
                    stringResource(
                        R.string.swap_request_amount,
                        compactAmount(abs(difference)),
                        egp
                    )
                }
            )
            val arrears = if (mine.hasArrears) mine.arrears else 0L
            Text(
                buildString {
                    append(
                        stringResource(R.string.swap_request_fee_note, compactAmount(unit.buyerFee))
                    )
                    if (arrears > 0) {
                        append(" ")
                        append(
                            stringResource(
                                R.string.swap_request_arrears_note,
                                compactAmount(arrears)
                            )
                        )
                    }
                },
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
        }
        val monthly = stringResource(
            R.string.swap_request_amount,
            compactAmount(unit.monthlyInstallment),
            egp
        )
        SummaryRow(
            stringResource(R.string.swap_request_new_monthly),
            if (mine.monthly > 0) {
                "$monthly ${stringResource(R.string.swap_request_vs, compactAmount(mine.monthly))}"
            } else {
                monthly
            }
        )
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    val colors = DealTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = colors.inkSoft)
        Text(
            value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = colors.ink,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@DealPreviews
@Composable
private fun SwapRequestPreview() {
    DealPreviewSurface {
        SwapRequestContent(
            form = SwapRequestForm(SwapMatch(previewUnit, 250_000, -12_000), name = "Houda"),
            mine = MyUnit(paid = 1_500_000, monthly = 55_000),
            onIntent = {}
        )
    }
}
