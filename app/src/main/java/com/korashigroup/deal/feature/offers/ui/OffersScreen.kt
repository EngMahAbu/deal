package com.korashigroup.deal.feature.offers.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealButton
import com.korashigroup.deal.core.designsystem.component.DealButtonVariant
import com.korashigroup.deal.core.designsystem.component.ErrorState
import com.korashigroup.deal.core.designsystem.component.LoadingIndicator
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.ui.CollectEffects
import com.korashigroup.deal.core.ui.messageRes
import com.korashigroup.deal.feature.offers.domain.OfferAction
import com.korashigroup.deal.feature.offers.domain.OfferActor
import com.korashigroup.deal.feature.offers.domain.OfferMove
import com.korashigroup.deal.feature.offers.domain.OfferMoveType
import com.korashigroup.deal.feature.offers.domain.OfferStatus
import com.korashigroup.deal.feature.offers.domain.OfferThread
import java.time.Instant
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.delay

private val titleIconSize = 36.dp
private val emptyIconSize = 44.dp

/**
 * "Offers & negotiation", after the iOS sheet (IMG_1019 My offers, IMG_1020 Offers on my unit): an intro, two tabs
 * and each tab's live list. iOS shows it as a sheet with Close; here it is a full screen with the same bar, like
 * Saved. The cards and the negotiation inside them follow the website's Offers page (owner, 2026-10-29).
 */
@Composable
fun OffersScreen(
    onClose: () -> Unit,
    onOpenUnit: (String) -> Unit,
    onOpenBuy: () -> Unit = {},
    viewModel: OffersViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var now by remember { mutableStateOf(Instant.now()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onIntent(OffersIntent.Refresh) }
    // No realtime channel: while the page is in front, the clock and the lists refresh every minute.
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                now = Instant.now()
                delay(POLL_INTERVAL)
                viewModel.onIntent(OffersIntent.Refresh)
            }
        }
    }
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is OffersEffect.OpenUnit -> onOpenUnit(effect.unitId)
        }
    }
    OffersContent(state, now, onClose, onOpenBuy, viewModel::onIntent)
}

private val POLL_INTERVAL = 1.minutes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OffersContent(
    state: OffersState,
    now: Instant,
    onClose: () -> Unit,
    onOpenBuy: () -> Unit,
    onIntent: (OffersIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val page = Modifier.padding(horizontal = DealSpacing.pageHorizontal)
    Column(
        modifier
            .fillMaxSize()
            .background(colors.paper)
    ) {
        CenterAlignedTopAppBar(
            title = {
                Text(
                    stringResource(R.string.account_offers_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            navigationIcon = {
                TextButton(onClick = onClose) {
                    Text(
                        stringResource(R.string.action_close),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.brand
                    )
                }
            },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = colors.paper,
                titleContentColor = colors.ink
            )
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = DealSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.xl)
        ) {
            item(key = "header") { Header(page) }
            item(key = "tabs") {
                TabToggle(
                    selected = state.tab,
                    badges = mapOf(
                        OffersTab.Mine to state.mine.yourTurnCount,
                        OffersTab.Received to state.received.yourTurnCount
                    ),
                    onSelect = { onIntent(OffersIntent.TabSelected(it)) },
                    modifier = page
                )
            }
            val list = state.current
            when {
                list.loading -> item(key = "loading") {
                    LoadingIndicator(page.padding(vertical = DealSpacing.giant))
                }

                list.error != null -> item(key = "error") {
                    ErrorState(
                        message = stringResource(list.error.messageRes()),
                        onRetry = { onIntent(OffersIntent.Retry) },
                        modifier = page
                    )
                }

                list.offers.isEmpty() -> item(key = "empty-${state.tab}") {
                    EmptyCard(state.tab, onOpenBuy, page)
                }

                else -> items(list.offers, key = { it.id }) { offer ->
                    val expanded = offer.id == state.expandedId
                    OfferCard(
                        thread = offer,
                        received = state.tab == OffersTab.Received,
                        expanded = expanded,
                        panel = if (expanded) state.panel else OfferPanelState(),
                        now = now,
                        onIntent = onIntent,
                        modifier = page.animateItem()
                    )
                }
            }
        }
    }
}

@Composable
private fun Header(modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Column(modifier, verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            Icon(
                DealIcons.Handshake,
                contentDescription = null,
                tint = colors.brand,
                modifier = Modifier.size(28.dp)
            )
            Text(
                stringResource(R.string.account_offers_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = colors.ink
            )
        }
        Text(
            stringResource(R.string.offers_intro),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.muted
        )
    }
}

/** iOS segmented control: a sand track whose selected half is a white tile. */
@Composable
private fun TabToggle(
    selected: OffersTab,
    badges: Map<OffersTab, Int>,
    onSelect: (OffersTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxl))
            .background(colors.sand)
            .padding(DealSpacing.xs)
            .selectableGroup()
    ) {
        OffersTab.entries.forEach { tab ->
            val isSelected = tab == selected
            val badge = badges[tab] ?: 0
            Row(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(DealRadius.xl))
                    .background(if (isSelected) colors.surface else colors.sand)
                    .selectable(isSelected, role = Role.Tab, onClick = { onSelect(tab) })
                    .padding(horizontal = DealSpacing.sm, vertical = DealSpacing.md),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(
                        if (tab ==
                            OffersTab.Mine
                        ) {
                            R.string.offers_tab_mine
                        } else {
                            R.string.offers_tab_received
                        }
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) colors.ink else colors.muted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.weight(1f, fill = false)
                )
                // Offers waiting on the user, the website's orange count.
                if (badge > 0) {
                    Text(
                        badge.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onBrand,
                        modifier = Modifier
                            .padding(start = DealSpacing.xs)
                            .clip(CircleShape)
                            .background(colors.accent)
                            .padding(horizontal = DealSpacing.xs)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyCard(tab: OffersTab, onOpenBuy: () -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val mine = tab == OffersTab.Mine
    Column(
        modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(colors.surface)
            .border(DealSize.border, colors.line, MaterialTheme.shapes.extraLarge)
            .padding(horizontal = DealSpacing.xxl, vertical = DealSpacing.xxxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Icon(
            DealIcons.Inbox,
            contentDescription = null,
            tint = colors.muted,
            modifier = Modifier.size(emptyIconSize)
        )
        Text(
            stringResource(
                if (mine) R.string.offers_mine_empty_title else R.string.offers_received_empty_title
            ),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.ink,
            textAlign = TextAlign.Center
        )
        Text(
            stringResource(
                if (mine) R.string.offers_mine_empty_text else R.string.offers_received_empty_text
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.muted,
            textAlign = TextAlign.Center
        )
        if (mine) {
            DealButton(
                text = stringResource(R.string.offers_browse_units),
                onClick = onOpenBuy,
                variant = DealButtonVariant.Primary
            )
        }
    }
}
