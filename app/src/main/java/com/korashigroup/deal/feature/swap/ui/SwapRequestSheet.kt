package com.korashigroup.deal.feature.swap.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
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
import com.korashigroup.deal.core.model.BUYER_FEE_PERCENT
import com.korashigroup.deal.core.model.buyerFee
import com.korashigroup.deal.core.model.monthlyInstallment
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.ui.compactAmount
import com.korashigroup.deal.core.ui.messageRes
import com.korashigroup.deal.core.ui.unit.previewUnit
import com.korashigroup.deal.feature.swap.domain.MyUnit
import com.korashigroup.deal.feature.swap.domain.SwapMatch
import kotlin.math.roundToLong

/**
 * "Request the swap", as the website's swap dialog (its JS `m5`): the new unit, "Difference: set after valuing both
 * units", the new monthly, both sides' fee, then name, mobile and Send.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SwapRequestSheetHost(state: SwapState, onIntent: (SwapIntent) -> Unit) {
    val form = state.request ?: return
    ModalBottomSheet(
        onDismissRequest = { onIntent(SwapIntent.RequestDismissed) },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DealTheme.colors.surface,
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
            .padding(DealSpacing.xxl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        TitleRow(onClose = { onIntent(SwapIntent.RequestDismissed) })
        Summary(form.match, mine)
        FeeBox(form.match, mine)
        Column(
            Modifier.padding(top = DealSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
        ) {
            DealTextField(
                value = form.name,
                onValueChange = { onIntent(SwapIntent.NameChanged(it)) },
                label = stringResource(R.string.swap_request_name),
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
        }
        DealButton(
            text = stringResource(
                if (form.isSending) R.string.swap_request_sending else R.string.swap_request_send
            ),
            onClick = { onIntent(SwapIntent.SendClicked) },
            enabled = !form.isSending,
            leadingIcon = DealIcons.Repeat,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = DealSpacing.sm)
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
            color = colors.muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private const val MOBILE_PLACEHOLDER = "01xxxxxxxxx"

@Composable
private fun TitleRow(onClose: () -> Unit) {
    val colors = DealTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(R.string.swap_request_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colors.ink,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onClose) {
            Icon(
                DealIcons.Close,
                contentDescription = stringResource(R.string.action_close),
                tint = colors.ink,
                modifier = Modifier.size(DealSize.iconMedium)
            )
        }
    }
}

/** New unit, the difference (set later, as on the website) and the new monthly against the current one. */
@Composable
private fun Summary(match: SwapMatch, mine: MyUnit) {
    val colors = DealTheme.colors
    val unit = match.unit
    val egp = stringResource(R.string.currency_egp)
    val shape = RoundedCornerShape(DealRadius.xl)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.paper)
            .padding(DealSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        SummaryRow(
            stringResource(R.string.swap_request_new_unit),
            unit.compound.get(appLanguage())
        )
        SummaryRow(
            stringResource(R.string.swap_request_difference),
            stringResource(R.string.swap_request_difference_later)
        )
        val monthly = stringResource(
            R.string.swap_request_amount,
            compactAmount(unit.monthlyInstallment),
            egp
        )
        SummaryRow(
            stringResource(R.string.swap_request_new_monthly),
            monthly,
            note = if (mine.monthly > 0) {
                stringResource(R.string.swap_request_vs, compactAmount(mine.monthly))
            } else {
                null
            }
        )
    }
}

/** Both sides pay the fee on the unit they receive: the user's on the new unit, the owner's on the user's unit. */
@Composable
private fun FeeBox(match: SwapMatch, mine: MyUnit) {
    val colors = DealTheme.colors
    val percent = BUYER_FEE_PERCENT.toString()
    val egp = stringResource(R.string.currency_egp)
    val shape = RoundedCornerShape(DealRadius.xl)
    val yours =
        stringResource(R.string.swap_request_amount, compactAmount(match.unit.buyerFee), egp)
    val otherFee = (mine.price * BUYER_FEE_PERCENT / 100).roundToLong()
    val theirs = if (otherFee > 0) {
        stringResource(R.string.swap_request_amount, compactAmount(otherFee), egp)
    } else {
        stringResource(R.string.swap_request_fee_other_unknown, percent)
    }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.brandSoft)
            .border(BorderStroke(DealSize.border, colors.brand.copy(alpha = 0.25f)), shape)
            .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.md),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs)
    ) {
        Text(
            stringResource(R.string.swap_request_fee_title, percent),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = colors.brandInk
        )
        Text(
            stringResource(R.string.swap_request_fee_split, yours, theirs),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.brandInk
        )
        Text(
            stringResource(R.string.swap_request_fee_cheque),
            style = MaterialTheme.typography.bodySmall,
            color = colors.brandInk
        )
    }
}

@Composable
private fun SummaryRow(label: String, value: String, note: String? = null) {
    val colors = DealTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = colors.muted)
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = colors.ink)) {
                    append(value)
                }
                if (note != null) {
                    withStyle(SpanStyle(color = colors.muted)) { append(" $note") }
                }
            },
            style = MaterialTheme.typography.bodyMedium,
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
            mine = MyUnit(paid = 1_500_000, monthly = 55_000, price = 4_000_000),
            onIntent = {}
        )
    }
}
