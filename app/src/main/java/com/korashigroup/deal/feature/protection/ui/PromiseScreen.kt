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
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.ui.CollectEffects
import com.korashigroup.deal.core.util.WebLinks

@Composable
fun PromiseScreen(
    onClose: () -> Unit,
    onOpenRules: (ProtectionTab) -> Unit,
    viewModel: PromiseViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val uriHandler = LocalUriHandler.current
    val resources = LocalResources.current

    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is PromiseEffect.OpenRules -> onOpenRules(effect.tab)

            PromiseEffect.OpenWhatsApp ->
                uriHandler.openUri(
                    WebLinks.whatsApp(resources.getString(R.string.promise_whatsapp_msg))
                )
        }
    }

    PromiseContent(state, onClose, viewModel::onIntent, listState = listState)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PromiseContent(
    state: PromiseState,
    onClose: () -> Unit,
    onIntent: (PromiseIntent) -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState()
) {
    val colors = DealTheme.colors
    val sections = promiseSections(state.tab)
    val page = Modifier.padding(horizontal = DealSpacing.pageHorizontal)

    Column(
        modifier
            .fillMaxSize()
            .background(colors.paper)
    ) {
        CenterAlignedTopAppBar(
            title = {
                Text(
                    stringResource(R.string.promise_screen_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.ink
                )
            },
            navigationIcon = {
                TextButton(onClick = onClose) {
                    Text(
                        stringResource(R.string.action_close),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.ink
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = colors.surface
            )
        )

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = DealSpacing.md, bottom = DealSpacing.xxxl),
            // The website's `gap-3` between clause cards; sections add their own `mt-10` / `mt-5` below.
            verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            item(key = "tabs") {
                ProtectionTabSelector(
                    selected = state.tab,
                    onSelect = { onIntent(PromiseIntent.TabSelected(it)) },
                    modifier = page
                )
            }

            item(key = "header") {
                Column(page, verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
                    Text(
                        stringResource(R.string.promise_screen_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.ink
                    )
                    Text(
                        promiseSubtitle(state.tab),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.muted
                    )
                }
            }

            sections.forEachIndexed { secIdx, section ->
                item(key = "section_header_$secIdx") {
                    Column {
                        Spacer(Modifier.height(DealSpacing.xxl))
                        PromiseSectionBadge(section.title, modifier = page)
                        Spacer(Modifier.height(DealSpacing.sm))
                    }
                }

                items(
                    count = section.clauses.size,
                    key = { clauseIdx -> "section_${secIdx}_clause_$clauseIdx" }
                ) { clauseIdx ->
                    PromiseClauseCard(
                        clause = section.clauses[clauseIdx],
                        modifier = page
                    )
                }
            }

            item(key = "bottom_actions") {
                Spacer(Modifier.height(DealSpacing.xxxl + DealSpacing.sm))
                PromiseBottomActions(
                    onOpenRules = { onIntent(PromiseIntent.RulesClicked) },
                    onWhatsApp = { onIntent(PromiseIntent.WhatsAppClicked) },
                    modifier = page
                )
            }
        }
    }
}

@DealPreviews
@Composable
private fun PromiseScreenPreview() {
    DealPreviewSurface {
        PromiseContent(
            state = PromiseState(tab = ProtectionTab.Buy),
            onClose = {},
            onIntent = {}
        )
    }
}
