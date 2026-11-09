package com.korashigroup.deal.feature.sell.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealTextField
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.CancellationEstimate
import com.korashigroup.deal.core.ui.AmountTransformation
import com.korashigroup.deal.core.ui.compactAmount
import com.korashigroup.deal.core.util.formatNumber
import com.korashigroup.deal.feature.sell.domain.InstallmentFrequency
import com.korashigroup.deal.feature.sell.domain.SellPayout

// The website's sample amounts in the empty fields.
private const val EXAMPLE_CONTRACT = 5_000_000L
private const val EXAMPLE_PAID = 1_500_000L
private const val EXAMPLE_INSTALLMENT = 125_000L
private const val EXAMPLE_FINES = 80_000L
private const val EXAMPLE_MARKET = 9_000_000L
private const val EXAMPLE_DISCOUNT = 100_000L

// The website warns when the amount paid is under 1% of the contract price: probably a typo.
private const val SMALL_PAID_SHARE = 0.01

/** The colours a toggle card takes when on: navy by default, red for arrears, orange for the discount. */
private enum class ToggleTone { Brand, Danger, Accent }

/**
 * Step 3, "The money" (iOS IMG_1101–1110): contract price and amount paid, arrears, the developer's price today,
 * then the optional ways to sell faster (discount, offers, swap).
 */
@Composable
internal fun MoneyStep(state: SellState, onIntent: (SellIntent) -> Unit) {
    val money = state.money
    val contract = money.contractPrice ?: 0
    val paid = money.paid ?: 0
    val paidLooksSmall = contract > 0 && paid > 0 && paid < contract * SMALL_PAID_SHARE
    Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xl)) {
        AmountField(
            field = SellAmount.ContractPrice,
            label = stringResource(R.string.sell_contract_price),
            example = EXAMPLE_CONTRACT,
            state = state,
            onIntent = onIntent
        )
        AmountField(
            field = SellAmount.Paid,
            label = stringResource(R.string.sell_paid),
            example = EXAMPLE_PAID,
            state = state,
            onIntent = onIntent,
            hint = stringResource(
                if (paidLooksSmall) R.string.sell_paid_small else R.string.sell_paid_hint
            ),
            hintIsWarning = paidLooksSmall
        )
        money.remaining?.let { InstallmentFields(it, state, onIntent) }
        ToggleCard(
            toggle = SellToggle.Fines,
            title = stringResource(R.string.sell_fines_title),
            text = stringResource(R.string.sell_fines_text),
            tone = ToggleTone.Danger,
            money = money,
            onIntent = onIntent
        ) {
            AmountField(
                field = SellAmount.Fines,
                label = stringResource(R.string.sell_fines_amount),
                example = EXAMPLE_FINES,
                state = state,
                onIntent = onIntent,
                required = false
            )
        }
        AmountField(
            field = SellAmount.MarketPrice,
            label = stringResource(R.string.sell_market_price),
            example = EXAMPLE_MARKET,
            state = state,
            onIntent = onIntent,
            required = false,
            hint = stringResource(R.string.sell_market_price_hint)
        )
        FasterTitle()
        ToggleCard(
            toggle = SellToggle.Discount,
            title = stringResource(R.string.sell_discount_title),
            text = stringResource(R.string.sell_discount_text),
            tone = ToggleTone.Accent,
            money = money,
            onIntent = onIntent
        ) {
            AmountField(
                field = SellAmount.Discount,
                label = stringResource(R.string.sell_discount_amount),
                example = EXAMPLE_DISCOUNT,
                state = state,
                onIntent = onIntent
            )
        }
        ToggleCard(
            toggle = SellToggle.Negotiable,
            title = stringResource(R.string.sell_negotiable_title),
            text = stringResource(R.string.sell_negotiable_text),
            tone = ToggleTone.Brand,
            money = money,
            onIntent = onIntent
        )
        ToggleCard(
            toggle = SellToggle.Swap,
            title = stringResource(R.string.sell_swap_title),
            text = stringResource(R.string.sell_swap_text),
            tone = ToggleTone.Brand,
            money = money,
            onIntent = onIntent
        ) {
            Column {
                FieldLabel(stringResource(R.string.sell_swap_target), required = false)
                DealTextField(
                    value = money.swapTarget,
                    onValueChange = { onIntent(SellIntent.SwapTargetChanged(it)) },
                    placeholder = stringResource(R.string.sell_swap_target_placeholder)
                )
                Hint(stringResource(R.string.sell_swap_target_hint), warning = false)
            }
        }
    }
}

/**
 * While part of the price is still owed (as on the website): what is left, the installment type and amount, and
 * how many installments are left (left ÷ one installment). The two worked-out values are read-only.
 */
@Composable
private fun InstallmentFields(remaining: Long, state: SellState, onIntent: (SellIntent) -> Unit) {
    val money = state.money
    val frequencies = InstallmentFrequency.entries.map { it to stringResource(it.label) }
    Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xl)) {
        ReadOnlyField(
            label = stringResource(R.string.sell_remaining),
            value = formatNumber(remaining),
            suffix = stringResource(R.string.sell_egp),
            hint = stringResource(R.string.sell_remaining_hint)
        )
        MenuPicker(
            label = stringResource(R.string.sell_installment_type),
            value = money.installmentFrequency?.let { stringResource(it.label) },
            placeholder = stringResource(R.string.sell_installment_type_choose),
            items = frequencies,
            itemLabel = { it.second },
            onSelect = { onIntent(SellIntent.InstallmentFrequencySelected(it.first)) },
            isError = SellMissing.InstallmentType in state.missing
        )
        AmountField(
            field = SellAmount.Installment,
            label = stringResource(R.string.sell_installment_amount),
            example = EXAMPLE_INSTALLMENT,
            state = state,
            onIntent = onIntent
        )
        ReadOnlyField(
            label = stringResource(R.string.sell_installments_left),
            value = money.installmentsLeft?.let { formatNumber(it.toLong()) }
                ?: stringResource(R.string.sell_installments_left_empty),
            hint = stringResource(R.string.sell_installments_left_hint)
        )
    }
}

/** A worked-out value in the website's sand-coloured, non-editable field. */
@Composable
private fun ReadOnlyField(label: String, value: String, hint: String, suffix: String? = null) {
    val colors = DealTheme.colors
    Column {
        FieldLabel(label, required = false)
        Row(
            Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = DealSize.fieldHeight)
                .clip(MaterialTheme.shapes.medium)
                .background(colors.sandSoft)
                .border(
                    BorderStroke(DealSize.border, colors.fieldBorder),
                    MaterialTheme.shapes.medium
                )
                .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.ink,
                modifier = Modifier.weight(1f)
            )
            if (suffix != null) {
                Text(suffix, style = MaterialTheme.typography.bodyMedium, color = colors.muted)
            }
        }
        Hint(hint, warning = false)
    }
}

private val InstallmentFrequency.label: Int
    @StringRes get() = when (this) {
        InstallmentFrequency.Monthly -> R.string.sell_installment_monthly
        InstallmentFrequency.Quarterly -> R.string.sell_installment_quarterly
        InstallmentFrequency.SemiAnnual -> R.string.sell_installment_semi_annual
        InstallmentFrequency.Annual -> R.string.sell_installment_annual
    }

/** An EGP amount: digits only, shown with commas, the currency at the end and "e.g. 1,500,000" while empty. */
@Composable
private fun AmountField(
    field: SellAmount,
    label: String,
    example: Long,
    state: SellState,
    onIntent: (SellIntent) -> Unit,
    required: Boolean = true,
    hint: String? = null,
    hintIsWarning: Boolean = false
) {
    val missing = when (field) {
        SellAmount.ContractPrice -> SellMissing.ContractPrice in state.missing

        SellAmount.Installment -> SellMissing.InstallmentAmount in state.missing

        SellAmount.Paid ->
            SellMissing.Paid in state.missing ||
                SellMissing.PaidOverContract in state.missing

        SellAmount.Discount ->
            SellMissing.DiscountAmount in state.missing ||
                SellMissing.DiscountOverPaid in state.missing

        else -> false
    }
    Column {
        FieldLabel(label, required)
        DealTextField(
            value = state.money.amount(field)?.toString().orEmpty(),
            onValueChange = { onIntent(SellIntent.AmountChanged(field, it)) },
            placeholder = stringResource(R.string.sell_example, formatNumber(example)),
            isError = missing,
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done,
            suffix = stringResource(R.string.sell_egp),
            visualTransformation = AmountTransformation
        )
        if (hint != null) Hint(hint, warning = hintIsWarning)
    }
}

@Composable
private fun FieldLabel(text: String, required: Boolean) {
    if (required) {
        RequiredLabel(text)
    } else {
        Text(
            text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = DealTheme.colors.ink,
            modifier = Modifier.padding(bottom = DealSpacing.sm)
        )
    }
}

@Composable
private fun Hint(text: String, warning: Boolean) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = if (warning) DealTheme.colors.warning else DealTheme.colors.muted,
        modifier = Modifier.padding(top = DealSpacing.xs)
    )
}

/** "Want to sell faster? (optional)". */
@Composable
private fun FasterTitle() {
    val colors = DealTheme.colors
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = colors.ink)) {
                append(stringResource(R.string.sell_faster_title))
            }
            append(" ")
            withStyle(SpanStyle(fontWeight = FontWeight.Normal, color = colors.muted)) {
                append(stringResource(R.string.sell_optional))
            }
        },
        style = MaterialTheme.typography.titleMedium
    )
}

/** A bordered card with a title, a line of help and a switch; on, it tints and shows [content] under the text. */
@Composable
private fun ToggleCard(
    toggle: SellToggle,
    title: String,
    text: String,
    tone: ToggleTone,
    money: SellMoneyAnswers,
    onIntent: (SellIntent) -> Unit,
    content: (@Composable () -> Unit)? = null
) {
    val colors = DealTheme.colors
    val on = money.isOn(toggle)
    val (soft, strong) = when (tone) {
        ToggleTone.Brand -> colors.brandSoft to colors.brand
        ToggleTone.Danger -> colors.dangerSoft to colors.danger
        ToggleTone.Accent -> colors.accentSoft to colors.accent
    }
    val shape = RoundedCornerShape(DealRadius.xxl)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (on) soft else colors.surface)
            .border(
                BorderStroke(
                    DealSize.border,
                    if (on) strong.copy(alpha = ON_BORDER_ALPHA) else colors.line
                ),
                shape
            )
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        Row(
            Modifier.toggleable(
                value = on,
                role = Role.Switch,
                onValueChange = { onIntent(SellIntent.Toggled(toggle, it)) }
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.ink
                )
                Text(text, style = MaterialTheme.typography.bodyLarge, color = colors.inkSoft)
            }
            Switch(
                checked = on,
                onCheckedChange = null,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = colors.onBrand,
                    checkedTrackColor = strong,
                    checkedBorderColor = strong,
                    uncheckedThumbColor = colors.onBrand,
                    uncheckedTrackColor = colors.line,
                    uncheckedBorderColor = colors.line
                )
            )
        }
        if (on && content != null) content()
    }
}

private const val ON_BORDER_ALPHA = 0.3f

/**
 * "What you'll get back": the payout once the contract price and amount paid are in (website rules), with what
 * cancelling with the developer could cost; until then the prompt to fill them in.
 */
@Composable
internal fun GetBackContent(payout: SellPayout?) {
    val colors = DealTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
        Text(
            stringResource(R.string.sell_get_back_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.ink
        )
        if (payout == null) {
            Text(
                stringResource(R.string.sell_get_back_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.muted
            )
            return@Column
        }
        Text(
            compactAmount(payout.net),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = colors.ink
        )
        val details = buildList {
            add(stringResource(R.string.sell_egp))
            add(stringResource(R.string.sell_get_back_no_fee))
            if (payout.discount > 0) {
                add(
                    stringResource(
                        R.string.sell_get_back_after_discount,
                        compactAmount(payout.discount)
                    )
                )
            }
            if (payout.fines > 0) {
                add(stringResource(R.string.sell_get_back_after_fines, compactAmount(payout.fines)))
            }
        }
        Text(
            details.joinToString(stringResource(R.string.sell_get_back_separator)),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.muted
        )
        CancellationBox(payout.cancellation)
    }
}

@Composable
private fun CancellationBox(estimate: CancellationEstimate) {
    val colors = DealTheme.colors
    val paid = estimate.paid
    val headline = when {
        estimate.lossLow >= paid -> stringResource(R.string.sell_cancel_all, compactAmount(paid))

        estimate.lossHigh >= paid -> stringResource(
            R.string.sell_cancel_from_all,
            compactAmount(estimate.lossLow)
        )

        else -> stringResource(
            R.string.sell_cancel_range,
            compactAmount(estimate.lossLow),
            compactAmount(estimate.lossHigh)
        )
    }
    // The penalty itself, before it is capped at what was paid.
    val note = if (estimate.lossHigh >= paid) {
        stringResource(
            R.string.sell_cancel_note_over,
            compactAmount(Math.round(estimate.contract * CANCEL_LOW)),
            compactAmount(Math.round(estimate.contract * CANCEL_HIGH))
        )
    } else {
        stringResource(R.string.sell_cancel_note)
    }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = DealSpacing.sm)
            .clip(RoundedCornerShape(DealRadius.xl))
            .background(colors.dangerSoft)
            .padding(DealSpacing.lg),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            DealIcons.TrendingDown,
            contentDescription = null,
            tint = colors.danger,
            modifier = Modifier.size(DealSize.iconMedium)
        )
        Column(Modifier.weight(1f)) {
            Text(
                boldInColor(headline, colors.danger),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSoft
            )
            Text(note, style = MaterialTheme.typography.bodySmall, color = colors.muted)
        }
    }
}

// The website's cancellation penalty range (its `fc` and `qg`), as a share of the contract price.
private const val CANCEL_LOW = 0.10
private const val CANCEL_HIGH = 0.15

/** Turns the `<b>` parts of a translated sentence bold and [color], as the website marks the amounts. */
private fun boldInColor(html: String, color: Color): AnnotatedString {
    val parsed = AnnotatedString.fromHtml(html)
    return buildAnnotatedString {
        append(parsed)
        parsed.spanStyles.forEach { span ->
            if (span.item.fontWeight == FontWeight.Bold) {
                addStyle(SpanStyle(color = color), span.start, span.end)
            }
        }
    }
}

@DealPreviews
@Composable
private fun MoneyStepPreview() {
    DealPreviewSurface {
        MoneyStep(
            SellState(
                step = SellStep.Money,
                money = SellMoneyAnswers(
                    contractPrice = 2_000_000,
                    paid = 1_500_000,
                    hasFines = true,
                    discount = true,
                    discountAmount = 100_000
                )
            ),
            onIntent = {}
        )
    }
}

@DealPreviews
@Composable
private fun GetBackPreview() {
    DealPreviewSurface {
        GetBackContent(
            SellPayout.of(
                contract = 2_000_000,
                paid = 1_500_000,
                discount = 100_000,
                fines = 80_000
            )
        )
    }
}
