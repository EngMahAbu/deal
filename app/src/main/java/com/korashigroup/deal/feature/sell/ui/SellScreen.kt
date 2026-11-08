package com.korashigroup.deal.feature.sell.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.ui.CollectEffects
import com.korashigroup.deal.core.util.WebLinks

// Position of the form card in the list (intro, points, arrears note, form), for Next and step changes to scroll to.
private const val FORM_INDEX = 3

/**
 * The bottom-bar Sell tab, after the iOS app (screenshots IMG_0947–0950) and the website's sell page: an intro,
 * three selling points, the arrears note, the four-step form, "What you'll get back" and "What happens next?".
 */
@Composable
fun SellScreen(
    onOpenRules: () -> Unit,
    onOpenTerms: () -> Unit,
    onOpenSellRequests: () -> Unit,
    onOpenLogin: () -> Unit = {},
    viewModel: SellViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val uriHandler = LocalUriHandler.current
    val resources = LocalResources.current
    val context = LocalContext.current
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            SellEffect.OpenLogin -> onOpenLogin()

            SellEffect.ScrollToForm -> listState.animateScrollToItem(FORM_INDEX)

            SellEffect.OpenWhatsApp ->
                uriHandler.openUri(
                    WebLinks.whatsApp(resources.getString(R.string.sell_whatsapp_text))
                )

            SellEffect.OpenRules -> onOpenRules()

            SellEffect.OpenTerms -> onOpenTerms()

            SellEffect.OpenSellRequests -> onOpenSellRequests()

            is SellEffect.CopyCode -> {
                val clipboard = context.getSystemService(ClipboardManager::class.java)
                clipboard.setPrimaryClip(ClipData.newPlainText(effect.code, effect.code))
                Toast.makeText(context, R.string.sell_sent_copied, Toast.LENGTH_SHORT).show()
            }
        }
    }
    SellContent(state, viewModel::onIntent, listState = listState)
}

@Composable
fun SellContent(
    state: SellState,
    onIntent: (SellIntent) -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState()
) {
    val colors = DealTheme.colors
    Column(
        modifier
            .fillMaxSize()
            .background(colors.paper)
    ) {
        // Page title under the app header; it stays put while the page scrolls, as on iOS.
        Text(
            stringResource(R.string.tab_sell),
            style = MaterialTheme.typography.titleLarge,
            color = colors.ink,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = DealSpacing.md)
        )
        HorizontalDivider(color = colors.line)
        if (state.sent != null) {
            SellSentContent(state.sent, onIntent)
            return@Column
        }
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = DealSpacing.pageHorizontal,
                vertical = DealSpacing.xxl
            ),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
        ) {
            item(key = "intro") { SellIntro() }
            item(key = "points") { SellPoints() }
            item(key = "arrears") { ArrearsNote() }
            if (state.user == null) {
                item(key = "signed-out") {
                    SignedOutSellCard(onLogin = { onIntent(SellIntent.LoginClicked) })
                }
            } else {
                item(key = "form") { SellFormCard(state, onIntent) }
                item(key = "get-back") { GetBackCard(state.money.payout) }
                item(key = "next-steps") { NextStepsNote() }
            }
            // Room for the floating support buttons over the last card.
            item(key = "bottom-space") {
                Spacer(Modifier.height(DealSize.floatingButton + DealSpacing.xxl))
            }
        }
    }
    SellSheetHost(state, onIntent)
}

@DealPreviews
@Composable
private fun SellContentSignedInPreview() {
    DealPreviewSurface {
        SellContent(
            SellState(
                user = com.korashigroup.deal.core.model.User(
                    id = "1",
                    fullName = "Ahmed",
                    phone = "01000000000",
                    email = null,
                    roleCode = 1,
                    isPhoneVerified = true,
                    avatarUrl = null
                ),
                ownerName = "Ahmed",
                missing = listOf(SellMissing.Mobile)
            ),
            onIntent = {}
        )
    }
}

@DealPreviews
@Composable
private fun SellContentSignedOutPreview() {
    DealPreviewSurface {
        SellContent(
            SellState(user = null),
            onIntent = {}
        )
    }
}
