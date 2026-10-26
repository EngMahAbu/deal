package com.korashigroup.deal.feature.lookups.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealTopBar
import com.korashigroup.deal.core.designsystem.component.ErrorState
import com.korashigroup.deal.core.designsystem.component.LoadingIndicator
import com.korashigroup.deal.core.designsystem.component.LoadingSkeleton
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.Category
import com.korashigroup.deal.core.model.LocalizedText
import com.korashigroup.deal.core.model.Region
import com.korashigroup.deal.core.model.SubArea
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.core.ui.CollectEffects
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.ui.messageRes
import com.korashigroup.deal.core.util.formatNumber

/** Temporary debug screen proving the stack end to end with live reference data (M1 slice 1.5). */
@Composable
fun LookupsScreen(onBack: () -> Unit, viewModel: LookupsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is LookupsEffect.ShowError -> snackbarHostState.showSnackbar(
                resources.getString(effect.error.messageRes())
            )
        }
    }
    Box(Modifier.fillMaxSize()) {
        LookupsContent(state = state, onIntent = viewModel::onIntent, onBack = onBack)
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
fun LookupsContent(state: LookupsState, onIntent: (LookupsIntent) -> Unit, onBack: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(DealTheme.colors.paper)
    ) {
        DealTopBar(title = stringResource(R.string.screen_lookups), onBack = onBack)
        when {
            state.isLoading -> LoadingIndicator()

            state.error != null -> ErrorState(
                message = stringResource(state.error.messageRes()),
                onRetry = { onIntent(LookupsIntent.Retry) }
            )

            else -> LookupsList(state, onIntent)
        }
    }
}

@Composable
private fun LookupsList(state: LookupsState, onIntent: (LookupsIntent) -> Unit) {
    val language = appLanguage()
    LazyColumn(contentPadding = PaddingValues(bottom = DealSpacing.xxl)) {
        sectionHeader(R.string.lookups_regions)
        items(state.regions, key = { "region-${it.id}" }) { region ->
            RegionRow(region.name.get(language)) {
                onIntent(LookupsIntent.RegionClicked(region.id))
            }
            if (region.id == state.expandedRegionId) {
                SubAreas(state.subAreas, state.isLoadingSubAreas, language)
            }
        }
        sectionHeader(R.string.lookups_categories)
        items(state.categories, key = { "category-${it.name.ar}" }) { category ->
            CategoryRow(category, language)
        }
    }
}

private fun LazyListScope.sectionHeader(title: Int) {
    item(key = "header-$title") {
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.titleMedium,
            color = DealTheme.colors.ink,
            modifier = Modifier.padding(
                start = DealSpacing.pageHorizontal,
                end = DealSpacing.pageHorizontal,
                top = DealSpacing.xxl,
                bottom = DealSpacing.sm
            )
        )
    }
}

@Composable
private fun RegionRow(name: String, onClick: () -> Unit) {
    Column(Modifier.clickable(onClick = onClick)) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodyLarge,
            color = DealTheme.colors.ink,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DealSpacing.pageHorizontal, vertical = DealSpacing.md)
        )
        HorizontalDivider(color = DealTheme.colors.line)
    }
}

@Composable
private fun SubAreas(subAreas: List<SubArea>, loading: Boolean, language: String) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(DealTheme.colors.sandSoft)
            .padding(horizontal = DealSpacing.xxxl, vertical = DealSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        if (loading) {
            repeat(3) { LoadingSkeleton(Modifier.fillMaxWidth().height(DealSpacing.lg)) }
        }
        subAreas.forEach { subArea ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(subArea.name.get(language), style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = stringResource(
                        R.string.lookups_districts_count,
                        formatNumber(subArea.districtsCount)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = DealTheme.colors.muted
                )
            }
        }
    }
}

@Composable
private fun CategoryRow(category: Category, language: String) {
    Column(Modifier.padding(horizontal = DealSpacing.pageHorizontal, vertical = DealSpacing.sm)) {
        Text(
            category.name.get(language),
            style = MaterialTheme.typography.titleSmall,
            color = DealTheme.colors.ink
        )
        Text(
            text = category.types.joinToString(" · ") { it.get(language) },
            style = MaterialTheme.typography.bodySmall,
            color = DealTheme.colors.muted
        )
    }
}

private val previewState = LookupsState(
    isLoading = false,
    regions = listOf(
        Region(1, LocalizedText("قاهرة", "Cairo")),
        Region(2, LocalizedText("جيزة", "Giza"))
    ),
    categories = listOf(
        Category(
            LocalizedText("سكني", "Residential"),
            listOf(LocalizedText("شقة", "Apartment"), LocalizedText("فيلا", "Villa"))
        )
    ),
    expandedRegionId = 1,
    subAreas = listOf(SubArea(1, LocalizedText("القاهرة الجديدة", "New Cairo"), 34))
)

@DealPreviews
@Composable
private fun LookupsContentPreview() {
    DealTheme { LookupsContent(state = previewState, onIntent = {}, onBack = {}) }
}

@DealPreviews
@Composable
private fun LookupsErrorPreview() {
    DealTheme {
        LookupsContent(
            state = LookupsState(
                isLoading = false,
                error = DataError.Network
            ),
            onIntent = {
            },
            onBack = {}
        )
    }
}
