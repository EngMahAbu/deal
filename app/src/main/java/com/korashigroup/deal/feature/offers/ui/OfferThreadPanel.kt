package com.korashigroup.deal.feature.offers.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealButton
import com.korashigroup.deal.core.designsystem.component.DealButtonVariant
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.ui.messageRes
import com.korashigroup.deal.core.util.formatDayTime
import com.korashigroup.deal.feature.offers.domain.OfferAction
import com.korashigroup.deal.feature.offers.domain.OfferThread

// History bubbles leave room on the other side, like a chat (the website's 85%).
private val bubbleMaxWidth = 280.dp

/** What the panel needs besides the thread: the open slider or confirmation, and the send state. */
data class OfferPanelState(
    val composing: Boolean = false,
    val pickedAmount: Long? = null,
    val confirming: OfferAction? = null,
    val sending: Boolean = false,
    val error: DataError? = null
)

/**
 * The website's `m0`: the numbers, the history, and the moves the server allows. Used inside an opened offer card,
 * and later on the unit page for the buyer's own offer.
 */
@Composable
fun OfferThreadPanel(
    thread: OfferThread,
    panel: OfferPanelState,
    onIntent: (OffersIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    Column(modifier, verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
        Facts(thread)
        History(thread)
        thread.agreedPrice?.let { agreed ->
            Text(
                if (thread.isBuyer) {
                    stringResource(
                        R.string.offers_agreed_buyer,
                        price(agreed),
                        price(thread.buyerFee)
                    )
                } else {
                    stringResource(R.string.offers_agreed_seller, price(agreed))
                },
                style = MaterialTheme.typography.bodyMedium,
                color = colors.success,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(colors.successSoft)
                    .border(DealSize.border, colors.success, MaterialTheme.shapes.medium)
                    .padding(DealSpacing.md)
            )
        }
        if (!thread.isOpen && thread.agreedPrice == null) {
            thread.closeReason?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = colors.muted)
            }
        }
        when {
            panel.confirming != null -> Confirm(thread, panel.confirming, panel.sending, onIntent)
            panel.composing -> Composer(thread, panel, onIntent)
            thread.actions.isNotEmpty() -> Actions(thread, panel.sending, onIntent)
        }
        panel.error?.let {
            Text(
                stringResource(it.messageRes()),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.danger
            )
        }
    }
}

@Composable
private fun Facts(thread: OfferThread) {
    val colors = DealTheme.colors
    Column(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(colors.paper)
            .border(DealSize.border, colors.line, MaterialTheme.shapes.medium)
            .padding(DealSpacing.md),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        FactRow(stringResource(R.string.offers_asking), price(thread.askingPrice))
        if (thread.isBuyer) FactRow(stringResource(R.string.offers_fee), price(thread.buyerFee))
        if (thread.isOpen) {
            FactRow(
                stringResource(R.string.offers_moves_left),
                if (thread.isBuyer) {
                    stringResource(
                        R.string.offers_moves_buyer,
                        thread.buyerMovesLeft.toString(),
                        thread.sellerMovesLeft.toString()
                    )
                } else {
                    stringResource(
                        R.string.offers_moves_seller,
                        thread.sellerMovesLeft.toString(),
                        thread.buyerMovesLeft.toString()
                    )
                }
            )
        }
    }
}

@Composable
private fun FactRow(label: String, value: String) {
    val colors = DealTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = colors.muted,
            modifier = Modifier.weight(1f)
        )
        Text(
            value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = colors.ink,
            textAlign = TextAlign.End
        )
    }
}

/** Own moves sit at the start in brand blue, the other side's at the end, system lines in the middle. */
@Composable
private fun History(thread: OfferThread) {
    val colors = DealTheme.colors
    val language = appLanguage()
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
        thread.moves.forEachIndexed { index, move ->
            val label = move.label(thread, first = index == 0)
            val time = move.at?.let { formatDayTime(it, language) }
            when (move.side(thread)) {
                MoveSide.System -> Text(
                    listOfNotNull(label, time).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clip(CircleShape)
                        .background(colors.line)
                        .padding(horizontal = DealSpacing.md, vertical = DealSpacing.xxs)
                )

                MoveSide.Mine -> Bubble(
                    label,
                    move.amount,
                    time,
                    mine = true,
                    Modifier.align(Alignment.Start)
                )

                MoveSide.Theirs -> Bubble(
                    label,
                    move.amount,
                    time,
                    mine = false,
                    Modifier.align(Alignment.End)
                )
            }
        }
    }
}

@Composable
private fun Bubble(label: String, amount: Long?, time: String?, mine: Boolean, modifier: Modifier) {
    val colors = DealTheme.colors
    val corner = DealRadius.xxl
    // The corner nearest the speaker's side is sharp, as in a chat.
    val shape = if (mine) {
        RoundedCornerShape(
            topStart = DealRadius.sm,
            topEnd = corner,
            bottomEnd = corner,
            bottomStart = corner
        )
    } else {
        RoundedCornerShape(
            topStart = corner,
            topEnd = DealRadius.sm,
            bottomEnd = corner,
            bottomStart = corner
        )
    }
    val content = if (mine) colors.onBrand else colors.ink
    val soft = if (mine) colors.onBrand.copy(alpha = SOFT_TEXT_ALPHA) else colors.muted
    Column(
        modifier
            .widthIn(max = bubbleMaxWidth)
            .clip(shape)
            .background(if (mine) colors.brand else colors.surface)
            .then(if (mine) Modifier else Modifier.border(DealSize.border, colors.line, shape))
            .padding(horizontal = DealSpacing.md, vertical = DealSpacing.sm)
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = soft)
        amount?.let {
            Text(
                price(it),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = content
            )
        }
        time?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = soft) }
    }
}

private const val SOFT_TEXT_ALPHA = 0.7f

/** The accept price is the other side's last number. */
private fun OfferThread.acceptPrice(): Long =
    if (isBuyer) lastSellerCounter ?: 0 else lastBuyerOffer

@Composable
private fun Actions(thread: OfferThread, sending: Boolean, onIntent: (OffersIntent) -> Unit) {
    val colors = DealTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
        if (OfferAction.ACCEPT in thread.actions) {
            DealButton(
                text = stringResource(R.string.offers_accept, price(thread.acceptPrice())),
                onClick = { onIntent(OffersIntent.ActionClicked(OfferAction.ACCEPT)) },
                enabled = !sending,
                leadingIcon = DealIcons.Check,
                modifier = Modifier.fillMaxWidth()
            )
        }
        val amountAction = thread.amountAction
        if (amountAction != null && thread.nextAmounts.isNotEmpty()) {
            val counter = amountAction == OfferAction.COUNTER
            DealButton(
                text = stringResource(
                    if (counter) R.string.offers_counter else R.string.offers_raise
                ),
                onClick = { onIntent(OffersIntent.ComposeClicked) },
                variant = DealButtonVariant.Ghost,
                enabled = !sending,
                leadingIcon = if (counter) DealIcons.Repeat else DealIcons.TrendingDown,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
            if (OfferAction.REJECT in thread.actions) {
                TextAction(
                    stringResource(R.string.offers_reject),
                    DealIcons.Close,
                    colors.danger,
                    !sending,
                    { onIntent(OffersIntent.ActionClicked(OfferAction.REJECT)) },
                    Modifier.weight(1f)
                )
            }
            if (OfferAction.WITHDRAW in thread.actions) {
                TextAction(
                    stringResource(R.string.offers_withdraw),
                    DealIcons.Undo,
                    colors.muted,
                    !sending,
                    { onIntent(OffersIntent.ActionClicked(OfferAction.WITHDRAW)) },
                    Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TextAction(
    text: String,
    icon: ImageVector,
    color: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier
) {
    TextButton(onClick = onClick, enabled = enabled, modifier = modifier) {
        Icon(
            icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(DealSize.iconSmall)
        )
        Text(
            text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = color,
            modifier = Modifier.padding(start = DealSpacing.xxs)
        )
    }
}

@Composable
private fun Composer(
    thread: OfferThread,
    panel: OfferPanelState,
    onIntent: (OffersIntent) -> Unit
) {
    val colors = DealTheme.colors
    val amount = thread.sliderAmount(panel.pickedAmount) ?: return
    val counter = thread.amountAction == OfferAction.COUNTER
    Column(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(colors.surface)
            .border(DealSize.border, colors.line, MaterialTheme.shapes.medium)
            .padding(DealSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)) {
            Text(
                stringResource(
                    if (counter) R.string.offers_counter_title else R.string.offers_raise_title
                ),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
            Text(
                stringResource(
                    if (counter) R.string.offers_counter_hint else R.string.offers_raise_hint
                ),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
        }
        OfferPriceSlider(
            values = thread.nextAmounts,
            value = amount,
            askingPrice = thread.askingPrice,
            onChange = { onIntent(OffersIntent.AmountChanged(it)) }
        )
        if (thread.isBuyer) {
            Text(
                stringResource(R.string.offers_fee_note, price(thread.buyerFee)),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
            DealButton(
                text = stringResource(R.string.offers_send, price(amount)),
                onClick = { onIntent(OffersIntent.SendAmountClicked) },
                loading = panel.sending,
                modifier = Modifier.weight(1f)
            )
            DealButton(
                text = stringResource(R.string.action_cancel),
                onClick = { onIntent(OffersIntent.CancelClicked) },
                variant = DealButtonVariant.Ghost,
                enabled = !panel.sending
            )
        }
    }
}

@Composable
private fun Confirm(
    thread: OfferThread,
    action: OfferAction,
    sending: Boolean,
    onIntent: (OffersIntent) -> Unit
) {
    val colors = DealTheme.colors
    val acceptQuestion = if (thread.isBuyer) {
        R.string.offers_confirm_accept_buyer
    } else {
        R.string.offers_confirm_accept_seller
    }
    val question = when (action) {
        OfferAction.ACCEPT -> stringResource(acceptQuestion, price(thread.acceptPrice()))
        OfferAction.REJECT -> stringResource(R.string.offers_confirm_reject)
        else -> stringResource(R.string.offers_confirm_withdraw)
    }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(colors.surface)
            .border(DealSize.border, colors.line, MaterialTheme.shapes.medium)
            .padding(DealSpacing.md),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        Text(question, style = MaterialTheme.typography.bodyMedium, color = colors.ink)
        Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
            DealButton(
                text = stringResource(R.string.offers_confirm_yes),
                onClick = { onIntent(OffersIntent.ConfirmClicked) },
                variant = if (action == OfferAction.ACCEPT) {
                    DealButtonVariant.Primary
                } else {
                    DealButtonVariant.Danger
                },
                loading = sending,
                modifier = Modifier.weight(1f)
            )
            DealButton(
                text = stringResource(R.string.offers_confirm_no),
                onClick = { onIntent(OffersIntent.CancelClicked) },
                variant = DealButtonVariant.Ghost,
                enabled = !sending
            )
        }
    }
}
