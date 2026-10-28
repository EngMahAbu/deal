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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.ErrorState
import com.korashigroup.deal.core.designsystem.component.LoadingIndicator
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.ui.messageRes
import com.korashigroup.deal.core.util.formatNumber
import com.korashigroup.deal.feature.offers.domain.OfferSummary

private val titleIconSize = 36.dp
private val emptyIconSize = 44.dp

/**
 * "Offers & negotiation", after the iOS sheet (IMG_1019 My offers, IMG_1020 Offers on my unit): an intro, two tabs
 * and each tab's live list. iOS shows it as a sheet with Close; here it is a full screen with the same bar, like
 * Saved. The offer card and its detail wait for their screenshots, so a card only shows the unit and the amount.
 */
@Composable
fun OffersScreen(onClose: () -> Unit, viewModel: OffersViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onIntent(OffersIntent.Refresh) }
    OffersContent(state, onClose, viewModel::onIntent)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OffersContent(
    state: OffersState,
    onClose: () -> Unit,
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
                    stringResource(R.string.menu_offers),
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
                TabToggle(state.tab, onSelect = { onIntent(OffersIntent.TabSelected(it)) }, page)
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
                    EmptyCard(state.tab, page)
                }

                else -> items(list.offers, key = { it.id }) { offer ->
                    OfferCard(offer, page.animateItem())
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
                DealIcons.CircleArrows,
                contentDescription = null,
                tint = colors.brand,
                modifier = Modifier.size(titleIconSize)
            )
            Text(
                stringResource(R.string.menu_offers),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = colors.brand
            )
        }
        Text(
            stringResource(R.string.offers_intro),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.muted
        )
    }
}

/** iOS segmented control: a sand track whose selected half is a white tile. */
@Composable
private fun TabToggle(
    selected: OffersTab,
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
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(DealRadius.xl))
                    .background(if (isSelected) colors.surface else colors.sand)
                    .selectable(isSelected, role = Role.Tab, onClick = { onSelect(tab) })
                    .padding(horizontal = DealSpacing.sm, vertical = DealSpacing.md)
            )
        }
    }
}

@Composable
private fun EmptyCard(tab: OffersTab, modifier: Modifier = Modifier) {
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
            tint = colors.ink,
            modifier = Modifier.size(emptyIconSize)
        )
        Text(
            stringResource(
                if (mine) R.string.offers_mine_empty_title else R.string.offers_received_empty_title
            ),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colors.ink,
            textAlign = TextAlign.Center
        )
        Text(
            stringResource(
                if (mine) R.string.offers_mine_empty_text else R.string.offers_received_empty_text
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.muted,
            textAlign = TextAlign.Center
        )
    }
}

/** Not tappable yet: the offer page arrives with its screenshots. */
@Composable
private fun OfferCard(offer: OfferSummary, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val agreed = offer.agreedAmount
    Column(
        modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(colors.surface)
            .border(DealSize.border, colors.line, MaterialTheme.shapes.extraLarge)
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        Text(
            offer.unitTitle.ifEmpty { offer.unitCode },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.ink
        )
        if (offer.unitTitle.isNotEmpty() && offer.unitCode.isNotEmpty()) {
            Text(offer.unitCode, style = MaterialTheme.typography.bodyMedium, color = colors.muted)
        }
        Text(
            stringResource(
                if (agreed !=
                    null
                ) {
                    R.string.offers_agreed
                } else {
                    R.string.offers_buyer_offer
                }
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.muted,
            modifier = Modifier.padding(top = DealSpacing.sm)
        )
        Text(
            stringResource(R.string.price_egp, formatNumber(agreed ?: offer.buyerOffer)),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colors.brand
        )
    }
}

@DealPreviews
@Composable
private fun OffersEmptyPreview() {
    DealPreviewSurface {
        OffersContent(
            OffersState(mine = OfferList(loading = false)),
            onClose = {},
            onIntent = {}
        )
    }
}

@DealPreviews
@Composable
private fun OffersReceivedPreview() {
    DealPreviewSurface {
        OffersContent(
            OffersState(
                tab = OffersTab.Received,
                received = OfferList(
                    loading = false,
                    offers = listOf(OfferSummary(1, "Mivida", "DL-1024", null, 4_250_000))
                )
            ),
            onClose = {},
            onIntent = {}
        )
    }
}
