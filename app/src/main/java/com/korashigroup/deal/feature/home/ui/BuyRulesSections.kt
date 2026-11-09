package com.korashigroup.deal.feature.home.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.feature.faq.ui.QuestionCard

private class BuyRule(val icon: ImageVector, @StringRes val title: Int, @StringRes val text: Int)

/** The website's Buy FAQ, in its order: two of the drawer FAQ's questions and two of its own. */
private val buyFaq = listOf(
    R.string.faq_old_price_q to R.string.faq_old_price_a,
    R.string.home_faq_fee_q to R.string.home_faq_fee_a,
    R.string.home_faq_withdraw_q to R.string.home_faq_withdraw_a,
    R.string.faq_protected_q to R.string.faq_protected_a
)

/** "Buying rules": the six rules every purchase follows, then the verify-a-unit card (website, 2026-11-09). */
@Composable
internal fun BuyRulesSection(onVerify: () -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val rules = listOf(
        BuyRule(
            DealIcons.Landmark,
            R.string.home_buy_rule_developer_title,
            R.string.home_buy_rule_developer_text
        ),
        BuyRule(
            DealIcons.Ban,
            R.string.home_buy_rule_overprice_title,
            R.string.home_buy_rule_overprice_text
        ),
        BuyRule(
            DealIcons.FileText,
            R.string.home_buy_rule_papers_title,
            R.string.home_buy_rule_papers_text
        ),
        BuyRule(
            DealIcons.UserCheck,
            R.string.home_buy_rule_owner_title,
            R.string.home_buy_rule_owner_text
        ),
        BuyRule(
            DealIcons.Percent,
            R.string.home_buy_rule_fee_title,
            R.string.home_buy_rule_fee_text
        ),
        BuyRule(
            DealIcons.Undo,
            R.string.home_buy_rule_withdraw_title,
            R.string.home_buy_rule_withdraw_text
        )
    )
    Column(
        modifier.fillMaxWidth().padding(DealSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Text(
            stringResource(R.string.home_buyer_rules),
            style = MaterialTheme.typography.headlineLarge,
            color = colors.brandInk,
            textAlign = TextAlign.Center
        )
        Text(
            stringResource(R.string.home_buy_rules_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.muted,
            textAlign = TextAlign.Center
        )
        rules.forEach { RuleRow(it) }
        VerifyCard(onVerify)
    }
}

@Composable
private fun RuleRow(rule: BuyRule) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xxxl)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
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
                .padding(DealSpacing.md)
        )
        Column(
            Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs)
        ) {
            Text(
                stringResource(rule.title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
            Text(
                stringResource(rule.text),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSoft
            )
        }
    }
}

/** "Common questions" on Home > Buy: one answer open at a time, the first one open at start, as on the website. */
@Composable
internal fun BuyFaqSection(
    expanded: Int?,
    onQuestionClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier.fillMaxWidth().padding(DealSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Text(
            stringResource(R.string.faq_title),
            style = MaterialTheme.typography.headlineLarge,
            color = DealTheme.colors.brandInk,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        buyFaq.forEachIndexed { index, (question, answer) ->
            QuestionCard(
                question = question,
                answer = answer,
                expanded = expanded == index,
                onClick = { onQuestionClick(index) }
            )
        }
    }
}

@DealPreviews
@Composable
private fun BuyRulesSectionPreview() {
    DealPreviewSurface { BuyRulesSection(onVerify = {}) }
}

@DealPreviews
@Composable
private fun BuyFaqSectionPreview() {
    DealPreviewSurface { BuyFaqSection(expanded = 0, onQuestionClick = {}) }
}
