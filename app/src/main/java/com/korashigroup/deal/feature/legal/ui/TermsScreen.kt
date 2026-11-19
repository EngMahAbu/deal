package com.korashigroup.deal.feature.legal.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealTopBar
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.ui.CollectEffects
import com.korashigroup.deal.feature.legal.domain.LegalSection
import kotlinx.coroutines.launch

/**
 * Stateful entry point for the Terms & conditions screen matching website component _5.
 */
@Composable
fun TermsScreen(
    onBack: () -> Unit,
    onOpenRules: () -> Unit,
    viewModel: TermsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val sections = termsSections()
    val coroutineScope = rememberCoroutineScope()
    val requesters = remember(sections.size) { List(sections.size) { BringIntoViewRequester() } }

    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is TermsEffect.ScrollToSection -> {
                coroutineScope.launch {
                    requesters.getOrNull(effect.index)?.bringIntoView()
                }
            }

            is TermsEffect.OpenWhatsApp -> {
                runCatching { uriHandler.openUri(effect.url) }
            }

            is TermsEffect.DialHotline -> {
                runCatching { uriHandler.openUri(effect.uri) }
            }

            TermsEffect.NavigateToRules -> onOpenRules()
        }
    }

    TermsContent(
        state = state,
        onIntent = viewModel::onIntent,
        onBack = onBack,
        sections = sections,
        requesters = requesters
    )
}

/**
 * Stateless content for the Terms & conditions screen.
 */
@Composable
internal fun TermsContent(
    state: TermsState,
    onIntent: (TermsIntent) -> Unit,
    onBack: () -> Unit,
    sections: List<LegalSection>,
    requesters: List<BringIntoViewRequester>,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            DealTopBar(
                title = stringResource(R.string.screen_terms),
                onBack = onBack
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.paper)
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = DealSpacing.pageHorizontal, vertical = DealSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.xl)
        ) {
            LegalDocHeader(
                title = stringResource(R.string.terms_title),
                lastUpdated = stringResource(R.string.terms_last_updated)
            )

            LegalSummaryCard(
                summaryTitle = stringResource(R.string.terms_summary_title),
                points = listOf(
                    stringResource(R.string.terms_summary_1),
                    stringResource(R.string.terms_summary_2),
                    stringResource(R.string.terms_summary_3),
                    stringResource(R.string.terms_summary_4),
                    stringResource(R.string.terms_summary_5)
                )
            )

            LegalContentsCard(
                contentsTitle = stringResource(R.string.terms_contents_title),
                sections = sections,
                isExpanded = state.isContentsExpanded,
                onToggle = { onIntent(TermsIntent.ToggleContents) },
                onSectionClick = { onIntent(TermsIntent.SectionClicked(it)) }
            )

            LegalDocumentCard(
                sections = sections,
                supportQuestion = stringResource(R.string.privacy_support_question),
                onWhatsApp = { onIntent(TermsIntent.WhatsAppClicked) },
                onHotline = { onIntent(TermsIntent.HotlineClicked) },
                modifier = Modifier,
                requesters = requesters,
                footer = {
                    RulesBanner(onClick = { onIntent(TermsIntent.OpenRulesClicked) })
                }
            )
        }
    }
}

@Composable
private fun termsSections(): List<LegalSection> = listOf(
    LegalSection(
        id = "defs",
        title = stringResource(R.string.terms_section_1_title),
        paragraphs = listOf(
            stringResource(R.string.terms_section_1_p1),
            stringResource(R.string.terms_section_1_p2),
            stringResource(R.string.terms_section_1_p3),
            stringResource(R.string.terms_section_1_p4),
            stringResource(R.string.terms_section_1_p5)
        )
    ),
    LegalSection(
        id = "accept",
        title = stringResource(R.string.terms_section_2_title),
        paragraphs = listOf(stringResource(R.string.terms_section_2_p1))
    ),
    LegalSection(
        id = "role",
        title = stringResource(R.string.terms_section_3_title),
        paragraphs = listOf(
            stringResource(R.string.terms_section_3_p1),
            stringResource(R.string.terms_section_3_p2),
            stringResource(R.string.terms_section_3_p3),
            stringResource(R.string.terms_section_3_p4)
        )
    ),
    LegalSection(
        id = "eligible",
        title = stringResource(R.string.terms_section_4_title),
        paragraphs = listOf(
            stringResource(R.string.terms_section_4_p1),
            stringResource(R.string.terms_section_4_p2),
            stringResource(R.string.terms_section_4_p3)
        )
    ),
    LegalSection(
        id = "seller",
        title = stringResource(R.string.terms_section_5_title),
        paragraphs = listOf(
            stringResource(R.string.terms_section_5_p1),
            stringResource(R.string.terms_section_5_p2),
            stringResource(R.string.terms_section_5_p3),
            stringResource(R.string.terms_section_5_p4),
            stringResource(R.string.terms_section_5_p5)
        )
    ),
    LegalSection(
        id = "buyer",
        title = stringResource(R.string.terms_section_6_title),
        paragraphs = listOf(
            stringResource(R.string.terms_section_6_p1),
            stringResource(R.string.terms_section_6_p2),
            stringResource(R.string.terms_section_6_p3),
            stringResource(R.string.terms_section_6_p4),
            stringResource(R.string.terms_section_6_p5),
            stringResource(R.string.terms_section_6_p6),
            stringResource(R.string.terms_section_6_p7)
        )
    ),
    LegalSection(
        id = "fees",
        title = stringResource(R.string.terms_section_7_title),
        paragraphs = listOf(
            stringResource(R.string.terms_section_7_p1),
            stringResource(R.string.terms_section_7_p2),
            stringResource(R.string.terms_section_7_p3),
            stringResource(R.string.terms_section_7_p4),
            stringResource(R.string.terms_section_7_p5)
        )
    ),
    LegalSection(
        id = "circumvent",
        title = stringResource(R.string.terms_section_8_title),
        paragraphs = listOf(stringResource(R.string.terms_section_8_p1))
    ),
    LegalSection(
        id = "listings",
        title = stringResource(R.string.terms_section_9_title),
        paragraphs = listOf(
            stringResource(R.string.terms_section_9_p1),
            stringResource(R.string.terms_section_9_p2),
            stringResource(R.string.terms_section_9_p3),
            stringResource(R.string.terms_section_9_p4)
        )
    ),
    LegalSection(
        id = "forbidden",
        title = stringResource(R.string.terms_section_10_title),
        paragraphs = listOf(
            stringResource(R.string.terms_section_10_p1),
            stringResource(R.string.terms_section_10_p2),
            stringResource(R.string.terms_section_10_p3),
            stringResource(R.string.terms_section_10_p4),
            stringResource(R.string.terms_section_10_p5)
        )
    ),
    LegalSection(
        id = "liability",
        title = stringResource(R.string.terms_section_11_title),
        paragraphs = listOf(stringResource(R.string.terms_section_11_p1))
    ),
    LegalSection(
        id = "ip",
        title = stringResource(R.string.terms_section_12_title),
        paragraphs = listOf(stringResource(R.string.terms_section_12_p1))
    ),
    LegalSection(
        id = "law",
        title = stringResource(R.string.terms_section_13_title),
        paragraphs = listOf(stringResource(R.string.terms_section_13_p1))
    ),
    LegalSection(
        id = "changes",
        title = stringResource(R.string.terms_section_14_title),
        paragraphs = listOf(stringResource(R.string.terms_section_14_p1))
    )
)

@DealPreviews
@Composable
private fun TermsContentPreview() {
    val sections = termsSections()
    DealPreviewSurface {
        TermsContent(
            state = TermsState(),
            onIntent = {},
            onBack = {},
            sections = sections,
            requesters = remember { List(sections.size) { BringIntoViewRequester() } }
        )
    }
}
