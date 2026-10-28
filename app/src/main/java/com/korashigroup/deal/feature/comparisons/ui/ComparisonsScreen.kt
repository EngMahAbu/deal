package com.korashigroup.deal.feature.comparisons.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealFilterChip
import com.korashigroup.deal.core.designsystem.component.EmptyState
import com.korashigroup.deal.core.designsystem.component.ErrorState
import com.korashigroup.deal.core.designsystem.component.LoadingIndicator
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.ui.CollectEffects
import com.korashigroup.deal.core.ui.messageRes
import com.korashigroup.deal.core.ui.unit.previewUnit
import com.korashigroup.deal.core.ui.unit.previewUnitPlain
import com.korashigroup.deal.feature.comparisons.domain.MarketComparison

/**
 * "Market comparisons", after the iOS app (screenshots IMG_1010–1018): six ready-made comparisons of four live
 * units each, one card per fact with the best unit marked. iOS shows it as a sheet with Close; here it is a full
 * screen with the same bar.
 */
@Composable
fun ComparisonsScreen(
    onClose: () -> Unit,
    onOpenUnit: (String) -> Unit,
    onOpenBuy: () -> Unit,
    viewModel: ComparisonsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is ComparisonsEffect.OpenUnit -> onOpenUnit(effect.unitId)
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
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = colors.paper,
                titleContentColor = colors.ink
            )
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            // No side padding here: the sideways rows scroll edge to edge, every other item takes [page].
            contentPadding = PaddingValues(vertical = DealSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
        ) {
            item(key = "header") { Header(page) }
            item(key = "chips") {
                LazyRow(
                    contentPadding = sideScroll,
                    horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
                ) {
                    items(MarketComparison.entries, key = { it.name }) { comparison ->
                        DealFilterChip(
                            label = stringResource(comparison.texts.title),
                            selected = comparison == state.selected,
                            onSelectedChange = {
                                onIntent(ComparisonsIntent.ComparisonSelected(comparison))
                            },
                            leadingIcon = comparison.texts.icon
                        )
                    }
                }
            }
            item(key = "heading") { ComparisonHeading(state.selected, page) }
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
                    item(key = "units") {
                        LazyRow(
                            contentPadding = sideScroll,
                            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
                        ) {
                            itemsIndexed(state.units, key = { _, unit -> unit.id }) { index, unit ->
                                ComparedUnitCard(
                                    number = index + 1,
                                    unit = unit,
                                    onClick = { onIntent(ComparisonsIntent.UnitClicked(unit.id)) }
                                )
                            }
                        }
                    }
                    items(rows, key = { it.label }) { row ->
                        ComparisonRowCard(row, state.units, page)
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
private fun Header(modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Column(modifier, verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
        Text(
            stringResource(R.string.comparisons_heading),
            style = MaterialTheme.typography.headlineLarge,
            color = colors.ink
        )
        Text(
            stringResource(R.string.comparisons_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.muted
        )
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
