package com.korashigroup.deal.feature.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.EmptyState
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.ui.CollectEffects

@Composable
fun HomeScreen(
    onOpenBuy: () -> Unit,
    onOpenSellerRules: () -> Unit,
    onOpenBuyerRules: () -> Unit,
    onOpenVerifyUnit: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            HomeEffect.OpenBuy -> onOpenBuy()
            HomeEffect.OpenSellerRules -> onOpenSellerRules()
            HomeEffect.OpenBuyerRules -> onOpenBuyerRules()
            HomeEffect.OpenVerifyUnit -> onOpenVerifyUnit()
        }
    }
    HomeContent(state, viewModel::onIntent)
}

/** The tab row stays pinned under the app header; the selected tab's content scrolls below it. */
@Composable
fun HomeContent(state: HomeState, onIntent: (HomeIntent) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxSize()
            .background(DealTheme.colors.paper)
    ) {
        HomeTabs(
            selected = state.tab,
            onSelect = { onIntent(HomeIntent.TabSelected(it)) },
            modifier = Modifier.padding(horizontal = DealSpacing.lg, vertical = DealSpacing.sm)
        )
        when (state.tab) {
            HomeTab.Buy -> BuyHomeContent(onIntent)

            HomeTab.Sell, HomeTab.Swap -> EmptyState(
                title = stringResource(
                    if (state.tab ==
                        HomeTab.Sell
                    ) {
                        R.string.home_tab_sell
                    } else {
                        R.string.home_tab_swap
                    }
                ),
                subtitle = stringResource(R.string.home_tab_coming_soon)
            )
        }
    }
}

internal const val HOME_BUY_LIST_TAG = "home_buy_list"

// Part 1 of Home > Buy: the static sections. Quick search, regions, budget picker and featured units land
// between them in the next slice.
@Composable
private fun BuyHomeContent(onIntent: (HomeIntent) -> Unit) {
    LazyColumn(Modifier.fillMaxSize().testTag(HOME_BUY_LIST_TAG)) {
        item(key = "hero") { BuyHero() }
        item(key = "steps") { StepsSection(buySteps()) }
        item(key = "safety") {
            SafetySection(
                onSellerRules = { onIntent(HomeIntent.SellerRulesClicked) },
                onBuyerRules = { onIntent(HomeIntent.BuyerRulesClicked) },
                onVerify = { onIntent(HomeIntent.VerifyUnitClicked) }
            )
        }
        item(key = "closing") {
            BuyClosingCard(onSeeAll = { onIntent(HomeIntent.SeeAllDealsClicked) })
        }
        // Room for the floating support buttons over the last card.
        item(key = "bottom-space") {
            Spacer(Modifier.height(DealSize.floatingButton + DealSpacing.xxl))
        }
    }
}

@DealPreviews
@Composable
private fun HomeContentPreview() {
    DealPreviewSurface { HomeContent(HomeState(), onIntent = {}) }
}
