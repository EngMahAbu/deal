package com.korashigroup.deal.feature.statement.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealButton
import com.korashigroup.deal.core.designsystem.component.DealButtonVariant
import com.korashigroup.deal.core.designsystem.component.DealTextField
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.ui.AmountTransformation
import com.korashigroup.deal.core.util.formatNumber

/**
 * Top value-proposition hero section matching the website's gradient banner.
 */
@Composable
internal fun StatementHeaderSection(modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val containerShape = RoundedCornerShape(DealRadius.xxl)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(containerShape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), containerShape)
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        // Unbiased advisory badge
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(DealRadius.pill))
                .background(colors.brandSoft)
                .border(
                    BorderStroke(DealSize.border, colors.brand.copy(alpha = 0.2f)),
                    RoundedCornerShape(DealRadius.pill)
                )
                .padding(horizontal = DealSpacing.md, vertical = DealSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
        ) {
            Icon(
                DealIcons.ShieldCheck,
                contentDescription = null,
                tint = colors.brand,
                modifier = Modifier.size(DealSize.iconSmall)
            )
            Text(
                text = stringResource(R.string.statement_badge_free),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = colors.brand
            )
        }

        // Title and subtitles
        Text(
            text = stringResource(R.string.statement_header_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = colors.ink
        )
        Text(
            text = stringResource(R.string.statement_header_subtitle_accent),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.accent
        )
        Text(
            text = stringResource(R.string.statement_header_description),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkSoft
        )

        // 3 Pillars
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
        ) {
            StatementPillarItem(
                icon = DealIcons.CircleX,
                iconTint = colors.warning,
                iconBg = colors.warningSoft,
                title = stringResource(R.string.statement_card_cancel_title),
                description = stringResource(R.string.statement_card_cancel_desc),
                modifier = Modifier.weight(1f)
            )
            StatementPillarItem(
                icon = DealIcons.Banknote,
                iconTint = colors.brand,
                iconBg = colors.brandSoft,
                title = stringResource(R.string.statement_card_sell_title),
                description = stringResource(R.string.statement_card_sell_desc),
                modifier = Modifier.weight(1f)
            )
            StatementPillarItem(
                icon = DealIcons.CircleCheck,
                iconTint = colors.accent,
                iconBg = colors.accentSoft,
                title = stringResource(R.string.statement_card_advice_title),
                description = stringResource(R.string.statement_card_advice_desc),
                modifier = Modifier.weight(1f)
            )
        }

        HorizontalDivider(color = colors.line.copy(alpha = 0.7f))

        // Trust & confidentiality footer
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
            ) {
                Box(
                    modifier = Modifier
                        .size(DealSize.iconMedium)
                        .clip(RoundedCornerShape(DealRadius.sm))
                        .background(colors.brand),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        DealIcons.Check,
                        contentDescription = null,
                        tint = colors.onBrand,
                        modifier = Modifier.size(DealSize.iconSmall)
                    )
                }
                Text(
                    text = stringResource(R.string.statement_no_commitment),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.ink
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
            ) {
                Icon(
                    DealIcons.Lock,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(DealSize.iconSmall)
                )
                Text(
                    text = stringResource(R.string.statement_confidential),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.accent
                )
                Text(
                    text = "·",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.muted
                )
                Text(
                    text = stringResource(R.string.statement_never_published),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkSoft
                )
            }
        }
    }
}

@Composable
private fun StatementPillarItem(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.lg)

    Column(
        modifier = modifier
            .clip(shape)
            .background(colors.paper)
            .border(BorderStroke(DealSize.border, colors.line), shape)
            .padding(DealSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(DealRadius.sm))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(DealSize.iconSmall)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = colors.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = description,
            style = MaterialTheme.typography.labelSmall,
            color = colors.inkSoft,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Live instant estimator comparing Developer Cancellation deduction vs DEAL Cash-in-Hand.
 */
@Composable
internal fun StatementEstimatorCard(state: StatementRequestState, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xl)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
            .padding(DealSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
            ) {
                Icon(
                    DealIcons.Banknote,
                    contentDescription = null,
                    tint = colors.brand,
                    modifier = Modifier.size(DealSize.iconMedium)
                )
                Text(
                    text = stringResource(R.string.statement_estimator_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.ink
                )
            }
            Text(
                text = stringResource(R.string.statement_estimator_badge),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.muted,
                modifier = Modifier
                    .clip(RoundedCornerShape(DealRadius.pill))
                    .background(colors.paper)
                    .padding(horizontal = DealSpacing.sm, vertical = DealSpacing.xs)
            )
        }

        if (state.isEstimatorValid) {
            val minFormatted = stringResource(
                R.string.price_egp,
                formatNumber(state.cancelRefundMin)
            )
            val maxFormatted = stringResource(
                R.string.price_egp,
                formatNumber(state.cancelRefundMax)
            )
            val cashFormatted = stringResource(
                R.string.price_egp,
                formatNumber(state.cashInHand)
            )

            // Cancellation box
            val cancelShape = RoundedCornerShape(DealRadius.lg)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cancelShape)
                    .background(colors.paper)
                    .border(
                        BorderStroke(DealSize.border, colors.line.copy(alpha = 0.6f)),
                        cancelShape
                    )
                    .padding(DealSpacing.md),
                verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
                    ) {
                        Icon(
                            DealIcons.CircleX,
                            contentDescription = null,
                            tint = colors.warning,
                            modifier = Modifier.size(DealSize.iconSmall)
                        )
                        Text(
                            text = stringResource(R.string.statement_estimator_cancel_title),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.muted
                        )
                    }
                    Text(
                        text = stringResource(R.string.statement_estimator_cancel_loss),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.warning
                    )
                }
                Text(
                    text = stringResource(
                        R.string.statement_estimator_cancel_range,
                        minFormatted,
                        maxFormatted
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.muted,
                    textDecoration = TextDecoration.LineThrough
                )
                Text(
                    text = stringResource(R.string.statement_estimator_cancel_desc),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.muted
                )
            }

            // Sell cash box (Best Return highlighted brand card)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(DealRadius.lg))
                    .background(colors.brand)
                    .padding(DealSpacing.md),
                verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.statement_estimator_sell_title),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onBrand.copy(alpha = 0.85f)
                    )
                    Text(
                        text = stringResource(R.string.statement_estimator_sell_best),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onBrand,
                        modifier = Modifier
                            .clip(RoundedCornerShape(DealRadius.pill))
                            .background(colors.onBrand.copy(alpha = 0.2f))
                            .padding(horizontal = DealSpacing.sm, vertical = DealSpacing.xs)
                    )
                }
                Text(
                    text = cashFormatted,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.onBrand
                )
                val penalties = state.latePenaltiesAmount ?: 0L
                val arrearsNote = if (state.hasLatePenalties && penalties > 0L) {
                    stringResource(
                        R.string.statement_estimator_sell_after_arrears,
                        stringResource(R.string.price_egp, formatNumber(penalties))
                    )
                } else {
                    ""
                }
                Text(
                    text = stringResource(R.string.statement_estimator_sell_desc) + arrearsNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onBrand.copy(alpha = 0.85f)
                )
            }

            Text(
                text = stringResource(R.string.statement_estimator_contract_note),
                style = MaterialTheme.typography.labelSmall,
                color = colors.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = DealSpacing.lg),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
            ) {
                Icon(
                    DealIcons.FileSearch,
                    contentDescription = null,
                    tint = colors.brand.copy(alpha = 0.35f),
                    modifier = Modifier.size(DealSize.iconLarge)
                )
                Text(
                    text = stringResource(R.string.statement_estimator_empty_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.ink
                )
                Text(
                    text = stringResource(R.string.statement_estimator_empty_desc),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.muted,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * "What's in the statement?" explanation card.
 */
@Composable
internal fun StatementWhatIsInReportCard(modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xl)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.brandSoft.copy(alpha = 0.5f))
            .border(BorderStroke(DealSize.border, colors.brand.copy(alpha = 0.2f)), shape)
            .padding(DealSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
        ) {
            Icon(
                DealIcons.FileText,
                contentDescription = null,
                tint = colors.brand,
                modifier = Modifier.size(DealSize.iconMedium)
            )
            Text(
                text = stringResource(R.string.statement_report_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
        }

        val items = listOf(
            R.string.statement_report_item_1,
            R.string.statement_report_item_2,
            R.string.statement_report_item_3,
            R.string.statement_report_item_4
        )

        items.forEach { itemRes ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    DealIcons.Check,
                    contentDescription = null,
                    tint = colors.brand,
                    modifier = Modifier
                        .size(DealSize.iconSmall)
                        .padding(top = 2.dp)
                )
                Text(
                    text = stringResource(itemRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSoft
                )
            }
        }

        // Highlighted item 5
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                DealIcons.ShieldCheck,
                contentDescription = null,
                tint = colors.brand,
                modifier = Modifier
                    .size(DealSize.iconSmall)
                    .padding(top = 2.dp)
            )
            Text(
                text = stringResource(R.string.statement_report_item_5),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = colors.brand
            )
        }
    }
}

/**
 * Auth guard card (matches website Hm component) shown when user is not signed in.
 */
@Composable
internal fun StatementAuthGuardCard(onLoginClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xl)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
            .padding(DealSpacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(colors.accentSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                DealIcons.Lock,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(DealSize.iconLarge)
            )
        }
        Text(
            text = stringResource(R.string.statement_auth_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colors.ink,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(R.string.statement_auth_text),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkSoft,
            textAlign = TextAlign.Center
        )
        DealButton(
            text = stringResource(R.string.statement_auth_button),
            onClick = onLoginClick,
            leadingIcon = DealIcons.LogIn,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * 4-Step submission form.
 */
@Composable
internal fun StatementFormSection(
    state: StatementRequestState,
    onIntent: (StatementRequestIntent) -> Unit,
    onPickFile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xl)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xl)
    ) {
        // Validation Errors Banner
        if (state.validationErrors.isNotEmpty()) {
            val errShape = RoundedCornerShape(DealRadius.lg)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(errShape)
                    .background(colors.warningSoft)
                    .border(
                        BorderStroke(DealSize.border, colors.warning.copy(alpha = 0.5f)),
                        errShape
                    )
                    .padding(DealSpacing.md),
                verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
            ) {
                Text(
                    text = stringResource(R.string.statement_error_title),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.warning
                )
                state.validationErrors.forEach { errRes ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "•", color = colors.warning)
                        Text(
                            text = stringResource(errRes),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.warning
                        )
                    }
                }
            }
        }

        // STEP 1: Unit & Contract Info
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            StepHeader(number = "1", title = stringResource(R.string.statement_form_step1))
            DealTextField(
                value = state.developer,
                onValueChange = { onIntent(StatementRequestIntent.DeveloperChanged(it)) },
                label = stringResource(R.string.statement_field_developer),
                placeholder = stringResource(R.string.statement_field_developer_placeholder),
                isError = R.string.statement_error_developer in state.validationErrors,
                imeAction = ImeAction.Next
            )
            DealTextField(
                value = state.compound,
                onValueChange = { onIntent(StatementRequestIntent.CompoundChanged(it)) },
                label = stringResource(R.string.statement_field_compound),
                placeholder = stringResource(R.string.statement_field_compound_placeholder),
                imeAction = ImeAction.Next
            )
            DealTextField(
                value = state.contractPrice?.toString().orEmpty(),
                onValueChange = { text ->
                    val clean = text.filter { it.isDigit() }.take(12)
                    onIntent(StatementRequestIntent.ContractPriceChanged(clean.toLongOrNull()))
                },
                label = stringResource(R.string.statement_field_contract_price),
                placeholder = "5,000,000",
                keyboardType = KeyboardType.Number,
                suffix = stringResource(R.string.sell_egp),
                visualTransformation = AmountTransformation,
                isError = R.string.statement_error_price in state.validationErrors,
                imeAction = ImeAction.Next
            )
            DealTextField(
                value = state.paidAmount?.toString().orEmpty(),
                onValueChange = { text ->
                    val clean = text.filter { it.isDigit() }.take(12)
                    onIntent(StatementRequestIntent.PaidAmountChanged(clean.toLongOrNull()))
                },
                label = stringResource(R.string.statement_field_paid_amount),
                placeholder = "1,500,000",
                keyboardType = KeyboardType.Number,
                suffix = stringResource(R.string.sell_egp),
                visualTransformation = AmountTransformation,
                isError = R.string.statement_error_paid in state.validationErrors ||
                    R.string.statement_error_paid_exceeds_price in state.validationErrors,
                imeAction = ImeAction.Next
            )
            Text(
                text = stringResource(R.string.statement_field_paid_hint),
                style = MaterialTheme.typography.labelSmall,
                color = colors.muted
            )
        }

        HorizontalDivider(color = colors.line.copy(alpha = 0.5f))

        // STEP 2: Financial Status & Arrears
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            StepHeader(number = "2", title = stringResource(R.string.statement_form_step2))
            val penaltiesBorder = if (state.hasLatePenalties) {
                colors.warning.copy(alpha = 0.4f)
            } else {
                colors.line
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(DealRadius.lg))
                    .background(if (state.hasLatePenalties) colors.warningSoft else colors.paper)
                    .border(
                        BorderStroke(DealSize.border, penaltiesBorder),
                        RoundedCornerShape(DealRadius.lg)
                    )
                    .padding(DealSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.statement_field_has_penalties),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.ink
                    )
                    Text(
                        text = stringResource(R.string.statement_field_penalties_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.muted
                    )
                }
                Switch(
                    checked = state.hasLatePenalties,
                    onCheckedChange = { onIntent(StatementRequestIntent.PenaltiesToggled(it)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = colors.onBrand,
                        checkedTrackColor = colors.brand
                    )
                )
            }

            if (state.hasLatePenalties) {
                DealTextField(
                    value = state.latePenaltiesAmount?.toString().orEmpty(),
                    onValueChange = { text ->
                        val clean = text.filter { it.isDigit() }.take(12)
                        val amount = clean.toLongOrNull()
                        onIntent(StatementRequestIntent.LatePenaltiesAmountChanged(amount))
                    },
                    label = stringResource(R.string.statement_field_penalties_amount),
                    placeholder = "80,000",
                    keyboardType = KeyboardType.Number,
                    suffix = stringResource(R.string.sell_egp),
                    visualTransformation = AmountTransformation,
                    imeAction = ImeAction.Next
                )
            }
        }

        HorizontalDivider(color = colors.line.copy(alpha = 0.5f))

        // STEP 3: Contract Document (Optional)
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            StepHeader(number = "3", title = stringResource(R.string.statement_form_step3))
            Text(
                text = stringResource(R.string.statement_field_document_label),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
            Text(
                text = stringResource(R.string.statement_field_document_hint),
                style = MaterialTheme.typography.labelSmall,
                color = colors.muted
            )

            if (state.attachedFileName != null) {
                val fileShape = RoundedCornerShape(DealRadius.lg)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(fileShape)
                        .background(colors.paper)
                        .border(
                            BorderStroke(DealSize.border, colors.brand.copy(alpha = 0.4f)),
                            fileShape
                        )
                        .padding(DealSpacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
                    ) {
                        Icon(
                            DealIcons.FileText,
                            contentDescription = null,
                            tint = colors.brand,
                            modifier = Modifier.size(DealSize.iconMedium)
                        )
                        Text(
                            text = state.attachedFileName,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { onIntent(StatementRequestIntent.FileCleared) }) {
                        Icon(
                            DealIcons.Close,
                            contentDescription = stringResource(
                                R.string.statement_field_remove_file
                            ),
                            tint = colors.warning,
                            modifier = Modifier.size(DealSize.iconMedium)
                        )
                    }
                }
            } else {
                DealButton(
                    text = stringResource(R.string.statement_field_upload_button),
                    onClick = onPickFile,
                    variant = DealButtonVariant.Ghost,
                    leadingIcon = DealIcons.FileUp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        HorizontalDivider(color = colors.line.copy(alpha = 0.5f))

        // STEP 4: Contact Info to Receive Statement
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            StepHeader(number = "4", title = stringResource(R.string.statement_form_step4))
            DealTextField(
                value = state.name,
                onValueChange = { onIntent(StatementRequestIntent.NameChanged(it)) },
                label = stringResource(R.string.statement_field_name),
                placeholder = stringResource(R.string.statement_field_name_placeholder),
                isError = R.string.statement_error_name in state.validationErrors,
                imeAction = ImeAction.Next
            )
            DealTextField(
                value = state.phone,
                onValueChange = { onIntent(StatementRequestIntent.PhoneChanged(it)) },
                label = stringResource(R.string.statement_field_phone),
                placeholder = "01xxxxxxxxx",
                keyboardType = KeyboardType.Phone,
                isError = R.string.statement_error_phone in state.validationErrors,
                imeAction = ImeAction.Done
            )
            Text(
                text = stringResource(R.string.statement_field_phone_hint),
                style = MaterialTheme.typography.labelSmall,
                color = colors.muted
            )
        }

        // Submit Button & Privacy note
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.sm),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val submitText = if (state.isSubmitting) {
                R.string.statement_submitting
            } else {
                R.string.statement_submit_button
            }
            DealButton(
                text = stringResource(submitText),
                onClick = { onIntent(StatementRequestIntent.SubmitClicked) },
                enabled = !state.isSubmitting,
                leadingIcon = DealIcons.Send,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.statement_privacy_agree),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.muted
                )
                Text(
                    text = stringResource(R.string.statement_privacy_link),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.ink
                )
            }
        }
    }
}

@Composable
private fun StepHeader(number: String, title: String) {
    val colors = DealTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(DealRadius.sm))
                .background(colors.brandSoft),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colors.brand
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.ink
        )
    }
}

/**
 * Successful submission view matching the website's thanks/statement screen.
 */
@Composable
internal fun StatementSuccessContent(
    onDone: () -> Unit,
    onListUnit: () -> Unit,
    onWhatsApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val steps = listOf(
        Triple(
            DealIcons.Phone,
            R.string.statement_success_step1_title,
            R.string.statement_success_step1_desc
        ),
        Triple(
            DealIcons.FileSearch,
            R.string.statement_success_step2_title,
            R.string.statement_success_step2_desc
        ),
        Triple(
            DealIcons.MessageCircle,
            R.string.statement_success_step3_title,
            R.string.statement_success_step3_desc
        ),
        Triple(
            DealIcons.BadgeCheck,
            R.string.statement_success_step4_title,
            R.string.statement_success_step4_desc
        )
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xl)
    ) {
        // Success Icon
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(colors.brand),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                DealIcons.Check,
                contentDescription = null,
                tint = colors.onBrand,
                modifier = Modifier.size(32.dp)
            )
        }

        // Title and Subtitle
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)) {
            Text(
                text = stringResource(R.string.statement_success_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = colors.ink
            )
            Text(
                text = stringResource(R.string.statement_success_subtitle),
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkSoft
            )
        }

        // Next steps timeline
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
        ) {
            Text(
                text = stringResource(R.string.statement_success_next),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )

            steps.forEachIndexed { index, (icon, titleRes, descRes) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DealSpacing.md),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (index == 0) colors.brand else colors.surface)
                            .border(
                                BorderStroke(
                                    DealSize.border,
                                    if (index == 0) colors.brand else colors.line
                                ),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            icon,
                            contentDescription = null,
                            tint = if (index == 0) colors.onBrand else colors.ink,
                            modifier = Modifier.size(DealSize.iconMedium)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(titleRes),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.ink
                        )
                        Text(
                            text = stringResource(descRes),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted
                        )
                    }
                }
            }
        }

        // Action Buttons
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
        ) {
            DealButton(
                text = stringResource(R.string.statement_success_sell_button),
                onClick = onListUnit,
                leadingIcon = DealIcons.Newspaper,
                modifier = Modifier.fillMaxWidth()
            )
            DealButton(
                text = stringResource(R.string.statement_success_whatsapp_button),
                onClick = onWhatsApp,
                variant = DealButtonVariant.Ghost,
                leadingIcon = DealIcons.MessageCircle,
                modifier = Modifier.fillMaxWidth()
            )
            DealButton(
                text = stringResource(R.string.statement_success_done_button),
                onClick = onDone,
                variant = DealButtonVariant.Ghost,
                leadingIcon = DealIcons.Home,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
