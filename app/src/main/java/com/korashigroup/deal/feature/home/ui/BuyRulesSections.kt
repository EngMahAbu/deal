package com.korashigroup.deal.feature.home.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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

internal class HomeRule(
    val icon: ImageVector,
    @StringRes val title: Int,
    @StringRes val text: Int
)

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
        HomeRule(
            DealIcons.Landmark,
            R.string.home_buy_rule_developer_title,
            R.string.home_buy_rule_developer_text
        ),
        HomeRule(
            DealIcons.Ban,
            R.string.home_buy_rule_overprice_title,
            R.string.home_buy_rule_overprice_text
        ),
        HomeRule(
            DealIcons.FileText,
            R.string.home_buy_rule_papers_title,
            R.string.home_buy_rule_papers_text
        ),
        HomeRule(
            DealIcons.UserCheck,
            R.string.home_buy_rule_owner_title,
            R.string.home_buy_rule_owner_text
        ),
        HomeRule(
            DealIcons.Percent,
            R.string.home_buy_rule_fee_title,
            R.string.home_buy_rule_fee_text
        ),
        HomeRule(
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
        rules.chunked(2).forEach { pair ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
            ) {
                pair.forEach { rule ->
                    HomeRuleCard(
                        rule = rule,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }
        VerifyCard(onVerify)
    }
}

@Composable
internal fun HomeRuleCard(rule: HomeRule, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.card)
    Column(
        modifier
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
            .padding(DealSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md),
        horizontalAlignment = Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .size(DealSpacing.huge)
                .clip(RoundedCornerShape(DealRadius.xl))
                .background(colors.brandSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                rule.icon,
                contentDescription = null,
                tint = colors.brand,
                modifier = Modifier.size(DealSize.iconMedium)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)) {
            Text(
                stringResource(rule.title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
            Text(
                stringResource(rule.text),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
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
