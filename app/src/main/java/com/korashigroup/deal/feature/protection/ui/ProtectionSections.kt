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
import com.korashigroup.deal.core.util.SupportContacts

/** One numbered rule, promise or transfer-day step: icon, bold title and a line of explanation. */
internal data class Rule(val icon: ImageVector, val title: String, val text: String)

// Alpha of the text under a promise title and of the "Not allowed" border, after the website (white/70, danger/25).
private const val PROMISE_TEXT_ALPHA = 0.7f
private const val NEVER_BORDER_ALPHA = 0.25f

/** The four navy promise cards at the top of the page. */
@Composable
internal fun PromiseCard(rule: Rule, modifier: Modifier = Modifier) {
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
            color = colors.onBrand.copy(alpha = PROMISE_TEXT_ALPHA)
        )
    }
}

/** "If you're selling" / "If you're buying": a white pill whose selected half is navy. */
@Composable
internal fun SideToggle(
    selected: ProtectionSide,
    onSelect: (ProtectionSide) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.pill))
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.pill))
            .padding(DealSpacing.xs)
            .selectableGroup()
    ) {
        ProtectionSide.entries.forEach { side ->
            val isSelected = side == selected
            Row(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(DealRadius.pill))
                    .background(if (isSelected) colors.brand else colors.surface)
                    .selectable(isSelected, role = Role.Tab, onClick = { onSelect(side) })
                    .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.md),
                horizontalArrangement = Arrangement.spacedBy(
                    DealSpacing.sm,
                    Alignment.CenterHorizontally
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val content = if (isSelected) colors.onBrand else colors.ink
                Icon(
                    if (side == ProtectionSide.Seller) DealIcons.Tag else DealIcons.Search,
                    contentDescription = null,
                    tint = content,
                    modifier = Modifier.size(DealSize.iconMedium)
                )
                Text(
                    stringResource(
                        if (side == ProtectionSide.Seller) {
                            R.string.protection_side_seller
                        } else {
                            R.string.protection_side_buyer
                        }
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = content
                )
            }
        }
    }
}

/** A numbered rule of the selected side: icon tile, "1. Title" and its explanation. */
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
                    withStyle(SpanStyle(color = colors.muted)) { append("$number. ") }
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

/** "Not allowed": the side's forbidden moves, red-bordered with red bullets. */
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

/** Closing card: "Did someone break the rules…?", the hotline line, WhatsApp and the side's main action. */
@Composable
internal fun ContactCard(
    side: ProtectionSide,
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
            // Plain Material buttons: DealButton's wide side padding cuts the labels on a half-width button.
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
                        if (side == ProtectionSide.Seller) {
                            R.string.home_sell_list_unit
                        } else {
                            R.string.protection_browse_units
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
internal fun promises(): List<Rule> = listOf(
    rule(
        DealIcons.Ban,
        R.string.protection_promise_zero_title,
        R.string.protection_promise_zero_text
    ),
    rule(
        DealIcons.Hand,
        R.string.protection_promise_no_money_title,
        R.string.protection_promise_no_money_text
    ),
    rule(
        DealIcons.FileText,
        R.string.protection_promise_writing_title,
        R.string.protection_promise_writing_text
    ),
    rule(
        DealIcons.BadgeCheck,
        R.string.protection_promise_source_title,
        R.string.protection_promise_source_text
    )
)

/** The iOS app's nine seller rules (the website also has "A written promise of sale"). */
@Composable
internal fun sellerRules(): List<Rule> = listOf(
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
        DealIcons.ClipboardList,
        R.string.protection_seller_fee_title,
        R.string.protection_seller_fee_text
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
        DealIcons.Building,
        R.string.protection_seller_paid_title,
        R.string.protection_seller_paid_text
    ),
    rule(
        DealIcons.EyeOff,
        R.string.protection_seller_private_title,
        R.string.protection_seller_private_text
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

/** The website's buyer rules, without "A written promise of sale" to match the iOS seller list. */
@Composable
internal fun buyerRules(): List<Rule> = listOf(
    rule(
        DealIcons.Banknote,
        R.string.protection_buyer_pay_title,
        R.string.protection_buyer_pay_text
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

@Composable
internal fun neverItems(side: ProtectionSide): List<String> = when (side) {
    ProtectionSide.Seller -> listOf(
        stringResource(R.string.protection_never_seller_deposit),
        stringResource(R.string.protection_never_seller_markup),
        stringResource(R.string.protection_never_seller_originals)
    )

    ProtectionSide.Buyer -> listOf(
        stringResource(R.string.protection_never_buyer_transfer),
        stringResource(R.string.protection_never_buyer_impostor, SupportContacts.HOTLINE)
    )
}

@Composable
internal fun transferDaySteps(): List<Rule> = listOf(
    rule(DealIcons.Building, R.string.protection_day1_title, R.string.protection_day1_text),
    rule(DealIcons.Banknote, R.string.protection_day2_title, R.string.protection_day2_text),
    rule(DealIcons.SquarePen, R.string.protection_day3_title, R.string.protection_day3_text),
    rule(DealIcons.Key, R.string.protection_day4_title, R.string.protection_day4_text)
)

@Composable
private fun rule(icon: ImageVector, title: Int, text: Int) =
    Rule(icon, stringResource(title), stringResource(text))

@DealPreviews
@Composable
private fun RuleCardPreview() {
    DealPreviewSurface {
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            PromiseCard(promises().first())
            SideToggle(ProtectionSide.Seller, onSelect = {})
            RuleCard(1, sellerRules().first())
            NeverCard(neverItems(ProtectionSide.Seller))
            DayStepCard(1, transferDaySteps().first())
            ContactCard(ProtectionSide.Seller, onWhatsApp = {}, onMainAction = {})
        }
    }
}
