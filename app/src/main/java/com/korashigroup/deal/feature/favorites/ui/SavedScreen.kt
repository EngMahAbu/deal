package com.korashigroup.deal.feature.favorites.ui

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealButton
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
import com.korashigroup.deal.core.ui.unit.UnitCard
import com.korashigroup.deal.core.util.formatNumber

private val emptyIconSize = 80.dp

/**
 * "Saved", after the iOS sheet (IMG_1021 empty, IMG_1082 with a unit): a big title with the count, then the saved
 * unit cards whose red heart removes the unit. iOS shows it as a sheet with Close; here it is a full screen with
 * the same bar, like Your protection.
 */
@Composable
fun SavedScreen(
    onClose: () -> Unit,
    onOpenUnit: (String) -> Unit,
    onOpenBuy: () -> Unit,
    viewModel: SavedViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onIntent(SavedIntent.Refresh) }
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is SavedEffect.OpenUnit -> onOpenUnit(effect.id)

            SavedEffect.OpenBuy -> onOpenBuy()

            SavedEffect.UnsaveFailed -> snackbarHostState.showSnackbar(
                resources.getString(R.string.saved_unsave_failed)
            )

            is SavedEffect.ShowToast -> Toast.makeText(
                context,
                effect.messageRes,
                Toast.LENGTH_SHORT
            ).show()
        }
    }
    Box(Modifier.fillMaxSize()) {
        SavedContent(state, onClose, viewModel::onIntent)
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedContent(
    state: SavedState,
    onClose: () -> Unit,
    onIntent: (SavedIntent) -> Unit,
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
                    stringResource(R.string.saved_title),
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
            item(key = "header") {
                // The website's mt-8 under the header: 20dp list spacing plus 12dp.
                Header(state.units.size, page.padding(bottom = DealSpacing.md))
            }
            when {
                state.loading -> item(key = "loading") {
                    LoadingIndicator(page.padding(vertical = DealSpacing.giant))
                }

                state.error != null -> item(key = "error") {
                    ErrorState(
                        message = stringResource(state.error.messageRes()),
                        onRetry = { onIntent(SavedIntent.Retry) },
                        modifier = page
                    )
                }

                state.units.isEmpty() -> item(key = "empty") {
                    EmptyCard(onBrowse = { onIntent(SavedIntent.BrowseClicked) }, modifier = page)
                }

                else -> items(state.units, key = { it.id }) { unit ->
                    UnitCard(
                        unit = unit,
                        onClick = { onIntent(SavedIntent.UnitClicked(unit.id)) },
                        onFavouriteClick = { onIntent(SavedIntent.UnsaveClicked(unit.id)) },
                        saved = true,
                        onCompareClick = { onIntent(SavedIntent.CompareClicked(unit.id)) },
                        isCompared = unit.id in state.compareIds,
                        modifier = page
                            .fillMaxWidth()
                            .animateItem()
                    )
                }
            }
        }
    }
}

@Composable
private fun Header(count: Int, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Column(modifier, verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
        Text(
            stringResource(R.string.saved_title),
            style = MaterialTheme.typography.headlineMedium,
            color = colors.ink
        )
        Text(
            if (count > 0) {
                stringResource(R.string.saved_count_text, formatNumber(count))
            } else {
                stringResource(R.string.saved_subtitle)
            },
            style = MaterialTheme.typography.bodyLarge,
            color = colors.muted
        )
    }
}

/** The website's empty card (`card p-12 text-center`): its box drawing, title, hint and "Browse units". */
@Composable
private fun EmptyCard(onBrowse: () -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.card)
    Column(
        modifier
            .fillMaxWidth()
            .shadow(elevation = 1.dp, shape = shape)
            .clip(shape)
            .background(colors.surface)
            .border(DealSize.border, colors.line, shape)
            .padding(DealSpacing.giant),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.ill_empty_box),
            contentDescription = null,
            modifier = Modifier.size(emptyIconSize)
        )
        Text(
            stringResource(R.string.saved_empty_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = DealSpacing.lg)
        )
        Text(
            stringResource(R.string.saved_empty_text),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = DealSpacing.xxs)
        )
        DealButton(
            text = stringResource(R.string.protection_browse_units),
            onClick = onBrowse,
            leadingIcon = DealIcons.Search,
            modifier = Modifier.padding(top = DealSpacing.xxl)
        )
    }
}

@DealPreviews
@Composable
private fun SavedEmptyPreview() {
    DealPreviewSurface { SavedContent(SavedState(loading = false), onClose = {}, onIntent = {}) }
}
