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
import com.korashigroup.deal.feature.home.ui.SafetySection

// Position of the side switch in the list (header, promises, safety tiles, switch), for "Seller rules" to scroll to.
private const val SIDE_TOGGLE_INDEX = 3

/**
 * "Your protection" (website "ضمان حقك"), after the iOS app (screenshots IMG_0996–1005): promises, the safety
 * tiles, the selling/buying rules, what's not allowed, transfer day and a contact card. iOS shows it as a sheet
 * with Close; here it is a full screen with the same bar.
 */
@Composable
fun ProtectionScreen(
    onClose: () -> Unit,
    onOpenTerms: () -> Unit,
    onOpenSell: () -> Unit,
    onOpenBuy: () -> Unit,
    viewModel: ProtectionViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val uriHandler = LocalUriHandler.current
    val resources = LocalResources.current
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            ProtectionEffect.ScrollToRules -> listState.animateScrollToItem(SIDE_TOGGLE_INDEX)

            ProtectionEffect.OpenTerms -> onOpenTerms()

            ProtectionEffect.OpenWhatsApp ->
                uriHandler.openUri(
                    WebLinks.whatsApp(resources.getString(R.string.protection_whatsapp_text))
                )

            ProtectionEffect.OpenSell -> onOpenSell()

            ProtectionEffect.OpenBuy -> onOpenBuy()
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
    val rules = if (state.side == ProtectionSide.Seller) sellerRules() else buyerRules()
    val promises = promises()
    val never = neverItems(state.side)
    val daySteps = transferDaySteps()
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
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = colors.paper,
                titleContentColor = colors.ink
            )
        )
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            // No side padding here: the safety section brings its own, every other item takes [page].
            contentPadding = PaddingValues(vertical = DealSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
        ) {
            item(key = "header") {
                Header(onTerms = { onIntent(ProtectionIntent.TermsClicked) }, modifier = page)
            }
            item(key = "promises") {
                Column(page, verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)) {
                    promises.forEach { PromiseCard(it) }
                }
            }
            item(key = "safety") {
                SafetySection(
                    onSellerRules = {
                        onIntent(ProtectionIntent.RulesClicked(ProtectionSide.Seller))
                    },
                    onBuyerRules = {
                        onIntent(ProtectionIntent.RulesClicked(ProtectionSide.Buyer))
                    },
                    onVerify = null
                )
            }
            item(key = "side") {
                SideToggle(
                    selected = state.side,
                    onSelect = { onIntent(ProtectionIntent.SideSelected(it)) },
                    modifier = page.padding(horizontal = DealSpacing.xxl)
                )
            }
            itemsIndexed(rules, key = { index, _ -> "${state.side}-$index" }) { index, rule ->
                RuleCard(index + 1, rule, page)
            }
            item(key = "never") { NeverCard(never, page) }
            item(key = "day-title") {
                Text(
                    stringResource(R.string.protection_day_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.ink,
                    modifier = page.padding(top = DealSpacing.xxl)
                )
            }
            itemsIndexed(daySteps, key = { index, _ -> "day-$index" }) { index, step ->
                DayStepCard(index + 1, step, page)
            }
            item(key = "contact") {
                ContactCard(
                    side = state.side,
                    onWhatsApp = { onIntent(ProtectionIntent.WhatsAppClicked) },
                    onMainAction = { onIntent(ProtectionIntent.MainActionClicked) },
                    modifier = page.padding(top = DealSpacing.lg)
                )
            }
            item(key = "bottom") { Spacer(Modifier.height(DealSpacing.xxl)) }
        }
    }
}

/** Big title, and the subtitle whose "Terms & Conditions" opens the terms page (a link on the website). */
@Composable
private fun Header(onTerms: () -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val link = stringResource(R.string.protection_terms_link)
    val subtitle = stringResource(R.string.protection_subtitle, link)
    val start = subtitle.indexOf(link)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
        Text(
            stringResource(R.string.protection_title),
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = colors.ink
        )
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
    }
}

@DealPreviews
@Composable
private fun ProtectionContentPreview() {
    DealPreviewSurface { ProtectionContent(ProtectionState(), onClose = {}, onIntent = {}) }
}
