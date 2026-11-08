package com.korashigroup.deal.feature.protection.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.BUYER_FEE_PERCENT
import com.korashigroup.deal.core.model.DEPOSIT_PERCENT
import com.korashigroup.deal.core.util.SupportContacts

/** One numbered rule, golden rule or transfer-day step: icon, bold title and a line of explanation. */
internal data class Rule(val icon: ImageVector, val title: String, val text: String)

// Alpha of the text under a golden rule title and of the "Not allowed" border, after the website (white/70, danger/25).
private const val GOLDEN_TEXT_ALPHA = 0.7f
private const val NEVER_BORDER_ALPHA = 0.25f

/** Golden rules cards in navy, matching web component x5. */
@Composable
internal fun GoldenRuleCard(rule: Rule, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.brandInk)
            .padding(DealSpacing.xxl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        Icon(
            rule.icon,
            contentDescription = null,
            tint = colors.accentLight,
            modifier = Modifier.padding(bottom = DealSpacing.sm)
        )
        Text(
            rule.title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colors.onBrand
        )
        Text(
            rule.text,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onBrand.copy(alpha = GOLDEN_TEXT_ALPHA)
        )
    }
}

/** Top 3-tab pill switcher (Buy, Sell, Swap) matching website component v0 and HomeTabs. */
@Composable
internal fun ProtectionTabSelector(
    selected: ProtectionTab,
    onSelect: (ProtectionTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.brandInk)
            .padding(DealSpacing.xs)
            .selectableGroup(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        ProtectionTab.entries.forEach { tab ->
            val isSelected = tab == selected
            val (icon, labelRes) = when (tab) {
                ProtectionTab.Buy -> DealIcons.Search to R.string.home_tab_buy
                ProtectionTab.Sell -> DealIcons.Tag to R.string.home_tab_sell
                ProtectionTab.Swap -> DealIcons.Repeat to R.string.home_tab_swap
            }
            TabItem(
                text = stringResource(labelRes),
                icon = icon,
                selected = isSelected,
                onClick = { onSelect(tab) }
            )
        }
    }
}

@Composable
private fun TabItem(text: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    val colors = DealTheme.colors
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(
                if (selected) colors.accent else androidx.compose.ui.graphics.Color.Transparent
            )
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = DealSpacing.sm, vertical = DealSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.xxs, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = colors.onBrand,
            modifier = Modifier.size(DealSize.iconSmall)
        )
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            color = colors.onBrand,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** A numbered rule of the selected tab: icon tile, "1. Title" and its explanation. */
@Composable
internal fun RuleCard(number: Int, rule: Rule, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xxxl))
            .padding(DealSpacing.xl),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        Icon(
            rule.icon,
            contentDescription = null,
            tint = colors.brand,
            modifier = Modifier
                .clip(RoundedCornerShape(DealRadius.xl))
                .background(colors.brandSoft)
                .padding(DealSpacing.lg)
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs)) {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = colors.brand, fontWeight = FontWeight.Bold)) {
                        append("$number. ")
                    }
                    append(rule.title)
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
            Text(rule.text, style = MaterialTheme.typography.bodyLarge, color = colors.inkSoft)
        }
    }
}

/** Button linking to promise of sale terms and conditions. */
@Composable
internal fun PromiseDetailsButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(DealRadius.pill),
            border = BorderStroke(DealSize.border, colors.line),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.brand)
        ) {
            Icon(
                DealIcons.FileText,
                contentDescription = null,
                tint = colors.brand,
                modifier = Modifier.size(DealSize.iconMedium)
            )
            Text(
                stringResource(R.string.protection_promise_details),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = DealSpacing.sm)
            )
        }
    }
}

/** "Not allowed": forbidden moves for the active tab, red-bordered with red bullets. */
@Composable
internal fun NeverCard(items: List<String>, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.surface)
            .border(
                BorderStroke(DealSize.border, colors.danger.copy(alpha = NEVER_BORDER_ALPHA)),
                RoundedCornerShape(DealRadius.xxxl)
            )
            .padding(DealSpacing.xxl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
        ) {
            Icon(DealIcons.CircleX, contentDescription = null, tint = colors.danger)
            Text(
                stringResource(R.string.protection_never_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.danger
            )
        }
        items.forEach { item ->
            Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
                Box(
                    Modifier
                        .padding(top = DealSpacing.sm)
                        .size(DealSpacing.xs)
                        .clip(CircleShape)
                        .background(colors.danger)
                )
                Text(item, style = MaterialTheme.typography.bodyLarge, color = colors.ink)
            }
        }
    }
}

/** A transfer-day step: big pale number, icon at the end, title and note. */
@Composable
internal fun DayStepCard(number: Int, step: Rule, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xxxl))
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Text(
                number.toString(),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = colors.lineStrong,
                modifier = Modifier.weight(1f)
            )
            Icon(step.icon, contentDescription = null, tint = colors.brand)
        }
        Text(
            step.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.ink
        )
        Text(step.text, style = MaterialTheme.typography.bodyMedium, color = colors.muted)
    }
}

/** Closing card: "Did someone break the rules…?", hotline, WhatsApp and the tab's main action. */
@Composable
internal fun ContactCard(
    tab: ProtectionTab,
    onWhatsApp: () -> Unit,
    onMainAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xxxl))
            .padding(DealSpacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        Text(
            stringResource(R.string.protection_contact_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colors.ink,
            textAlign = TextAlign.Center
        )
        Text(
            stringResource(R.string.protection_contact_text, SupportContacts.HOTLINE),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.muted,
            textAlign = TextAlign.Center
        )
        Row(
            Modifier.fillMaxWidth().padding(top = DealSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            OutlinedButton(
                onClick = onWhatsApp,
                shape = RoundedCornerShape(DealRadius.xxl),
                border = BorderStroke(DealSize.border, colors.line),
                contentPadding = PaddingValues(horizontal = DealSpacing.sm),
                modifier = Modifier.weight(1f).height(DealSize.buttonHeight)
            ) {
                Icon(
                    DealIcons.MessageCircle,
                    contentDescription = null,
                    tint = colors.ink,
                    modifier = Modifier.size(DealSize.iconMedium)
                )
                Text(
                    stringResource(R.string.home_whatsapp),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.ink,
                    modifier = Modifier.padding(start = DealSpacing.sm)
                )
            }
            Button(
                onClick = onMainAction,
                shape = RoundedCornerShape(DealRadius.xxl),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.brand,
                    contentColor = colors.onBrand
                ),
                contentPadding = PaddingValues(horizontal = DealSpacing.sm),
                modifier = Modifier.weight(1f).height(DealSize.buttonHeight)
            ) {
                Text(
                    stringResource(
                        when (tab) {
                            ProtectionTab.Buy -> R.string.protection_browse_units
                            ProtectionTab.Sell -> R.string.home_sell_list_unit
                            ProtectionTab.Swap -> R.string.protection_swap_cta
                        }
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
internal fun goldenRules(tab: ProtectionTab): List<Rule> = when (tab) {
    ProtectionTab.Buy -> listOf(
        rule(
            DealIcons.Ban,
            R.string.protection_golden_zero_title,
            R.string.protection_golden_zero_buy_text
        ),
        rule(
            DealIcons.Building,
            R.string.protection_golden_developer_title,
            R.string.protection_golden_dev_buy_text
        ),
        rule(
            DealIcons.FileText,
            R.string.protection_golden_writing_title,
            R.string.protection_golden_writing_buy_text
        )
    )

    ProtectionTab.Sell -> listOf(
        rule(
            DealIcons.Ban,
            R.string.protection_golden_zero_title,
            R.string.protection_golden_zero_sell_text
        ),
        rule(
            DealIcons.Building,
            R.string.protection_golden_developer_title,
            R.string.protection_golden_dev_sell_text
        ),
        rule(
            DealIcons.FileText,
            R.string.protection_golden_writing_title,
            R.string.protection_golden_writing_sell_text
        )
    )

    ProtectionTab.Swap -> listOf(
        rule(
            DealIcons.Users,
            R.string.protection_golden_agreement_title,
            R.string.protection_golden_agreement_text
        ),
        rule(
            DealIcons.Building,
            R.string.protection_golden_developer_title,
            R.string.protection_golden_dev_swap_text
        ),
        rule(
            DealIcons.FileText,
            R.string.protection_golden_writing_title,
            R.string.protection_golden_writing_swap_text
        )
    )
}

@Composable
internal fun rules(tab: ProtectionTab): List<Rule> = when (tab) {
    ProtectionTab.Buy -> listOf(
        rule(
            DealIcons.Banknote,
            R.string.protection_buyer_pay_title,
            R.string.protection_buyer_pay_text
        ),
        Rule(
            DealIcons.Receipt,
            stringResource(R.string.protection_buyer_deposit_title),
            stringResource(R.string.protection_buyer_deposit_text, DEPOSIT_PERCENT.toString())
        ),
        Rule(
            DealIcons.Percent,
            stringResource(R.string.protection_buyer_fee_title, BUYER_FEE_PERCENT.toString()),
            stringResource(R.string.protection_buyer_fee_text)
        ),
        rule(
            DealIcons.Receipt,
            R.string.protection_buyer_costs_title,
            R.string.protection_buyer_costs_text
        ),
        rule(
            DealIcons.Heart,
            R.string.protection_buyer_interest_title,
            R.string.protection_buyer_interest_text
        ),
        rule(
            DealIcons.FileText,
            R.string.protection_buyer_promise_title,
            R.string.protection_buyer_promise_text
        ),
        rule(
            DealIcons.ClipboardList,
            R.string.protection_buyer_cheques_title,
            R.string.protection_buyer_cheques_text
        ),
        rule(
            DealIcons.AlertTriangle,
            R.string.protection_buyer_overdue_title,
            R.string.protection_buyer_overdue_text
        ),
        rule(
            DealIcons.FileText,
            R.string.protection_buyer_contract_title,
            R.string.protection_buyer_contract_text
        ),
        rule(
            DealIcons.Undo,
            R.string.protection_withdraw_title,
            R.string.protection_buyer_withdraw_text
        )
    )

    ProtectionTab.Sell -> listOf(
        rule(
            DealIcons.UserCheck,
            R.string.protection_seller_owners_title,
            R.string.protection_seller_owners_text
        ),
        rule(
            DealIcons.Tag,
            R.string.protection_seller_price_title,
            R.string.protection_seller_price_text
        ),
        rule(
            DealIcons.AlertTriangle,
            R.string.protection_seller_dues_title,
            R.string.protection_seller_dues_text
        ),
        rule(
            DealIcons.FileSearch,
            R.string.protection_seller_review_title,
            R.string.protection_seller_review_text
        ),
        rule(
            DealIcons.FileText,
            R.string.protection_seller_promise_title,
            R.string.protection_seller_promise_text
        ),
        Rule(
            DealIcons.Receipt,
            stringResource(R.string.protection_seller_tax_title),
            stringResource(R.string.protection_seller_tax_text, DEPOSIT_PERCENT.toString())
        ),
        rule(
            DealIcons.Calendar,
            R.string.protection_seller_booking_title,
            R.string.protection_seller_booking_text
        ),
        rule(
            DealIcons.Banknote,
            R.string.protection_seller_paid_title,
            R.string.protection_seller_paid_text
        ),
        rule(
            DealIcons.MessageSquare,
            R.string.protection_seller_advice_title,
            R.string.protection_seller_advice_text
        ),
        rule(
            DealIcons.Undo,
            R.string.protection_withdraw_title,
            R.string.protection_seller_withdraw_text
        )
    )

    ProtectionTab.Swap -> listOf(
        rule(
            DealIcons.FileSearch,
            R.string.protection_swap_review_title,
            R.string.protection_swap_review_text
        ),
        rule(
            DealIcons.Tag,
            R.string.protection_swap_difference_title,
            R.string.protection_swap_difference_text
        ),
        rule(
            DealIcons.Banknote,
            R.string.protection_swap_cheque_title,
            R.string.protection_swap_cheque_text
        ),
        rule(
            DealIcons.Receipt,
            R.string.protection_swap_fees_title,
            R.string.protection_swap_fees_text
        ),
        rule(
            DealIcons.Building,
            R.string.protection_swap_transfer_title,
            R.string.protection_swap_transfer_text
        ),
        rule(
            DealIcons.Key,
            R.string.protection_swap_plan_title,
            R.string.protection_swap_plan_text
        ),
        Rule(
            DealIcons.Percent,
            stringResource(R.string.protection_swap_fee_title, BUYER_FEE_PERCENT.toString()),
            stringResource(R.string.protection_swap_fee_text, BUYER_FEE_PERCENT.toString())
        ),
        rule(
            DealIcons.EyeOff,
            R.string.protection_swap_privacy_title,
            R.string.protection_swap_privacy_text
        )
    )
}

@Composable
internal fun neverItems(tab: ProtectionTab): List<String> = when (tab) {
    ProtectionTab.Buy -> listOf(
        stringResource(R.string.protection_never_buyer_transfer),
        stringResource(R.string.protection_never_buyer_impostor, SupportContacts.HOTLINE)
    )

    ProtectionTab.Sell -> listOf(
        stringResource(R.string.protection_never_seller_cheque),
        stringResource(R.string.protection_never_seller_originals)
    )

    ProtectionTab.Swap -> listOf(
        stringResource(R.string.protection_never_buyer_transfer),
        stringResource(R.string.protection_never_seller_originals),
        stringResource(R.string.protection_never_buyer_impostor, SupportContacts.HOTLINE)
    )
}

@Composable
internal fun dayTitle(tab: ProtectionTab): String = stringResource(
    if (tab ==
        ProtectionTab.Swap
    ) {
        R.string.protection_swap_day_title
    } else {
        R.string.protection_day_title
    }
)

@Composable
internal fun transferDaySteps(tab: ProtectionTab): List<Rule> = when (tab) {
    ProtectionTab.Buy -> listOf(
        rule(
            DealIcons.Building,
            R.string.protection_day_buyer_step1_title,
            R.string.protection_day_buyer_step1_text
        ),
        rule(
            DealIcons.Banknote,
            R.string.protection_day_buyer_step2_title,
            R.string.protection_day_buyer_step2_text
        ),
        rule(
            DealIcons.Receipt,
            R.string.protection_day_buyer_step3_title,
            R.string.protection_day_buyer_step3_text
        ),
        rule(
            DealIcons.FileText,
            R.string.protection_day_buyer_step4_title,
            R.string.protection_day_buyer_step4_text
        ),
        rule(
            DealIcons.Key,
            R.string.protection_day_buyer_step5_title,
            R.string.protection_day_buyer_step5_text
        ),
        Rule(
            DealIcons.Percent,
            stringResource(R.string.protection_day_buyer_step6_title),
            stringResource(R.string.protection_day_buyer_step6_text, BUYER_FEE_PERCENT.toString())
        )
    )

    ProtectionTab.Sell -> listOf(
        rule(
            DealIcons.Building,
            R.string.protection_day_seller_step1_title,
            R.string.protection_day_seller_step1_text
        ),
        rule(
            DealIcons.Banknote,
            R.string.protection_day_seller_step2_title,
            R.string.protection_day_seller_step2_text
        ),
        rule(
            DealIcons.FileText,
            R.string.protection_day_seller_step3_title,
            R.string.protection_day_seller_step3_text
        ),
        rule(
            DealIcons.Undo,
            R.string.protection_day_seller_step4_title,
            R.string.protection_day_seller_step4_text
        )
    )

    ProtectionTab.Swap -> listOf(
        rule(
            DealIcons.Building,
            R.string.protection_day_swap_step1_title,
            R.string.protection_day_swap_step1_text
        ),
        rule(
            DealIcons.Banknote,
            R.string.protection_day_swap_step2_title,
            R.string.protection_day_swap_step2_text
        ),
        rule(
            DealIcons.FileText,
            R.string.protection_day_swap_step3_title,
            R.string.protection_day_swap_step3_text
        ),
        rule(
            DealIcons.Key,
            R.string.protection_day_swap_step4_title,
            R.string.protection_day_swap_step4_text
        ),
        Rule(
            DealIcons.Percent,
            stringResource(R.string.protection_day_swap_step5_title),
            stringResource(R.string.protection_day_swap_step5_text, BUYER_FEE_PERCENT.toString())
        )
    )
}

@Composable
private fun rule(icon: ImageVector, title: Int, text: Int) =
    Rule(icon, stringResource(title), stringResource(text))

@DealPreviews
@Composable
private fun RuleCardPreview() {
    DealPreviewSurface {
        Column(
            modifier = Modifier.padding(DealSpacing.md),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            ProtectionTabSelector(ProtectionTab.Buy, onSelect = {})
            GoldenRuleCard(goldenRules(ProtectionTab.Buy).first())
            RuleCard(1, rules(ProtectionTab.Buy).first())
            PromiseDetailsButton(onClick = {})
            NeverCard(neverItems(ProtectionTab.Buy))
            DayStepCard(1, transferDaySteps(ProtectionTab.Buy).first())
            ContactCard(ProtectionTab.Buy, onWhatsApp = {}, onMainAction = {})
        }
    }
}
