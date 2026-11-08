package com.korashigroup.deal.feature.verify.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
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
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealBadge
import com.korashigroup.deal.core.designsystem.component.DealBadgeType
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
import com.korashigroup.deal.core.model.LocalizedText
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.model.UnitVerificationResult
import com.korashigroup.deal.core.model.VerificationCheck
import com.korashigroup.deal.core.model.cashRequired
import com.korashigroup.deal.core.model.monthlyInstallment
import com.korashigroup.deal.core.ui.CollectEffects
import com.korashigroup.deal.core.ui.SupportCallDialog
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.ui.unit.previewUnit
import com.korashigroup.deal.core.util.SupportContacts
import com.korashigroup.deal.core.util.formatNumber
import kotlin.math.roundToLong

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
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    var showSupportDialog by rememberSaveable { mutableStateOf(false) }

    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is VerifyUnitEffect.OpenUnit -> onOpenUnit(effect.unitId)

            is VerifyUnitEffect.ShowToast -> {
                Toast.makeText(context, effect.messageRes, Toast.LENGTH_SHORT).show()
            }

            VerifyUnitEffect.OpenSupport -> {
                showSupportDialog = true
            }
        }
    }

    if (showSupportDialog) {
        SupportCallDialog(
            onCall = {
                showSupportDialog = false
                uriHandler.openUri(SupportContacts.HOTLINE_DIAL_URI)
            },
            onDismiss = { showSupportDialog = false }
        )
    }

    VerifyUnitContent(
        state = state,
        onClose = onClose,
        onIntent = viewModel::onIntent
    )
}

/**
 * Stateless content for unit verification.
 */
@Composable
fun VerifyUnitContent(
    state: VerifyUnitState,
    onClose: () -> Unit,
    onIntent: (VerifyUnitIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val language = appLanguage()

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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(DealSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
        ) {
            // Header card
            item(key = "header") {
                VerifyHeaderCard()
            }

            // Input card with LTR text field
            item(key = "search_box") {
                VerifyInputCard(
                    query = state.query,
                    isLoading = state.isLoading,
                    hasEmptyError = state.emptyQueryError,
                    onQueryChange = { onIntent(VerifyUnitIntent.QueryChanged(it)) },
                    onVerifyClick = { onIntent(VerifyUnitIntent.VerifyClicked) },
                    onClearClick = { onIntent(VerifyUnitIntent.ClearClicked) }
                )
            }

            // Loading indicator
            if (state.isLoading) {
                item(key = "loading") {
                    VerifyLoadingCard()
                }
            }

            // Error card with retry
            if (state.error != null && !state.isLoading) {
                item(key = "error") {
                    VerifyErrorCard(
                        onRetry = { onIntent(VerifyUnitIntent.Retry) }
                    )
                }
            }

            // Verification result
            val result = state.result
            if (result != null && !state.isLoading) {
                item(key = "result") {
                    if (result.found && result.verified) {
                        VerifySuccessCard(
                            result = result,
                            language = language,
                            onOpenUnit = { unitId ->
                                onIntent(VerifyUnitIntent.UnitClicked(unitId))
                            }
                        )
                    } else {
                        VerifyNotFoundCard(
                            code = result.code,
                            onContactSupport = {
                                onIntent(VerifyUnitIntent.ContactSupportClicked)
                            }
                        )
                    }
                }
            }

            // Trust pillars (shown when no result or as footer guidance)
            if (state.result == null && !state.isLoading) {
                item(key = "pillars") {
                    VerifyPillarsSection()
                }
            }

            // Bottom breathing room
            item(key = "bottom_space") {
                Spacer(Modifier.height(DealSpacing.xl))
            }
        }
    }
}

@Composable
private fun VerifyHeaderCard(modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xxxl))
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(DealRadius.lg))
                    .background(colors.brandSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = DealIcons.ShieldCheck,
                    contentDescription = null,
                    tint = colors.brand,
                    modifier = Modifier.size(DealSize.iconLarge)
                )
            }
            Text(
                text = stringResource(R.string.home_verify_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.brandInk
            )
        }
        Text(
            text = stringResource(R.string.verify_unit_header_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.muted
        )
    }
}

@Composable
private fun VerifyInputCard(
    query: String,
    isLoading: Boolean,
    hasEmptyError: Boolean,
    onQueryChange: (String) -> Unit,
    onVerifyClick: () -> Unit,
    onClearClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xxxl))
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        Text(
            text = stringResource(R.string.verify_unit_code_label),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = colors.ink
        )

        // LTR styled input field for codes (e.g. WHD-PH-8821)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(DealRadius.lg),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Ascii,
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(
                    onSearch = { onVerifyClick() }
                ),
                placeholder = {
                    Text(
                        text = stringResource(R.string.verify_unit_code_placeholder),
                        color = colors.muted
                    )
                },
                textStyle = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = colors.ink,
                    textDirection = TextDirection.Ltr
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (hasEmptyError) colors.danger else colors.brand,
                    unfocusedBorderColor = if (hasEmptyError) colors.danger else colors.line,
                    focusedContainerColor = colors.surface,
                    unfocusedContainerColor = colors.surface
                ),
                trailingIcon = {
                    if (query.isNotBlank()) {
                        IconButton(onClick = onClearClick) {
                            Icon(
                                imageVector = DealIcons.Close,
                                contentDescription = stringResource(
                                    R.string.verify_unit_action_clear
                                ),
                                tint = colors.muted,
                                modifier = Modifier.size(DealSize.iconMedium)
                            )
                        }
                    } else {
                        Icon(
                            imageVector = DealIcons.Search,
                            contentDescription = null,
                            tint = colors.muted,
                            modifier = Modifier.size(DealSize.iconMedium)
                        )
                    }
                }
            )
        }

        if (hasEmptyError) {
            Text(
                text = stringResource(R.string.verify_unit_error_empty_code),
                style = MaterialTheme.typography.bodySmall,
                color = colors.danger
            )
        } else {
            Text(
                text = stringResource(R.string.verify_unit_code_helper),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
        }

        DealButton(
            text = stringResource(R.string.verify_unit_action_verify),
            onClick = onVerifyClick,
            modifier = Modifier.fillMaxWidth(),
            variant = DealButtonVariant.Primary,
            loading = isLoading,
            enabled = query.isNotBlank() && !isLoading,
            leadingIcon = DealIcons.ShieldCheck
        )
    }
}

@Composable
private fun VerifyLoadingCard(modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xxxl))
            .padding(DealSpacing.xl),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(DealSize.iconLarge),
            color = colors.brand,
            strokeWidth = 3.dp
        )
        Text(
            text = stringResource(R.string.verify_unit_loading),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.ink
        )
    }
}

@Composable
private fun VerifyErrorCard(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.dangerSoft.copy(alpha = 0.5f))
            .border(
                BorderStroke(DealSize.border, colors.danger),
                RoundedCornerShape(DealRadius.xxxl)
            )
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.error_unknown),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.danger,
            textAlign = TextAlign.Center
        )
        DealButton(
            text = stringResource(R.string.action_retry),
            onClick = onRetry,
            variant = DealButtonVariant.Ghost
        )
    }
}

@Composable
private fun VerifySuccessCard(
    result: UnitVerificationResult,
    language: String,
    onOpenUnit: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.surface)
            .border(BorderStroke(1.5.dp, colors.success), RoundedCornerShape(DealRadius.xxxl))
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        // Badges and code header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DealBadge(
                text = stringResource(R.string.verify_unit_success_badge),
                type = DealBadgeType.Verified,
                icon = DealIcons.ShieldCheck
            )
            Surface(
                color = colors.brandSoft,
                shape = RoundedCornerShape(DealRadius.sm)
            ) {
                Text(
                    text = result.code,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.brand,
                    modifier = Modifier.padding(
                        horizontal = DealSpacing.sm,
                        vertical = DealSpacing.xxs
                    )
                )
            }
        }

        Text(
            text = stringResource(R.string.verify_unit_success_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.ink
        )

        Text(
            text = stringResource(R.string.verify_unit_success_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.muted
        )

        HorizontalDivider(color = colors.line)

        // Verification checks list
        Text(
            text = stringResource(R.string.verify_unit_checks_title),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = colors.brandInk
        )

        val checksToShow = if (result.checks.isNotEmpty()) {
            result.checks.map { it.defaultLabel.get(language) }
        } else {
            listOf(
                stringResource(R.string.verify_unit_check_contract),
                stringResource(R.string.verify_unit_check_payments),
                stringResource(R.string.verify_unit_check_no_overprice)
            )
        }

        checksToShow.forEach { checkText ->
            CheckRow(text = checkText)
        }

        // Unit summary if attached
        val unit = result.unit
        if (unit != null) {
            HorizontalDivider(color = colors.line)
            UnitSummarySection(unit = unit, language = language)
            DealButton(
                text = stringResource(R.string.verify_unit_action_open_unit),
                onClick = { onOpenUnit(unit.id) },
                modifier = Modifier.fillMaxWidth(),
                variant = DealButtonVariant.Primary,
                trailingIcon = DealIcons.ArrowForward
            )
        }
    }
}

@Composable
private fun CheckRow(text: String, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(colors.successSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = DealIcons.Check,
                contentDescription = null,
                tint = colors.success,
                modifier = Modifier.size(DealSize.iconSmall)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = colors.ink
        )
    }
}

@Composable
private fun UnitSummarySection(unit: UnitListing, language: String, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val cash = formatNumber(unit.cashRequired)
    val monthly = formatNumber(unit.monthlyInstallment)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xl))
            .background(colors.paper)
            .padding(DealSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        Text(
            text = unit.title.get(language),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.ink,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "${unit.developer.get(language)} · ${unit.compound.get(language)}",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.muted
        )
        Spacer(Modifier.height(DealSpacing.xs))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)
        ) {
            Column {
                Text(
                    text = stringResource(R.string.unit_detail_cash_now),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.muted
                )
                Text(
                    text = "$cash ${stringResource(R.string.currency_egp)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.brand
                )
            }
            if (unit.monthlyInstallment > 0) {
                Column {
                    Text(
                        text = stringResource(R.string.unit_detail_monthly),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.muted
                    )
                    Text(
                        text = "$monthly ${stringResource(R.string.currency_egp)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.ink
                    )
                }
            }
        }
    }
}

@Composable
private fun VerifyNotFoundCard(
    code: String,
    onContactSupport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.surface)
            .border(BorderStroke(1.5.dp, colors.danger), RoundedCornerShape(DealRadius.xxxl))
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DealBadge(
                text = stringResource(R.string.verify_unit_not_found_badge),
                type = DealBadgeType.Rejected,
                icon = DealIcons.AlertTriangle
            )
            Surface(
                color = colors.dangerSoft,
                shape = RoundedCornerShape(DealRadius.sm)
            ) {
                Text(
                    text = code,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.danger,
                    modifier = Modifier.padding(
                        horizontal = DealSpacing.sm,
                        vertical = DealSpacing.xxs
                    )
                )
            }
        }

        Text(
            text = stringResource(R.string.verify_unit_not_found_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.danger
        )

        Text(
            text = stringResource(R.string.verify_unit_not_found_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.ink
        )

        DealButton(
            text = stringResource(R.string.verify_unit_action_contact_support),
            onClick = onContactSupport,
            modifier = Modifier.fillMaxWidth(),
            variant = DealButtonVariant.Ghost,
            leadingIcon = DealIcons.Headphones
        )
    }
}

@Composable
private fun VerifyPillarsSection(modifier: Modifier = Modifier) {
    val colors = DealTheme.colors

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Text(
            text = stringResource(R.string.verify_unit_pillars_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.brandInk
        )

        PillarCard(
            icon = DealIcons.FileText,
            title = stringResource(R.string.verify_unit_pillar_contract_title),
            description = stringResource(R.string.verify_unit_pillar_contract_desc)
        )
        PillarCard(
            icon = DealIcons.Landmark,
            title = stringResource(R.string.verify_unit_pillar_statement_title),
            description = stringResource(R.string.verify_unit_pillar_statement_desc)
        )
        PillarCard(
            icon = DealIcons.Ban,
            title = stringResource(R.string.verify_unit_pillar_safety_title),
            description = stringResource(R.string.verify_unit_pillar_safety_desc)
        )
    }
}

@Composable
private fun PillarCard(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xl))
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xl))
            .padding(DealSpacing.lg),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(DealRadius.md))
                .background(colors.brandSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.brand,
                modifier = Modifier.size(DealSize.iconMedium)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
        }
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
private fun VerifyUnitContentSuccessPreview() {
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
                        VerificationCheck("noOverprice", true)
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
