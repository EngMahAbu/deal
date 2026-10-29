package com.korashigroup.deal.feature.offers.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.feature.offers.domain.OfferThread
import java.time.Instant

private val thumbSize = 64.dp
private val turnRing = 2.dp

/**
 * One offer, after the website's Offers page: unit photo, title, code (and the buyer on Received), status and time
 * left, and the price. Tapping opens the negotiation inside the card, as on the website.
 */
@Composable
fun OfferCard(
    thread: OfferThread,
    received: Boolean,
    expanded: Boolean,
    panel: OfferPanelState,
    now: Instant,
    onIntent: (OffersIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val shape = MaterialTheme.shapes.extraLarge
    // Offers waiting on the user carry an accent ring, like the website's highlight.
    val ring = if (thread.isYourTurn) turnRing else DealSize.border
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(ring, if (thread.isYourTurn) colors.accentLight else colors.line, shape)
            .animateContentSize()
    ) {
        Header(thread, received, now, expanded, onIntent)
        if (expanded) {
            HorizontalDivider(color = colors.line)
            Column(Modifier.padding(DealSpacing.md)) {
                OfferThreadPanel(thread, panel, onIntent = { onIntent(OffersIntent.Panel(it)) })
                TextButton(
                    onClick = { onIntent(OffersIntent.OpenUnitClicked(thread.unitId)) },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        stringResource(R.string.offers_open_unit),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.brand,
                        textDecoration = TextDecoration.Underline
                    )
                }
            }
        }
    }
}

@Composable
private fun Header(
    thread: OfferThread,
    received: Boolean,
    now: Instant,
    expanded: Boolean,
    onIntent: (OffersIntent) -> Unit
) {
    val colors = DealTheme.colors
    val (status, tone) = thread.statusLabel()
    val countdown = thread.countdown(now)
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClickLabel = null) {
                onIntent(OffersIntent.OfferClicked(thread.id))
            }
            .padding(DealSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Thumb(thread.unitImage)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs)) {
            Text(
                thread.unitTitle.ifEmpty { thread.unitCode },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val code = listOfNotNull(
                thread.unitCode.takeIf { it.isNotEmpty() },
                thread.buyerName().takeIf { received && it.isNotEmpty() }
            ).joinToString(" · ")
            if (code.isNotEmpty()) {
                Text(code, style = MaterialTheme.typography.bodySmall, color = colors.muted)
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(status, tone)
                countdown?.let {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DealSpacing.xxs)
                    ) {
                        Icon(
                            DealIcons.Clock,
                            contentDescription = null,
                            tint = colors.muted,
                            modifier = Modifier.size(DealSize.iconSmall)
                        )
                        Text(it, style = MaterialTheme.typography.labelMedium, color = colors.muted)
                    }
                }
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                price(thread.shownPrice),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
            Icon(
                if (expanded) DealIcons.ChevronUp else DealIcons.ChevronDown,
                contentDescription = null,
                tint = colors.muted,
                modifier = Modifier.size(DealSize.iconMedium)
            )
        }
    }
}

@Composable
private fun Thumb(url: String?) {
    val colors = DealTheme.colors
    val shape = MaterialTheme.shapes.large
    if (url == null) {
        Box(
            Modifier
                .size(thumbSize)
                .clip(shape)
                .background(colors.brandSoft)
        )
    } else {
        AsyncImage(
            model = url,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(thumbSize)
                .clip(shape)
                .background(colors.brandSoft)
        )
    }
}
