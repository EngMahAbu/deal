package com.korashigroup.deal.feature.comparisons.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.EmptyState
import com.korashigroup.deal.core.designsystem.component.ErrorState
import com.korashigroup.deal.core.designsystem.component.LoadingIndicator
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.ui.CollectEffects
import com.korashigroup.deal.core.ui.messageRes
import com.korashigroup.deal.core.ui.unit.previewUnit
import com.korashigroup.deal.core.ui.unit.previewUnitPlain
import com.korashigroup.deal.feature.comparisons.domain.MarketComparison

/**
 * "Market comparisons", synced with the live website:
 * Header with Sparkles icon, title, subtitle and "Open in My Compare ->" button.
 * 6 preset chips with emojis.
 * Selected comparison summary card with tag and orange "Customize" button.
 * Horizontal comparison table with pinned specifications column and scrollable unit columns.
 * Bottom "Browse and pick units to compare" CTA.
 */
@Composable
fun ComparisonsScreen(
    onClose: () -> Unit,
    onOpenUnit: (String) -> Unit,
    onOpenBuy: () -> Unit,
    onOpenCompare: () -> Unit,
    viewModel: ComparisonsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is ComparisonsEffect.OpenUnit -> onOpenUnit(effect.unitId)
            ComparisonsEffect.OpenCompare -> onOpenCompare()
            ComparisonsEffect.OpenBuy -> onOpenBuy()
        }
    }
    ComparisonsContent(state, onClose, viewModel::onIntent)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComparisonsContent(
    state: ComparisonsState,
    onClose: () -> Unit,
    onIntent: (ComparisonsIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val page = Modifier.padding(horizontal = DealSpacing.pageHorizontal)
    val rows = comparisonRows()
    val sideScroll = PaddingValues(horizontal = DealSpacing.pageHorizontal)

    Column(
        modifier
            .fillMaxSize()
            .background(colors.paper)
    ) {
        CenterAlignedTopAppBar(
            title = {
                Text(
                    stringResource(R.string.account_tile_comparisons),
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
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = colors.paper,
                titleContentColor = colors.ink
            )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = DealSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
        ) {
            item(key = "header") {
                ComparisonsHeader(
                    onOpenMyCompare = { onIntent(ComparisonsIntent.OpenInMyCompare) },
                    modifier = page
                )
            }

            item(key = "chips") {
                LazyRow(
                    contentPadding = sideScroll,
                    horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
                ) {
                    items(MarketComparison.entries, key = { it.name }) { comparison ->
                        ComparisonPresetChip(
                            comparison = comparison,
                            selected = comparison == state.selected,
                            onClick = {
                                onIntent(ComparisonsIntent.ComparisonSelected(comparison))
                            }
                        )
                    }
                }
            }

            item(key = "summary") {
                ComparisonSummaryCard(
                    comparison = state.selected,
                    onCustomize = { onIntent(ComparisonsIntent.CustomizeClicked) },
                    modifier = page
                )
            }

            when {
                state.isLoading -> item(key = "loading") {
                    LoadingIndicator(page.padding(vertical = DealSpacing.giant))
                }

                state.error != null -> item(key = "error") {
                    ErrorState(
                        message = stringResource(state.error.messageRes()),
                        onRetry = { onIntent(ComparisonsIntent.Retry) },
                        modifier = page
                    )
                }

                state.units.isEmpty() -> item(key = "empty") {
                    EmptyState(title = stringResource(R.string.comparisons_empty), modifier = page)
                }

                else -> {
                    item(key = "table") {
                        MarketCompareTable(
                            units = state.units,
                            rows = rows,
                            onUnitClick = { onIntent(ComparisonsIntent.UnitClicked(it)) },
                            modifier = page
                        )
                    }
                }
            }

            item(key = "browse") {
                BrowseCard(
                    onBrowse = { onIntent(ComparisonsIntent.BrowseClicked) },
                    modifier = page.padding(top = DealSpacing.sm)
                )
            }

            item(key = "bottom") { Spacer(Modifier.height(DealSpacing.xxl)) }
        }
    }
}

@Composable
private fun ComparisonsHeader(onOpenMyCompare: () -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.brandSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = DealIcons.Sparkles,
                    contentDescription = null,
                    tint = colors.brand,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(R.string.comparisons_heading),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.ink
                )
                Text(
                    text = stringResource(R.string.comparisons_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSoft
                )
            }
        }

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(DealRadius.xl))
                .background(colors.brand)
                .clickable(role = Role.Button, onClick = onOpenMyCompare)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = DealIcons.Scale,
                contentDescription = null,
                tint = colors.onBrand,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = stringResource(R.string.comparisons_open_my_compare),
                color = colors.onBrand,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Icon(
                imageVector = DealIcons.ArrowForward,
                contentDescription = null,
                tint = colors.onBrand,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@DealPreviews
@Composable
private fun ComparisonsContentPreview() {
    DealPreviewSurface {
        ComparisonsContent(
            ComparisonsState(isLoading = false, units = listOf(previewUnit, previewUnitPlain)),
            onClose = {},
            onIntent = {}
        )
    }
}
