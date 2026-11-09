package com.korashigroup.deal.feature.home.ui

import android.content.Intent
import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.ui.CollectEffects
import com.korashigroup.deal.core.util.SupportContacts

@Composable
fun HomeScreen(
    onOpenBuy: () -> Unit,
    onOpenSellerRules: () -> Unit,
    onOpenBuyerRules: () -> Unit,
    onOpenVerifyUnit: () -> Unit,
    onOpenUnit: (String) -> Unit,
    onOpenSellTab: () -> Unit,
    onOpenSwapTab: () -> Unit,
    onOpenStatementRequest: () -> Unit,
    onOpenLogin: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            HomeEffect.OpenBuy -> onOpenBuy()

            HomeEffect.OpenSellerRules -> onOpenSellerRules()

            HomeEffect.OpenBuyerRules -> onOpenBuyerRules()

            HomeEffect.OpenVerifyUnit -> onOpenVerifyUnit()

            is HomeEffect.OpenUnit -> onOpenUnit(effect.unitId)

            HomeEffect.OpenLogin -> onOpenLogin()

            HomeEffect.OpenSellTab -> onOpenSellTab()

            HomeEffect.OpenSwapTab -> onOpenSwapTab()

            HomeEffect.OpenStatementRequest -> onOpenStatementRequest()

            is HomeEffect.ShowToast -> Toast.makeText(
                context,
                effect.messageRes,
                Toast.LENGTH_SHORT
            ).show()

            HomeEffect.DialHotline -> uriHandler.openUri(SupportContacts.HOTLINE_DIAL_URI)

            HomeEffect.OpenWhatsApp -> uriHandler.openUri(SupportContacts.WHATSAPP_URL)

            is HomeEffect.ShareEstimate -> {
                val send = Intent(Intent.ACTION_SEND)
                    .setType("text/plain")
                    .putExtra(
                        Intent.EXTRA_TEXT,
                        estimateShareText(context.resources, effect.estimate)
                    )
                context.startActivity(Intent.createChooser(send, null))
            }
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
            HomeTab.Buy -> BuyHomeContent(state.buy, state.savedIds, state.compareIds, onIntent)
            HomeTab.Sell -> SellHomeContent(state.sell, onIntent)
            HomeTab.Swap -> SwapHomeContent(state, onIntent)
        }
    }
}

internal const val HOME_BUY_LIST_TAG = "home_buy_list"

// Home > Buy, in the iOS order. The data sections show a loader, or an error with retry, until units arrive.
@Composable
private fun BuyHomeContent(
    state: BuyHomeState,
    savedIds: Set<String>,
    compareIds: Set<String>,
    onIntent: (HomeIntent) -> Unit
) {
    val dataReady = !state.isLoading && state.error == null
    LazyColumn(Modifier.fillMaxSize().testTag(HOME_BUY_LIST_TAG)) {
        item(key = "hero") { BuyHero() }
        item(key = "quick-search") { QuickSearchCard(state, onIntent) }
        item(key = "steps") { StepsSection(buySteps()) }
        if (dataReady) {
            item(key = "regions") {
                RegionsSection(state.regionDeals, onRegionClick = {
                    onIntent(HomeIntent.RegionClicked(it))
                })
            }
            item(key = "budget") { BudgetSection(state, onIntent) }
            item(key = "offers") { OffersSection(state, savedIds, compareIds, onIntent) }
        } else {
            item(key = "data-placeholder") {
                BuyDataPlaceholder(state, onRetry = { onIntent(HomeIntent.Retry) })
            }
        }
        // The website replaced "Your money stays safe" on this tab with "Buying rules" and added a FAQ.
        item(key = "rules") {
            BuyRulesSection(onVerify = { onIntent(HomeIntent.VerifyUnitClicked) })
        }
        item(key = "faq") {
            BuyFaqSection(
                expanded = state.faqExpanded,
                onQuestionClick = { onIntent(HomeIntent.FaqQuestionClicked(it)) }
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
