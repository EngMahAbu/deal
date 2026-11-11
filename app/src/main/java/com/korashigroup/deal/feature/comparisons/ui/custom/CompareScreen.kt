package com.korashigroup.deal.feature.comparisons.ui.custom

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.data.compare.CompareRepository
import com.korashigroup.deal.core.designsystem.component.DealButton
import com.korashigroup.deal.core.designsystem.component.DealButtonVariant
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

@Composable
fun CompareScreen(
    onClose: () -> Unit,
    onOpenUnit: (String) -> Unit,
    onOpenBuy: () -> Unit,
    onOpenComparisons: () -> Unit = {},
    viewModel: CompareViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is CompareEffect.OpenUnit -> onOpenUnit(effect.unitId)

            CompareEffect.OpenBuy -> onOpenBuy()

            is CompareEffect.ShowToast -> Toast.makeText(
                context,
                effect.messageRes,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    CompareContent(
        state = state,
        onClose = onClose,
        onOpenComparisons = onOpenComparisons,
        onIntent = viewModel::onIntent
    )

    if (state.showAddSheet) {
        AddUnitBottomSheet(
            state = state,
            onIntent = viewModel::onIntent
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompareContent(
    state: CompareState,
    onClose: () -> Unit,
    onOpenComparisons: () -> Unit = {},
    onIntent: (CompareIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
    ) {
        CenterAlignedTopAppBar(
            title = {
                Text(
                    stringResource(R.string.compare_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            navigationIcon = {
                IconButton(onClick = onClose) {
                    Icon(
                        DealIcons.Close,
                        contentDescription = stringResource(R.string.action_close),
                        tint = colors.ink
                    )
                }
            },
            actions = {
                if (state.units.isNotEmpty()) {
                    if (state.units.size < CompareRepository.MAX_COMPARE_UNITS) {
                        TextButton(onClick = { onIntent(CompareIntent.OpenAddSheet) }) {
                            Text(
                                stringResource(R.string.compare_add_unit),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.brand
                            )
                        }
                    }
                    TextButton(onClick = { onIntent(CompareIntent.ClearAll) }) {
                        Text(
                            stringResource(R.string.compare_clear_all),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.danger
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = colors.paper,
                titleContentColor = colors.ink
            )
        )

        when {
            state.isLoading -> LoadingIndicator()

            state.error != null -> ErrorState(
                message = stringResource(state.error.messageRes()),
                onRetry = { onIntent(CompareIntent.Retry) }
            )

            state.units.isEmpty() -> EmptyCompareState(
                onBrowse = { onIntent(CompareIntent.BrowseClicked) },
                onExploreMarket = onOpenComparisons
            )

            else -> CompareTable(
                units = state.units,
                onRemoveUnit = { onIntent(CompareIntent.RemoveUnit(it)) },
                onOpenUnit = { onIntent(CompareIntent.UnitClicked(it)) },
                onAddUnitClick = { onIntent(CompareIntent.OpenAddSheet) }
            )
        }
    }
}

@Composable
private fun EmptyCompareState(
    onBrowse: () -> Unit,
    onExploreMarket: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = DealSpacing.xxl, vertical = DealSpacing.xl),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(DealSpacing.lg),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(DealRadius.xl))
                    .background(colors.brandSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    DealIcons.Scale,
                    contentDescription = null,
                    tint = colors.brand,
                    modifier = Modifier.size(40.dp)
                )
            }
            Text(
                stringResource(R.string.compare_empty_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = colors.ink,
                textAlign = TextAlign.Center
            )
            Text(
                stringResource(R.string.compare_empty_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSoft,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(DealSpacing.sm))
            DealButton(
                text = stringResource(R.string.compare_browse_action),
                onClick = onBrowse,
                variant = DealButtonVariant.Primary,
                leadingIcon = DealIcons.Search,
                modifier = Modifier.fillMaxWidth()
            )
            DealButton(
                text = stringResource(R.string.compare_explore_market),
                onClick = onExploreMarket,
                variant = DealButtonVariant.Accent,
                leadingIcon = DealIcons.Sparkles,
                trailingIcon = DealIcons.ArrowForward,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@DealPreviews
@Composable
private fun CompareContentPreview() {
    DealPreviewSurface {
        CompareContent(
            state = CompareState(
                isLoading = false,
                units = listOf(previewUnit, previewUnitPlain)
            ),
            onClose = {},
            onIntent = {}
        )
    }
}

@DealPreviews
@Composable
private fun CompareContentEmptyPreview() {
    DealPreviewSurface {
        CompareContent(
            state = CompareState(
                isLoading = false,
                units = emptyList()
            ),
            onClose = {},
            onIntent = {}
        )
    }
}
