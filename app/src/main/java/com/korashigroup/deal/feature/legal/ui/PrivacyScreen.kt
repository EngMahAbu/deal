package com.korashigroup.deal.feature.legal.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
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
import com.korashigroup.deal.core.util.SupportContacts
import com.korashigroup.deal.feature.legal.domain.LegalSection
import kotlinx.coroutines.launch

/**
 * Stateful entry point for the Privacy Policy screen matching website component M5.
 */
@Composable
fun PrivacyScreen(onBack: () -> Unit, viewModel: PrivacyViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val sections = privacySections()
    val coroutineScope = rememberCoroutineScope()
    val requesters = remember(sections.size) { List(sections.size) { BringIntoViewRequester() } }

    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is PrivacyEffect.ScrollToSection -> {
                coroutineScope.launch {
                    requesters.getOrNull(effect.index)?.bringIntoView()
                }
            }

            is PrivacyEffect.OpenWhatsApp -> {
                runCatching { uriHandler.openUri(effect.url) }
            }

            is PrivacyEffect.DialHotline -> {
                runCatching { uriHandler.openUri(effect.uri) }
            }
        }
    }

    PrivacyContent(
        state = state,
        onIntent = viewModel::onIntent,
        onBack = onBack,
        sections = sections,
        requesters = requesters
    )
}

/**
 * Stateless content for the Privacy Policy screen.
 */
@Composable
internal fun PrivacyContent(
    state: PrivacyState,
    onIntent: (PrivacyIntent) -> Unit,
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
                title = stringResource(R.string.screen_privacy),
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
                title = stringResource(R.string.privacy_title),
                lastUpdated = stringResource(R.string.privacy_last_updated)
            )

            LegalSummaryCard(
                summaryTitle = stringResource(R.string.privacy_summary_title),
                points = listOf(
                    stringResource(R.string.privacy_summary_1),
                    stringResource(R.string.privacy_summary_2),
                    stringResource(R.string.privacy_summary_3),
                    stringResource(R.string.privacy_summary_4)
                )
            )

            LegalContentsCard(
                contentsTitle = stringResource(R.string.privacy_contents_title),
                sections = sections,
                isExpanded = state.isContentsExpanded,
                onToggle = { onIntent(PrivacyIntent.ToggleContents) },
                onSectionClick = { onIntent(PrivacyIntent.SectionClicked(it)) }
            )

            LegalDocumentCard(
                sections = sections,
                supportQuestion = stringResource(R.string.privacy_support_question),
                onWhatsApp = { onIntent(PrivacyIntent.WhatsAppClicked) },
                onHotline = { onIntent(PrivacyIntent.HotlineClicked) },
                modifier = Modifier,
                requesters = requesters
            )
        }
    }
}

@Composable
private fun privacySections(): List<LegalSection> = listOf(
    LegalSection(
        id = "who",
        title = stringResource(R.string.privacy_section_1_title),
        paragraphs = listOf(stringResource(R.string.privacy_section_1_p1))
    ),
    LegalSection(
        id = "collect",
        title = stringResource(R.string.privacy_section_2_title),
        paragraphs = listOf(
            stringResource(R.string.privacy_section_2_p1),
            stringResource(R.string.privacy_section_2_p2),
            stringResource(R.string.privacy_section_2_p3),
            stringResource(R.string.privacy_section_2_p4),
            stringResource(R.string.privacy_section_2_p5),
            stringResource(R.string.privacy_section_2_p6),
            stringResource(R.string.privacy_section_2_p7),
            stringResource(R.string.privacy_section_2_p8),
            stringResource(R.string.privacy_section_2_p9)
        )
    ),
    LegalSection(
        id = "why",
        title = stringResource(R.string.privacy_section_3_title),
        paragraphs = listOf(
            stringResource(R.string.privacy_section_3_p1),
            stringResource(R.string.privacy_section_3_p2),
            stringResource(R.string.privacy_section_3_p3),
            stringResource(R.string.privacy_section_3_p4),
            stringResource(R.string.privacy_section_3_p5),
            stringResource(R.string.privacy_section_3_p6)
        )
    ),
    LegalSection(
        id = "share",
        title = stringResource(R.string.privacy_section_4_title),
        paragraphs = listOf(
            stringResource(R.string.privacy_section_4_p1),
            stringResource(R.string.privacy_section_4_p2),
            stringResource(R.string.privacy_section_4_p3),
            stringResource(R.string.privacy_section_4_p4),
            stringResource(R.string.privacy_section_4_p5),
            stringResource(R.string.privacy_section_4_p6)
        )
    ),
    LegalSection(
        id = "keep",
        title = stringResource(R.string.privacy_section_5_title),
        paragraphs = listOf(stringResource(R.string.privacy_section_5_p1))
    ),
    LegalSection(
        id = "rights",
        title = stringResource(R.string.privacy_section_6_title),
        paragraphs = listOf(
            stringResource(R.string.privacy_section_6_p1),
            stringResource(R.string.privacy_section_6_p2),
            stringResource(R.string.privacy_section_6_p3),
            stringResource(R.string.privacy_section_6_p4),
            stringResource(R.string.privacy_section_6_p5),
            stringResource(R.string.privacy_section_6_p6),
            stringResource(R.string.privacy_section_6_p7, SupportContacts.HOTLINE)
        )
    ),
    LegalSection(
        id = "security",
        title = stringResource(R.string.privacy_section_7_title),
        paragraphs = listOf(stringResource(R.string.privacy_section_7_p1))
    ),
    LegalSection(
        id = "kids",
        title = stringResource(R.string.privacy_section_8_title),
        paragraphs = listOf(stringResource(R.string.privacy_section_8_p1))
    ),
    LegalSection(
        id = "changes",
        title = stringResource(R.string.privacy_section_9_title),
        paragraphs = listOf(stringResource(R.string.privacy_section_9_p1))
    )
)

@DealPreviews
@Composable
private fun PrivacyContentPreview() {
    val sections = privacySections()
    DealPreviewSurface {
        PrivacyContent(
            state = PrivacyState(),
            onIntent = {},
            onBack = {},
            sections = sections,
            requesters = remember { List(sections.size) { BringIntoViewRequester() } }
        )
    }
}
