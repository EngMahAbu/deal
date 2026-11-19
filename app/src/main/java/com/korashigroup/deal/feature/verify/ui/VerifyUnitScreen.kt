package com.korashigroup.deal.feature.verify.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealButton
import com.korashigroup.deal.core.designsystem.component.DealTextField
import com.korashigroup.deal.core.designsystem.component.DealTopBar
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.model.UnitVerificationResult
import com.korashigroup.deal.core.model.VerificationCheck
import com.korashigroup.deal.core.ui.CollectEffects
import com.korashigroup.deal.core.ui.DealLogoText
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.ui.unit.previewUnit
import com.korashigroup.deal.core.util.SupportContacts

/** The website's 56px navy shield tile, 28px icon. */
private val HeroTileSize = 56.dp
private val HeroIconSize = 28.dp

/** The website's 112 × 96 unit photo in the found card. */
private val FoundImageWidth = 112.dp
private val FoundImageHeight = 96.dp

/**
 * Stateful entry point for the unit verification screen.
 */
@Composable
fun VerifyUnitScreen(
    onClose: () -> Unit,
    onOpenUnit: (String) -> Unit,
    viewModel: VerifyUnitViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val resources = LocalResources.current

    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is VerifyUnitEffect.OpenUnit -> onOpenUnit(effect.unitId)

            is VerifyUnitEffect.ReportOnWhatsApp -> uriHandler.openUri(
                SupportContacts.whatsAppUrl(
                    resources.getString(R.string.verify_unit_report_whatsapp_msg, effect.code)
                )
            )
        }
    }

    VerifyUnitContent(
        state = state,
        onClose = onClose,
        onIntent = viewModel::onIntent
    )
}

/**
 * Stateless content for unit verification, after the website's #verify page: navy shield tile, title, intro with
 * the DEAL badge, a code field beside "Check", then the spinner, server error, found card or not-found box.
 */
@Composable
fun VerifyUnitContent(
    state: VerifyUnitState,
    onClose: () -> Unit,
    onIntent: (VerifyUnitIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.paper,
        topBar = {
            DealTopBar(
                title = stringResource(R.string.screen_verify_unit),
                onBack = onClose
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = DealSpacing.pageHorizontal, vertical = DealSpacing.huge)
        ) {
            VerifyIntro()
            VerifyForm(
                query = state.query,
                onQueryChange = { onIntent(VerifyUnitIntent.QueryChanged(it)) },
                onCheck = { onIntent(VerifyUnitIntent.VerifyClicked) },
                modifier = Modifier.padding(top = DealSpacing.xxxl)
            )
            val resultModifier = Modifier.padding(top = DealSpacing.xxxl)
            val result = state.result
            val unit = result?.unit?.takeIf { result.found }
            when {
                state.isLoading -> VerifyLoading(resultModifier)

                state.error != null -> VerifyServerError(resultModifier)

                result != null && unit != null -> VerifyFoundCard(
                    result = result,
                    unit = unit,
                    onOpenUnit = { onIntent(VerifyUnitIntent.UnitClicked(unit.id)) },
                    modifier = resultModifier
                )

                result != null -> VerifyNotFoundCard(
                    onReport = { onIntent(VerifyUnitIntent.ContactSupportClicked) },
                    modifier = resultModifier
                )
            }
        }
    }
}

@Composable
private fun VerifyIntro() {
    val colors = DealTheme.colors
    Box(
        modifier = Modifier
            .size(HeroTileSize)
            .clip(RoundedCornerShape(DealRadius.xl))
            .background(colors.brand),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            DealIcons.ShieldCheck,
            contentDescription = null,
            tint = colors.onBrand,
            modifier = Modifier.size(HeroIconSize)
        )
    }
    Text(
        text = stringResource(R.string.verify_unit_title),
        style = MaterialTheme.typography.headlineMedium,
        color = colors.ink,
        modifier = Modifier.padding(top = DealSpacing.xl)
    )
    DealLogoText(
        text = stringResource(R.string.verify_unit_intro),
        style = MaterialTheme.typography.bodyLarge,
        color = colors.inkSoft,
        modifier = Modifier.padding(top = DealSpacing.md)
    )
}

/** The code field (typed left to right, kept on the right in Arabic) beside the navy "Check" button. */
@Composable
private fun VerifyForm(
    query: String,
    onQueryChange: (String) -> Unit,
    onCheck: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DealTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = "WHD-PH-8821",
            keyboardType = KeyboardType.Ascii,
            imeAction = ImeAction.Search,
            onImeAction = onCheck,
            ltrInput = true,
            textAlign = if (rtl) TextAlign.End else TextAlign.Start,
            modifier = Modifier.weight(1f)
        )
        DealButton(
            text = stringResource(R.string.verify_unit_action_check),
            onClick = onCheck,
            leadingIcon = DealIcons.Search,
            contentPadding = PaddingValues(horizontal = DealSpacing.xl),
            modifier = Modifier.height(DealSize.fieldHeight)
        )
    }
}

@Composable
private fun VerifyLoading(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = DealSpacing.huge),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(HeroIconSize),
            color = DealTheme.colors.muted
        )
    }
}

/** The website's plain red line when the server can't be reached; there is no retry button. */
@Composable
private fun VerifyServerError(modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Text(
        text = stringResource(R.string.verify_unit_error_server),
        style = MaterialTheme.typography.bodySmall,
        color = colors.danger,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xl))
            .background(colors.dangerSoft)
            .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.md)
    )
}

/**
 * The website's found card: a navy strip saying whether the review is done, the unit photo, compound, location and
 * code, the server's checks, "View the unit" and the reminder to match the developer's contract.
 */
@Composable
private fun VerifyFoundCard(
    result: UnitVerificationResult,
    unit: UnitListing,
    onOpenUnit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val language = appLanguage()
    val shape = RoundedCornerShape(DealRadius.card)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.brand)
                .padding(horizontal = DealSpacing.xl, vertical = DealSpacing.lg),
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                DealIcons.ShieldCheck,
                contentDescription = null,
                tint = colors.onBrand,
                modifier = Modifier.size(DealSize.iconLarge)
            )
            Text(
                text = stringResource(
                    if (result.verified) {
                        R.string.verify_unit_found_verified
                    } else {
                        R.string.verify_unit_found_pending
                    }
                ),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = colors.onBrand
            )
        }
        Row(
            modifier = Modifier.padding(DealSpacing.xl),
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)
        ) {
            AsyncImage(
                model = unit.images.firstOrNull(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(FoundImageWidth, FoundImageHeight)
                    .clip(RoundedCornerShape(DealRadius.xl))
                    .background(colors.line)
            )
            Column {
                Text(
                    text = unit.compound.get(language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = unit.place.location.get(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted
                )
                Text(
                    text = unit.verification.code ?: result.code,
                    style = MaterialTheme.typography.labelSmall.copy(
                        textDirection = TextDirection.Ltr
                    ),
                    color = colors.muted,
                    modifier = Modifier.padding(top = DealSpacing.xxxs)
                )
            }
        }
        if (result.checks.isNotEmpty()) {
            Column(
                modifier = Modifier.padding(
                    start = DealSpacing.xl,
                    end = DealSpacing.xl,
                    bottom = DealSpacing.sm
                ),
                verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
            ) {
                result.checks.forEach { check -> CheckRow(check, language) }
            }
        }
        DealButton(
            text = stringResource(R.string.verify_unit_action_view_unit),
            onClick = onOpenUnit,
            modifier = Modifier.padding(DealSpacing.xl)
        )
        Text(
            text = stringResource(R.string.verify_unit_found_note),
            style = MaterialTheme.typography.labelSmall,
            color = colors.muted,
            modifier = Modifier.padding(
                start = DealSpacing.xl,
                end = DealSpacing.xl,
                bottom = DealSpacing.xl
            )
        )
    }
}

/** A passed check gets the navy check circle, an open one the muted cross circle. */
@Composable
private fun CheckRow(check: VerificationCheck, language: String) {
    val colors = DealTheme.colors
    Row(
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            if (check.ok) DealIcons.CircleCheck else DealIcons.CircleX,
            contentDescription = null,
            tint = if (check.ok) colors.brand else colors.muted,
            modifier = Modifier.size(DealSize.iconMedium)
        )
        Text(
            text = check.defaultLabel.get(language),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.ink
        )
    }
}

/**
 * The website's "not found" box: light red with a 2px red border at 40%, a shield-alert title, the warning with the
 * DEAL badge inline, and "Tell us on WhatsApp" (navy) with the code in the message.
 */
@Composable
private fun VerifyNotFoundCard(onReport: () -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.card)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.dangerSoft)
            .border(BorderStroke(DealSize.border * 2, colors.danger.copy(alpha = 0.4f)), shape)
            .padding(DealSpacing.xl)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
        ) {
            Icon(
                DealIcons.ShieldAlert,
                contentDescription = null,
                tint = colors.danger,
                modifier = Modifier.size(DealSize.iconLarge)
            )
            Text(
                text = stringResource(R.string.verify_unit_not_found_title),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = colors.danger
            )
        }
        DealLogoText(
            text = stringResource(R.string.verify_unit_not_found_desc),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.inkSoft,
            modifier = Modifier.padding(top = DealSpacing.sm)
        )
        DealButton(
            text = stringResource(R.string.verify_unit_report_whatsapp),
            onClick = onReport,
            leadingIcon = DealIcons.MessageCircle,
            modifier = Modifier.padding(top = DealSpacing.lg)
        )
    }
}

@DealPreviews
@Composable
private fun VerifyUnitContentInitialPreview() {
    DealPreviewSurface {
        VerifyUnitContent(
            state = VerifyUnitState(query = "WHD-PH-8821"),
            onClose = {},
            onIntent = {}
        )
    }
}

@DealPreviews
@Composable
private fun VerifyUnitContentFoundPreview() {
    DealPreviewSurface {
        VerifyUnitContent(
            state = VerifyUnitState(
                query = "WHD-PH-8821",
                result = UnitVerificationResult(
                    found = true,
                    verified = true,
                    code = "WHD-PH-8821",
                    unit = previewUnit,
                    checks = listOf(
                        VerificationCheck("contract", true),
                        VerificationCheck("payments", true),
                        VerificationCheck("noOverprice", false)
                    )
                )
            ),
            onClose = {},
            onIntent = {}
        )
    }
}

@DealPreviews
@Composable
private fun VerifyUnitContentNotFoundPreview() {
    DealPreviewSurface {
        VerifyUnitContent(
            state = VerifyUnitState(
                query = "WHD-0000",
                result = UnitVerificationResult(
                    found = false,
                    verified = false,
                    code = "WHD-0000"
                )
            ),
            onClose = {},
            onIntent = {}
        )
    }
}
