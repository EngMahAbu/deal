package com.korashigroup.deal.feature.offers.ui.unit

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealButton
import com.korashigroup.deal.core.designsystem.component.DealButtonVariant
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.ui.CollectEffects
import com.korashigroup.deal.core.ui.messageRes
import com.korashigroup.deal.feature.offers.domain.OfferThread
import com.korashigroup.deal.feature.offers.domain.UnitOffer
import com.korashigroup.deal.feature.offers.ui.OfferPriceSlider
import com.korashigroup.deal.feature.offers.ui.OfferThreadPanel
import com.korashigroup.deal.feature.offers.ui.StatusPill
import com.korashigroup.deal.feature.offers.ui.countdown
import com.korashigroup.deal.feature.offers.ui.price
import com.korashigroup.deal.feature.offers.ui.statusLabel
import java.time.Instant
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.delay

private val accentEdge = 4.dp
private val stepBadge = 28.dp
private val smallStepBadge = 24.dp

/**
 * The website's unit-page offer panel (`s5`), adapted for the phone: the owner sees how many offers are open, a
 * buyer with an offer sees its negotiation, anyone else gets "Price not right for you?" and the make-offer form.
 * The unit page shows it only on negotiable units.
 */
@Composable
fun UnitOfferPanel(
    onOpenLogin: () -> Unit,
    onOpenOffers: (offerId: Int?, received: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: UnitOfferViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            UnitOfferEffect.OpenLogin -> onOpenLogin()
            is UnitOfferEffect.OpenOffers -> onOpenOffers(effect.offerId, effect.received)
        }
    }
    var now by remember { mutableStateOf(Instant.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1.minutes)
            now = Instant.now()
        }
    }
    UnitOfferContent(state, now, viewModel::onIntent, modifier)
}

@Composable
fun UnitOfferContent(
    state: UnitOfferState,
    now: Instant,
    onIntent: (UnitOfferIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val offer = state.offer?.takeIf { it.negotiable } ?: return
    val thread = offer.thread
    when {
        offer.isOwner -> OwnerCard(offer, onIntent, modifier)

        thread != null && (thread.isOpen || !offer.canOffer) ->
            YourOfferCard(thread, state, now, onIntent, modifier)

        !offer.canOffer -> if (state.signedIn && offer.reason != null) {
            Card(modifier) {
                Text(
                    offer.reason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = DealTheme.colors.muted
                )
            }
        }

        state.formOpen -> OfferForm(offer, state, onIntent, modifier)

        else -> Teaser(onIntent, modifier)
    }
}

@Composable
private fun Card(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val colors = DealTheme.colors
    val shape = MaterialTheme.shapes.extraLarge
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(DealSize.border, colors.line, shape)
            .animateContentSize()
            .padding(DealSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md),
        content = content
    )
}

@Composable
private fun CardTitle(icon: ImageVector, text: String) {
    val colors = DealTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = colors.brand,
            modifier = Modifier.size(DealSize.iconMedium)
        )
        Text(
            text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.ink
        )
    }
}

@Composable
private fun OwnerCard(offer: UnitOffer, onIntent: (UnitOfferIntent) -> Unit, modifier: Modifier) {
    Card(modifier) {
        CardTitle(
            DealIcons.Inbox,
            if (offer.openThreadsOnUnit > 0) {
                stringResource(R.string.unit_offer_owner_open, offer.openThreadsOnUnit.toString())
            } else {
                stringResource(R.string.unit_offer_owner_none)
            }
        )
        DealButton(
            text = stringResource(R.string.unit_offer_owner_button),
            onClick = { onIntent(UnitOfferIntent.OffersOnUnitClicked) },
            variant = DealButtonVariant.Ghost,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun YourOfferCard(
    thread: OfferThread,
    state: UnitOfferState,
    now: Instant,
    onIntent: (UnitOfferIntent) -> Unit,
    modifier: Modifier
) {
    val colors = DealTheme.colors
    Card(modifier) {
        CardTitle(DealIcons.CircleArrows, stringResource(R.string.unit_offer_yours))
        val (status, tone) = thread.statusLabel()
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
        ) {
            StatusPill(status, tone)
            thread.countdown(now)?.let {
                Icon(
                    DealIcons.Clock,
                    contentDescription = null,
                    tint = colors.muted,
                    modifier = Modifier.size(DealSize.iconSmall)
                )
                Text(it, style = MaterialTheme.typography.labelMedium, color = colors.muted)
            }
        }
        OfferThreadPanel(thread, state.panel, onIntent = { onIntent(UnitOfferIntent.Panel(it)) })
        TextButton(
            onClick = { onIntent(UnitOfferIntent.AllMyOffersClicked) },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(
                stringResource(R.string.unit_offer_all_mine),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.brand,
                textDecoration = TextDecoration.Underline
            )
        }
    }
}

/** "Price not right for you?" with the accent edge on the start side, as on the website. */
@Composable
private fun Teaser(onIntent: (UnitOfferIntent) -> Unit, modifier: Modifier) {
    val colors = DealTheme.colors
    val shape = MaterialTheme.shapes.extraLarge
    Row(
        modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(shape)
            .background(colors.surface)
            .border(DealSize.border, colors.line, shape)
    ) {
        Box(
            Modifier
                .width(accentEdge)
                .fillMaxHeight()
                .background(colors.accent)
        )
        Column(
            Modifier.padding(DealSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            Text(
                stringResource(R.string.unit_offer_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = colors.ink
            )
            Text(
                stringResource(R.string.unit_offer_text),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSoft
            )
            DealButton(
                text = stringResource(R.string.unit_offer_negotiate),
                onClick = { onIntent(UnitOfferIntent.NegotiateClicked) },
                variant = DealButtonVariant.Accent,
                leadingIcon = DealIcons.CircleArrows,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                stringResource(R.string.unit_offer_private),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun OfferForm(
    offer: UnitOffer,
    state: UnitOfferState,
    onIntent: (UnitOfferIntent) -> Unit,
    modifier: Modifier
) {
    val colors = DealTheme.colors
    val amount = offer.formAmount(state.pickedAmount) ?: return
    Card(modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
        ) {
            StepNumber(1, stepBadge, filled = true)
            Text(
                stringResource(R.string.unit_offer_how_much),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = colors.ink
            )
        }
        OfferPriceSlider(
            values = offer.offerAmounts,
            value = amount,
            askingPrice = offer.askingPrice,
            onChange = { onIntent(UnitOfferIntent.AmountChanged(it)) }
        )
        Summary(offer.askingPrice, amount)
        listOf(R.string.unit_offer_step_1, R.string.unit_offer_step_2, R.string.unit_offer_step_3)
            .forEachIndexed { index, step ->
                Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
                    StepNumber(index + 1, smallStepBadge, filled = false)
                    Text(
                        stringResource(step),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSoft
                    )
                }
            }
        Text(
            stringResource(R.string.unit_offer_rules, percent(offer.buyerFeePercent)),
            style = MaterialTheme.typography.bodySmall,
            color = colors.muted
        )
        // Stacked, not side by side: "Send 1,052,500 EGP" did not fit next to Cancel on a 720px phone.
        DealButton(
            text = stringResource(R.string.unit_offer_send, price(amount)),
            onClick = { onIntent(UnitOfferIntent.SendClicked) },
            loading = state.sending,
            modifier = Modifier.fillMaxWidth()
        )
        DealButton(
            text = stringResource(R.string.action_cancel),
            onClick = { onIntent(UnitOfferIntent.CancelClicked) },
            variant = DealButtonVariant.Ghost,
            enabled = !state.sending,
            modifier = Modifier.fillMaxWidth()
        )
        state.error?.let {
            Text(
                stringResource(it.messageRes()),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.danger
            )
        }
    }
}

/** "Your offer to the owner": asking struck through, the offer, and what the buyer saves. */
@Composable
private fun Summary(askingPrice: Long, amount: Long) {
    val colors = DealTheme.colors
    val shape = MaterialTheme.shapes.medium
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.paper)
            .border(DealSize.border, colors.line, shape)
    ) {
        Text(
            stringResource(R.string.unit_offer_summary),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = colors.ink,
            modifier = Modifier.padding(DealSpacing.md)
        )
        HorizontalDivider(color = colors.line)
        SummaryRow(stringResource(R.string.unit_offer_asking)) {
            Text(
                price(askingPrice),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = colors.muted,
                textDecoration = TextDecoration.LineThrough
            )
        }
        HorizontalDivider(color = colors.line)
        SummaryRow(stringResource(R.string.unit_offer_your_offer)) {
            Text(
                price(amount),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = colors.brandInk
            )
        }
        HorizontalDivider(color = colors.line)
        SummaryRow(
            stringResource(R.string.unit_offer_save),
            labelColor = colors.success,
            modifier = Modifier.background(colors.successSoft)
        ) {
            Text(
                price((askingPrice - amount).coerceAtLeast(0)),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = colors.success
            )
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    modifier: Modifier = Modifier,
    labelColor: Color = DealTheme.colors.ink,
    value: @Composable () -> Unit
) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(DealSpacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = labelColor,
            modifier = Modifier.weight(1f)
        )
        value()
    }
}

@Composable
private fun StepNumber(number: Int, size: Dp, filled: Boolean) {
    val colors = DealTheme.colors
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(if (filled) colors.brand else colors.brandSoft),
        contentAlignment = Alignment.Center
    ) {
        Text(
            number.toString(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (filled) colors.onBrand else colors.brand
        )
    }
}

// "1.25", not "1.250" or a locale's comma: the website prints the server's number as is.
private fun percent(value: Double): String =
    value.toBigDecimal().stripTrailingZeros().toPlainString()

private val previewOffer = UnitOffer(
    negotiable = true,
    isOwner = false,
    canOffer = true,
    reason = null,
    askingPrice = 2_400_000,
    floorPrice = 1_800_000,
    maxOffer = 2_390_000,
    step = 10_000,
    buyerFeePercent = 1.25,
    openThreadsOnUnit = 1,
    thread = null
)

@DealPreviews
@Composable
private fun UnitOfferTeaserPreview() {
    DealPreviewSurface {
        UnitOfferContent(UnitOfferState(offer = previewOffer), Instant.EPOCH, onIntent = {})
    }
}

@DealPreviews
@Composable
private fun UnitOfferFormPreview() {
    DealPreviewSurface {
        UnitOfferContent(
            UnitOfferState(
                offer = previewOffer,
                signedIn = true,
                formOpen = true,
                pickedAmount = 2_200_000
            ),
            Instant.EPOCH,
            onIntent = {}
        )
    }
}

@DealPreviews
@Composable
private fun UnitOfferOwnerPreview() {
    DealPreviewSurface {
        UnitOfferContent(
            UnitOfferState(offer = previewOffer.copy(isOwner = true, canOffer = false)),
            Instant.EPOCH,
            onIntent = {}
        )
    }
}
