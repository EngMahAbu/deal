package com.korashigroup.deal.feature.units.ui.detail

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.ErrorState
import com.korashigroup.deal.core.designsystem.component.LoadingIndicator
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.model.cashRequired
import com.korashigroup.deal.core.model.monthlyInstallment
import com.korashigroup.deal.core.model.sellerDiscount
import com.korashigroup.deal.core.ui.CollectEffects
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.ui.compactAmount
import com.korashigroup.deal.core.ui.messageRes
import com.korashigroup.deal.core.ui.unit.previewUnit
import com.korashigroup.deal.core.util.WebLinks

/**
 * Unit detail, after the iOS app (screenshots IMG_1070–1077): it sits under the app header with the bottom bar
 * showing, and its top bar names the tab it came from ("‹ Buy").
 *
 * @param backLabel the tab to go back to, or null to show the arrow alone (e.g. from another unit).
 * @param offerPanel the make-offer panel, shown under the price card on negotiable units. It belongs to the offers
 * feature, so the navigation hands it in.
 */
@Composable
fun UnitDetailScreen(
    backLabel: String?,
    onBack: () -> Unit,
    onOpenUnit: (String) -> Unit,
    onOpenVerify: (String?) -> Unit,
    onOpenSell: () -> Unit,
    onOpenOffers: () -> Unit = {},
    onOpenCompare: () -> Unit = {},
    onOpenBuyerRules: () -> Unit = {},
    onOpenLogin: () -> Unit,
    onOpenThanks: (inquiryId: Int, unitId: String, unitCode: String?) -> Unit = { _, _, _ -> },
    offerPanel: @Composable (Modifier) -> Unit = {},
    viewModel: UnitDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val resources = LocalResources.current
    val language = appLanguage()
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is UnitDetailEffect.OpenUnit -> onOpenUnit(effect.unitId)

            is UnitDetailEffect.OpenVerify -> onOpenVerify(effect.code)

            UnitDetailEffect.OpenSell -> onOpenSell()

            UnitDetailEffect.OpenOffers -> onOpenOffers()

            UnitDetailEffect.OpenCompare -> onOpenCompare()

            UnitDetailEffect.OpenBuyerRules -> onOpenBuyerRules()

            is UnitDetailEffect.OpenWhatsApp -> {
                val message = if (effect.viewing) {
                    R.string.unit_detail_viewing_text
                } else {
                    R.string.unit_detail_whatsapp_text
                }
                val text = resources.getString(
                    message,
                    effect.unit.compound.get(language),
                    effect.unit.codeForDisplay
                )
                uriHandler.openUri(WebLinks.whatsApp(text))
            }

            is UnitDetailEffect.ShareUnit -> {
                val unit = effect.unit

                val text = resources.getString(
                    R.string.unit_detail_share_text,
                    unit.compound.get(language),
                    compactAmount(resources, unit.cashRequired),
                    compactAmount(resources, unit.monthlyInstallment),
                    WebLinks.unit(unit.id)
                )
                val send = Intent(Intent.ACTION_SEND)
                    .setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, text)
                context.startActivity(Intent.createChooser(send, null))
            }

            UnitDetailEffect.OpenLogin -> onOpenLogin()

            is UnitDetailEffect.OpenThanks -> onOpenThanks(
                effect.inquiryId,
                effect.unitId,
                effect.unitCode
            )

            is UnitDetailEffect.ShowToast -> Toast.makeText(
                context,
                effect.messageRes,
                Toast.LENGTH_SHORT
            ).show()
        }
    }
    Box(Modifier.fillMaxSize()) {
        UnitDetailContent(state, backLabel, onBack, viewModel::onIntent, offerPanel = offerPanel)
        SnackbarHost(
            snackbarHostState,
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = DealSize.floatingButton + DealSpacing.xxl)
        )
    }
}

@Composable
fun UnitDetailContent(
    state: UnitDetailState,
    backLabel: String?,
    onBack: () -> Unit,
    onIntent: (UnitDetailIntent) -> Unit,
    modifier: Modifier = Modifier,
    offerPanel: @Composable (Modifier) -> Unit = {}
) {
    val language = appLanguage()
    Column(
        modifier
            .fillMaxSize()
            .background(DealTheme.colors.paper)
    ) {
        UnitDetailTopBar(
            unit = state.unit,
            onBack = onBack
        )
        val unit = state.unit
        when {
            unit != null -> {
                UnitDetailBody(unit, state, onIntent, offerPanel)
                if (state.bookingForm != null) {
                    ViewingBookingBottomSheet(
                        form = state.bookingForm,
                        unit = unit,
                        onIntent = onIntent
                    )
                }
            }

            state.error != null -> ErrorState(
                message = stringResource(state.error.messageRes()),
                onRetry = { onIntent(UnitDetailIntent.Retry) }
            )

            else -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                LoadingIndicator()
            }
        }
    }
}

@Composable
private fun UnitDetailBody(
    unit: UnitListing,
    state: UnitDetailState,
    onIntent: (UnitDetailIntent) -> Unit,
    offerPanel: @Composable (Modifier) -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = DealSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        val page = Modifier.padding(horizontal = DealSpacing.pageHorizontal)
        UnitHeader(
            unit = unit,
            saved = unit.id in state.savedIds,
            onIntent = onIntent,
            modifier = page
        )
        PhotoGallery(
            images = unit.images,
            selected = state.photoIndex,
            onIntent = onIntent,
            modifier = page,
            discount = unit.sellerDiscount
        )
        UnitSpecsGrid(unit, page)
        PriceCard(unit, onIntent, page)
        // The website shows it only on negotiable units; it hides itself while loading
        // or when it has nothing.
        if (unit.terms.negotiable) offerPanel(page)
        TrustCard(page)
        OwnUnitLink(onClick = { onIntent(UnitDetailIntent.OwnUnitClicked) }, modifier = page)
        TheNumbersCard(unit, page)
        SavingsCard(unit, page)
        WeveCheckedCard(unit, page)
        PaymentPlanCard(unit, page)
        DuesCard(unit, onIntent, page)
        AboutSection(unit, page)
        CompareProjectBanner(
            unit = unit,
            otherUnitsCount = state.projectOtherUnitsCount,
            lowestCash = state.projectLowestCash,
            onCompareClick = { onIntent(UnitDetailIntent.CompareProjectClicked) },
            modifier = page
        )
        SimilarUnits(state.similar, state.savedIds, state.compareIds, onIntent)
        // Room for the floating support buttons over the last section.
        Spacer(Modifier.height(DealSize.floatingButton + DealSpacing.lg))
    }
}

/** Breadcrumb navigation matching website: "← Units / [Region] / [SubArea] / [Compound]". */
@Composable
private fun UnitDetailTopBar(unit: UnitListing?, onBack: () -> Unit) {
    val colors = DealTheme.colors
    val language = appLanguage()
    Column(Modifier.background(colors.paper)) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = DealSize.buttonHeight)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = DealSpacing.md, vertical = DealSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
        ) {
            Row(
                Modifier
                    .clip(RoundedCornerShape(DealRadius.md))
                    .clickable(role = Role.Button, onClick = onBack)
                    .padding(vertical = DealSpacing.xs, horizontal = DealSpacing.xxs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
            ) {
                Icon(
                    DealIcons.ArrowBack,
                    contentDescription = stringResource(R.string.action_back),
                    tint = colors.brand,
                    modifier = Modifier.size(DealSize.iconMedium)
                )
                Text(
                    stringResource(R.string.unit_detail_nav_units),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.brand
                )
            }
            if (unit != null) {
                val region = unit.place.region.get(language)
                val subArea = unit.place.subArea.get(language).ifBlank {
                    unit.place.district.get(language)
                }
                val compound = unit.compound.get(language)

                if (region.isNotBlank()) {
                    Text("/", style = MaterialTheme.typography.bodyMedium, color = colors.muted)
                    Text(region, style = MaterialTheme.typography.bodyMedium, color = colors.muted)
                }
                if (subArea.isNotBlank()) {
                    Text("/", style = MaterialTheme.typography.bodyMedium, color = colors.muted)
                    Text(subArea, style = MaterialTheme.typography.bodyMedium, color = colors.muted)
                }
                if (compound.isNotBlank()) {
                    Text("/", style = MaterialTheme.typography.bodyMedium, color = colors.muted)
                    Text(
                        compound,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.inkSoft,
                        maxLines = 1
                    )
                }
            }
        }
        HorizontalDivider(color = colors.line)
    }
}

/** The code buyers can check on the Verify page; units without one fall back to their public code. */
internal val UnitListing.codeForDisplay: String
    get() = verification.code?.takeIf { it.isNotBlank() } ?: publicCode

@DealPreviews
@Composable
private fun UnitDetailContentPreview() {
    DealTheme {
        UnitDetailContent(
            state = UnitDetailState(isLoading = false, unit = previewUnit),
            backLabel = "Buy",
            onBack = {},
            onIntent = {}
        )
    }
}
