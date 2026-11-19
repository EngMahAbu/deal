package com.korashigroup.deal.feature.inquiries.ui

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealButton
import com.korashigroup.deal.core.designsystem.component.DealButtonVariant
import com.korashigroup.deal.core.designsystem.component.DealTopBar
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.ui.CollectEffects
import com.korashigroup.deal.core.ui.unit.previewUnit
import com.korashigroup.deal.core.util.SupportContacts
import com.korashigroup.deal.feature.home.ui.HOME_CTA_IMAGE

private val KeysImageHeight = 160.dp

/**
 * The confirmation after a request is sent, as the website's `#thanks/:kind` page (component `R5`): a check, a
 * title and subtitle per kind, the kind's card, "What happens next", and the kind's buttons.
 */
@Composable
fun ThanksScreen(
    onBack: () -> Unit,
    onOpenBuy: () -> Unit,
    onOpenSell: () -> Unit,
    onOpenHome: () -> Unit,
    onOpenSellRequest: (code: String) -> Unit,
    onOpenSwap: () -> Unit,
    onOpenUnit: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ThanksViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val whatsAppMessage = whatsAppMessage(state)

    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            ThanksEffect.OpenBuy -> onOpenBuy()

            ThanksEffect.OpenSell -> onOpenSell()

            ThanksEffect.OpenHome -> onOpenHome()

            is ThanksEffect.OpenSellRequest -> onOpenSellRequest(effect.code)

            ThanksEffect.OpenSwap -> onOpenSwap()

            is ThanksEffect.OpenUnit -> onOpenUnit(effect.unitId)

            ThanksEffect.OpenWhatsApp -> uriHandler.openUri(
                SupportContacts.whatsAppUrl(whatsAppMessage)
            )

            is ThanksEffect.CopyCode -> context.getSystemService(ClipboardManager::class.java)
                ?.setPrimaryClip(ClipData.newPlainText(effect.code, effect.code))
        }
    }

    ThanksContent(
        state = state,
        onIntent = viewModel::onIntent,
        onBack = onBack,
        modifier = modifier
    )
}

/** The website sends "About request <code>" for a sell request; the app also names the inquiry when it has one. */
@Composable
private fun whatsAppMessage(state: ThanksState): String {
    val code = state.referenceCode
    val id = state.inquiryId
    return when {
        state.kind == ThanksKind.SELL && code != null -> stringResource(
            R.string.thanks_whatsapp_msg_request,
            code
        )

        state.kind == ThanksKind.VIEWING && code != null && id != null ->
            stringResource(R.string.thanks_whatsapp_msg_viewing, code, id)

        id != null -> stringResource(R.string.thanks_whatsapp_msg_generic, id)

        else -> stringResource(R.string.contact_whatsapp_prefill)
    }
}

@Composable
internal fun ThanksContent(
    state: ThanksState,
    onIntent: (ThanksIntent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val kind = state.kind
    val steps = thanksSteps(kind)

    Column(
        modifier
            .fillMaxSize()
            .background(colors.paper)
    ) {
        DealTopBar(title = "", onBack = onBack)

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = DealSpacing.lg)
        ) {
            Column(
                Modifier.padding(horizontal = DealSpacing.pageHorizontal),
                verticalArrangement = Arrangement.spacedBy(DealSpacing.xxl)
            ) {
                ThanksHeader(kind)

                val code = state.referenceCode
                if (kind == ThanksKind.SELL && code != null) {
                    RequestNumberCard(
                        code = code,
                        copied = state.copied,
                        onCopy = { onIntent(ThanksIntent.CopyCodeClicked) }
                    )
                }
                state.unit?.let { unit ->
                    when (kind) {
                        ThanksKind.VIEWING ->
                            ViewingUnitCard(unit, onOpenUnit = {
                                onIntent(ThanksIntent.UnitClicked(unit.id))
                            })

                        ThanksKind.SWAP ->
                            SwapUnitCard(unit, onClick = {
                                onIntent(ThanksIntent.UnitClicked(unit.id))
                            })

                        else -> Unit
                    }
                }

                if (steps.isNotEmpty()) {
                    if (kind == ThanksKind.SELL || kind == ThanksKind.STATEMENT ||
                        kind == ThanksKind.SWAP
                    ) {
                        AsyncImage(
                            model = HOME_CTA_IMAGE,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(KeysImageHeight)
                                .clip(RoundedCornerShape(DealRadius.card))
                                .background(colors.line)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xl)) {
                        Text(
                            stringResource(R.string.thanks_next_steps),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.ink
                        )
                        ThanksSteps(steps)
                    }
                }

                ThanksActions(kind, onIntent)
            }

            if (kind == ThanksKind.VIEWING && state.suggestions.isNotEmpty()) {
                Spacer(Modifier.height(DealSpacing.xxxl + DealSpacing.xxl))
                ThanksSuggestions(state.suggestions, onOpenUnit = {
                    onIntent(ThanksIntent.UnitClicked(it))
                })
            }
            Spacer(Modifier.height(DealSpacing.xxxl))
        }
    }
}

@Composable
private fun ThanksHeader(kind: ThanksKind) {
    val colors = DealTheme.colors
    val (title, subtitle) = when (kind) {
        ThanksKind.SELL -> R.string.thanks_title_sell to R.string.thanks_sub_sell
        ThanksKind.VIEWING -> R.string.thanks_title_viewing to R.string.thanks_sub_viewing
        ThanksKind.STATEMENT -> R.string.thanks_title_statement to R.string.thanks_sub_statement
        ThanksKind.SWAP -> R.string.thanks_title_swap to R.string.thanks_sub_swap
        ThanksKind.ALERT -> R.string.thanks_title_alert to R.string.thanks_sub_alert
        ThanksKind.CONTACT -> R.string.thanks_title_contact to R.string.thanks_sub_contact
    }
    Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
        Box(
            Modifier
                .size(DealSize.headerButton + DealSpacing.xl)
                .clip(CircleShape)
                .background(colors.brand),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                DealIcons.Check,
                contentDescription = null,
                tint = colors.onBrand,
                modifier = Modifier.size(DealSize.iconLarge + DealSpacing.sm)
            )
        }
        Text(
            stringResource(title),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = colors.ink,
            modifier = Modifier.padding(top = DealSpacing.md)
        )
        Text(
            stringResource(subtitle),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Normal,
            color = colors.inkSoft
        )
    }
}

/** The kind's main button(s), then "In a hurry? WhatsApp us" for every kind, as on the website. */
@Composable
private fun ThanksActions(kind: ThanksKind, onIntent: (ThanksIntent) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
        when (kind) {
            ThanksKind.SELL -> {
                DealButton(
                    text = stringResource(R.string.thanks_complete_details),
                    onClick = { onIntent(ThanksIntent.CompleteDetailsClicked) },
                    leadingIcon = DealIcons.ClipboardList,
                    modifier = Modifier.fillMaxWidth()
                )
                DealButton(
                    text = stringResource(R.string.thanks_swap_instead),
                    onClick = { onIntent(ThanksIntent.SwapInsteadClicked) },
                    variant = DealButtonVariant.Accent,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            ThanksKind.VIEWING, ThanksKind.ALERT, ThanksKind.SWAP -> DealButton(
                text = stringResource(R.string.thanks_keep_browsing),
                onClick = { onIntent(ThanksIntent.BrowseClicked) },
                leadingIcon = DealIcons.Search,
                modifier = Modifier.fillMaxWidth()
            )

            ThanksKind.STATEMENT -> DealButton(
                text = stringResource(R.string.thanks_list_now),
                onClick = { onIntent(ThanksIntent.ListUnitClicked) },
                leadingIcon = DealIcons.ClipboardList,
                modifier = Modifier.fillMaxWidth()
            )

            ThanksKind.CONTACT -> DealButton(
                text = stringResource(R.string.thanks_home),
                onClick = { onIntent(ThanksIntent.HomeClicked) },
                leadingIcon = DealIcons.Home,
                modifier = Modifier.fillMaxWidth()
            )
        }
        DealButton(
            text = stringResource(R.string.thanks_whatsapp),
            onClick = { onIntent(ThanksIntent.WhatsAppClicked) },
            variant = DealButtonVariant.Accent,
            leadingIcon = DealIcons.MessageCircle,
            modifier = Modifier.fillMaxWidth()
        )
        if (kind == ThanksKind.SELL) {
            Text(
                stringResource(R.string.thanks_sell_note),
                style = MaterialTheme.typography.bodyMedium,
                color = DealTheme.colors.muted
            )
        }
    }
}

@DealPreviews
@Composable
private fun ThanksViewingPreview() {
    DealPreviewSurface {
        ThanksContent(
            state = ThanksState(
                kind = ThanksKind.VIEWING,
                inquiryId = "9482",
                referenceCode = "WHD-PH-0284",
                unit = previewUnit,
                suggestions = listOf(previewUnit.copy(id = "2"), previewUnit.copy(id = "3"))
            ),
            onIntent = {},
            onBack = {}
        )
    }
}

@DealPreviews
@Composable
private fun ThanksSellPreview() {
    DealPreviewSurface {
        ThanksContent(
            state = ThanksState(kind = ThanksKind.SELL, referenceCode = "SR-20481"),
            onIntent = {},
            onBack = {}
        )
    }
}

@DealPreviews
@Composable
private fun ThanksAlertPreview() {
    DealPreviewSurface {
        ThanksContent(state = ThanksState(kind = ThanksKind.ALERT), onIntent = {}, onBack = {})
    }
}
