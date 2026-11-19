package com.korashigroup.deal.feature.swap.ui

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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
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
import com.korashigroup.deal.core.model.LocalizedText
import com.korashigroup.deal.core.model.Region
import com.korashigroup.deal.core.ui.CollectEffects
import com.korashigroup.deal.core.ui.unit.previewUnit
import com.korashigroup.deal.core.util.WebLinks
import com.korashigroup.deal.feature.swap.domain.MyUnit
import com.korashigroup.deal.feature.swap.domain.SwapMatch

/**
 * The bottom-bar Swap tab, after the iOS app (screenshots IMG_0951–0958) and the website's swap page: an intro, three
 * steps, "Your unit", "What do you want instead?" and the units whose owners want to swap, filtered and sorted on the
 * phone with the website's rules (`SwapMatching.kt`).
 */
@Composable
fun SwapScreen(
    onOpenUnit: (String) -> Unit,
    onOpenLogin: () -> Unit,
    onOpenThanks: (inquiryId: Int, unitId: String) -> Unit,
    viewModel: SwapViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current
    val uriHandler = LocalUriHandler.current
    val resources = LocalResources.current
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is SwapEffect.OpenUnit -> onOpenUnit(effect.unitId)

            SwapEffect.OpenLogin -> onOpenLogin()

            is SwapEffect.OpenThanks -> onOpenThanks(effect.inquiryId, effect.unitId)

            SwapEffect.OpenWhatsApp ->
                uriHandler.openUri(
                    WebLinks.whatsApp(resources.getString(R.string.swap_whatsapp_text))
                )

            is SwapEffect.ShowToast -> Toast.makeText(
                context,
                effect.messageRes,
                Toast.LENGTH_SHORT
            ).show()
        }
    }
    SwapContent(state, viewModel::onIntent)
}

@Composable
fun SwapContent(state: SwapState, onIntent: (SwapIntent) -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Column(
        modifier
            .fillMaxSize()
            .background(colors.paper)
    ) {
        // Page title under the app header; it stays put while the page scrolls, as on iOS.
        Text(
            stringResource(R.string.tab_swap),
            style = MaterialTheme.typography.titleLarge,
            color = colors.ink,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = DealSpacing.md)
        )
        HorizontalDivider(color = colors.line)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = DealSpacing.xxl),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
        ) {
            item(key = "intro") { SwapIntro() }
            item(key = "steps") { SwapSteps() }
            item(key = "form") { SwapFormCard(state, onIntent) }
            item(key = "units") { SwapUnits(state, onIntent) }
            // Room for the floating support buttons over the last card.
            item(key = "bottom-space") {
                Spacer(Modifier.height(DealSize.floatingButton + DealSpacing.xxl))
            }
        }
    }
    SwapRequestSheetHost(state, onIntent)
}

@DealPreviews
@Composable
private fun SwapContentPreview() {
    val unit = previewUnit
    DealPreviewSurface {
        SwapContent(
            SwapState(
                isLoading = false,
                mine = MyUnit(paid = 1_500_000, monthly = 55_000),
                regions = listOf(
                    Region(1, LocalizedText("القاهرة", "Cairo")),
                    Region(2, LocalizedText("الجيزة", "Giza"))
                ),
                types = listOf(LocalizedText("شقة", "Apartment"), LocalizedText("مكتب", "Office")),
                matches = listOf(SwapMatch(unit, difference = 250_000, monthlyChange = -12_000))
            ),
            onIntent = {}
        )
    }
}
