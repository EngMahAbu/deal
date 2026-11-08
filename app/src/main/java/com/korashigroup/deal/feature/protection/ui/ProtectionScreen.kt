package com.korashigroup.deal.feature.protection.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withLink
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.ui.CollectEffects
import com.korashigroup.deal.core.util.WebLinks

// Position of the rules in the list (header, golden rules, rules), for scrolling.
private const val RULES_INDEX = 2

/**
 * "Your protection" (website "حقوقك والتزاماتك"), matching web component x5 with 3 top tabs
 * (Buy, Sell, Swap), golden rules cards, numbered rules, promise of sale details link,
 * forbidden items, transfer day timeline and contact CTA.
 */
@Composable
fun ProtectionScreen(
    onClose: () -> Unit,
    onOpenTerms: () -> Unit,
    onOpenSell: () -> Unit,
    onOpenBuy: () -> Unit,
    onOpenSwap: () -> Unit,
    viewModel: ProtectionViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val uriHandler = LocalUriHandler.current
    val resources = LocalResources.current
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            ProtectionEffect.ScrollToRules -> listState.animateScrollToItem(RULES_INDEX)

            ProtectionEffect.OpenTerms -> onOpenTerms()

            ProtectionEffect.OpenWhatsApp ->
                uriHandler.openUri(
                    WebLinks.whatsApp(resources.getString(R.string.protection_whatsapp_text))
                )

            ProtectionEffect.OpenSell -> onOpenSell()

            ProtectionEffect.OpenBuy -> onOpenBuy()

            ProtectionEffect.OpenSwap -> onOpenSwap()
        }
    }
    ProtectionContent(state, onClose, viewModel::onIntent, listState = listState)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProtectionContent(
    state: ProtectionState,
    onClose: () -> Unit,
    onIntent: (ProtectionIntent) -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState()
) {
    val colors = DealTheme.colors
    val golden = goldenRules(state.tab)
    val tabRules = rules(state.tab)
    val never = neverItems(state.tab)
    val daySteps = transferDaySteps(state.tab)
    val page = Modifier.padding(horizontal = DealSpacing.pageHorizontal)
    Column(
        modifier
            .fillMaxSize()
            .background(colors.paper)
    ) {
        CenterAlignedTopAppBar(
            title = {
                Text(
                    stringResource(R.string.protection_title),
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
        ProtectionTabSelector(
            selected = state.tab,
            onSelect = { onIntent(ProtectionIntent.TabSelected(it)) },
            modifier = Modifier.padding(
                horizontal = DealSpacing.pageHorizontal,
                vertical = DealSpacing.sm
            )
        )
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = DealSpacing.md),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
        ) {
            item(key = "header") {
                Header(
                    tab = state.tab,
                    onTerms = { onIntent(ProtectionIntent.TermsClicked) },
                    modifier = page
                )
            }
            item(key = "golden") {
                Column(page, verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
                    golden.forEach { GoldenRuleCard(it) }
                }
            }
            itemsIndexed(tabRules, key = { index, _ -> "${state.tab}-$index" }) { index, rule ->
                RuleCard(index + 1, rule, page)
            }
            item(key = "promise_details") {
                PromiseDetailsButton(
                    onClick = { onIntent(ProtectionIntent.TermsClicked) },
                    modifier = page
                )
            }
            item(key = "never") { NeverCard(never, page) }
            item(key = "day-title") {
                Text(
                    dayTitle(state.tab),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.ink,
                    modifier = page.padding(top = DealSpacing.xl)
                )
            }
            itemsIndexed(daySteps, key = { index, _ -> "${state.tab}-day-$index" }) { index, step ->
                DayStepCard(index + 1, step, page)
            }
            item(key = "contact") {
                ContactCard(
                    tab = state.tab,
                    onWhatsApp = { onIntent(ProtectionIntent.WhatsAppClicked) },
                    onMainAction = { onIntent(ProtectionIntent.MainActionClicked) },
                    modifier = page.padding(top = DealSpacing.lg)
                )
            }
            item(key = "bottom") { Spacer(Modifier.height(DealSpacing.xxl)) }
        }
    }
}

/** Big title, and the tab subtitle whose "Terms & Conditions" opens the terms page. */
@Composable
private fun Header(tab: ProtectionTab, onTerms: () -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val link = stringResource(R.string.protection_terms_link)
    val subtitleRes = when (tab) {
        ProtectionTab.Buy -> R.string.protection_subtitle_buy
        ProtectionTab.Sell -> R.string.protection_subtitle_sell
        ProtectionTab.Swap -> R.string.protection_subtitle_swap
    }
    val subtitle = stringResource(subtitleRes, link)
    val start = subtitle.indexOf(link)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
        Text(
            stringResource(R.string.protection_title),
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = colors.ink
        )
        if (start >= 0) {
            Text(
                buildAnnotatedString {
                    append(subtitle.substring(0, start))
                    withLink(
                        LinkAnnotation.Clickable(
                            tag = "terms",
                            styles = TextLinkStyles(
                                SpanStyle(color = colors.brand, fontWeight = FontWeight.SemiBold)
                            ),
                            linkInteractionListener = { onTerms() }
                        )
                    ) { append(link) }
                    append(subtitle.substring(start + link.length))
                },
                style = MaterialTheme.typography.bodyLarge,
                color = colors.muted
            )
        } else {
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.muted
            )
        }
    }
}

@DealPreviews
@Composable
private fun ProtectionContentPreview() {
    DealPreviewSurface { ProtectionContent(ProtectionState(), onClose = {}, onIntent = {}) }
}
