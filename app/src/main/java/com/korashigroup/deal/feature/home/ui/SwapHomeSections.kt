package com.korashigroup.deal.feature.home.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.ui.compactAmount
import com.korashigroup.deal.core.ui.unit.UnitCard
import com.korashigroup.deal.core.util.formatNumber
import com.korashigroup.deal.feature.faq.ui.QuestionCard

internal const val HOME_SWAP_LIST_TAG = "home_swap_list"

/** Width of a card in the sideways list, as on Home > Buy; the next card peeks in at the edge. */
private val SwapCardWidth = 300.dp

// The website's illustrative swap: your unit is 4M, theirs 4.5M, so you pay the 500K difference.
private const val EXAMPLE_YOURS_TODAY = 4_000_000L
private const val EXAMPLE_THEIRS_TODAY = 4_500_000L

// Home > Swap my unit, in the iOS order. Only the list of swappable units is live.
@Composable
internal fun SwapHomeContent(state: HomeState, onIntent: (HomeIntent) -> Unit) {
    val swap = { onIntent(HomeIntent.SwapClicked) }
    val buy = state.buy
    LazyColumn(Modifier.fillMaxSize().testTag(HOME_SWAP_LIST_TAG)) {
        item(key = "hero") { HomeHero(swapHeroContent()) }
        item(key = "pitch") {
            PitchCard(
                title = stringResource(R.string.home_swap_pitch_title),
                button = stringResource(R.string.home_swap_try),
                icon = DealIcons.Repeat,
                onClick = swap
            )
        }
        item(key = "steps") { StepsSection(swapSteps()) }
        item(key = "only-on-deal") { OnlyOnDealSection() }
        if (!buy.isLoading && buy.error == null) {
            item(key = "units") {
                SwapUnits(state, onIntent)
            }
        } else {
            item(key = "units-placeholder") {
                BuyDataPlaceholder(buy, onRetry = { onIntent(HomeIntent.Retry) })
            }
        }
        item(key = "start") {
            IconButtonFilled(
                text = stringResource(R.string.home_swap_start),
                icon = DealIcons.Repeat,
                container = DealTheme.colors.brand,
                content = DealTheme.colors.onBrand,
                onClick = swap,
                modifier = Modifier.fillMaxWidth().padding(DealSpacing.lg)
            )
        }
        item(key = "rules") {
            SwapRulesSection(
                onVerify = { onIntent(HomeIntent.VerifyUnitClicked) }
            )
        }
        item(key = "faq") {
            SwapFaqSection()
        }
        item(key = "closing") {
            val colors = DealTheme.colors
            PhotoCtaCard(
                title = stringResource(R.string.home_swap_cta_title),
                text = stringResource(R.string.home_swap_cta_text)
            ) {
                IconButtonFilled(
                    text = stringResource(R.string.home_swap_start),
                    icon = DealIcons.Repeat,
                    container = colors.accent,
                    content = colors.onBrand,
                    onClick = swap,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        // Room for the floating support buttons over the last card.
        item(key = "bottom-space") {
            Spacer(Modifier.height(DealSize.floatingButton + DealSpacing.xxl))
        }
    }
}

@Composable
private fun swapHeroContent() = HeroContent(
    badge = R.string.home_swap_badge,
    line1 = R.string.home_swap_line1,
    line2 = R.string.home_swap_line2,
    lead = R.string.home_swap_lead,
    body = R.string.home_swap_body,
    points = emptyList(),
    tiles = emptyList()
)

@Composable
private fun swapSteps(): List<Step> = listOf(
    Step(DealIcons.StepBudget, R.string.home_swap_step1_title, R.string.home_swap_step1_text),
    Step(DealIcons.StepIntent, R.string.home_swap_step2_title, R.string.home_swap_step2_text),
    Step(DealIcons.StepPapers, R.string.home_swap_step3_title, R.string.home_swap_step3_text),
    Step(DealIcons.StepTransfer, R.string.home_swap_step4_title, R.string.home_swap_step4_text)
)

/** "Only on DEAL — Want a different unit? Swap it.": the pitch, three promises and a worked example. */
@Composable
private fun OnlyOnDealSection() {
    val colors = DealTheme.colors
    Column(
        Modifier.fillMaxWidth().padding(DealSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        OnlyOnDealKicker()
        Text(
            stringResource(R.string.home_swap_title),
            style = MaterialTheme.typography.headlineLarge,
            color = colors.brandInk
        )
        Text(
            stringResource(R.string.home_swap_text),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.inkSoft
        )
        listOf(R.string.home_swap_why1, R.string.home_swap_why2).forEach {
            Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)) {
                Icon(
                    DealIcons.ShieldCheck,
                    contentDescription = null,
                    tint = colors.brand,
                    modifier = Modifier.size(DealSize.iconLarge)
                )
                Text(
                    stringResource(it),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.ink
                )
            }
        }
        SwapExampleCard()
    }
}

@Composable
private fun OnlyOnDealKicker() {
    val colors = DealTheme.colors
    Row(
        Modifier
            .clip(CircleShape)
            .background(colors.accent)
            .padding(
                start = DealSpacing.xl,
                end = DealSpacing.md,
                top = DealSpacing.xs,
                bottom = DealSpacing.xs
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        Text(
            stringResource(R.string.home_swap_only_on),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.onBrand
        )
        Image(
            painterResource(R.drawable.logo_deal),
            contentDescription = stringResource(R.string.app_name),
            modifier = Modifier.height(DealSize.iconLarge + DealSpacing.sm)
        )
    }
}

@Composable
private fun SwapExampleCard() {
    val colors = DealTheme.colors
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xxxl))
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        Row(
            Modifier.fillMaxWidth().height(IntrinsicSize.Max),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            PaidBox(stringResource(R.string.home_swap_yours), compactAmount(EXAMPLE_YOURS_TODAY))
            Icon(
                DealIcons.ArrowLeftRight,
                contentDescription = null,
                tint = colors.onBrand,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.brand)
                    .padding(DealSpacing.md)
            )
            PaidBox(stringResource(R.string.home_swap_theirs), compactAmount(EXAMPLE_THEIRS_TODAY))
        }
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(DealRadius.xxl))
                .background(colors.brand)
                .padding(DealSpacing.xl),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.home_swap_difference),
                style = MaterialTheme.typography.titleMedium,
                color = colors.onBrand.copy(alpha = 0.7f),
                modifier = Modifier.weight(1f)
            )
            Text(
                compactAmount(EXAMPLE_THEIRS_TODAY - EXAMPLE_YOURS_TODAY),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = colors.onBrand
            )
            Text(
                stringResource(R.string.currency_egp),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onBrand.copy(alpha = 0.6f),
                modifier = Modifier.padding(start = DealSpacing.xs)
            )
        }
        Text(
            stringResource(R.string.home_swap_example_note),
            style = MaterialTheme.typography.bodySmall,
            color = colors.inkSoft
        )
    }
}

@Composable
private fun RowScope.PaidBox(label: String, amount: String) {
    val colors = DealTheme.colors
    Column(
        Modifier
            .weight(1f)
            .fillMaxHeight()
            .clip(RoundedCornerShape(DealRadius.xxl))
            .background(colors.sandSoft)
            .border(BorderStroke(DealSize.border, colors.sand), RoundedCornerShape(DealRadius.xxl))
            .padding(DealSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = colors.inkSoft)
        Text(
            amount,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = colors.ink
        )
    }
}

/** "26 units whose owners want to swap" and their cards, sideways as everywhere on Home. */
@Composable
private fun SwapUnits(state: HomeState, onIntent: (HomeIntent) -> Unit) {
    val colors = DealTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
        Text(
            stringResource(R.string.home_swap_units_count),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = colors.brand,
            modifier = Modifier.padding(horizontal = DealSpacing.lg)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = DealSpacing.lg),
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            items(state.swapUnits, key = { it.id }) { unit ->
                UnitCard(
                    unit = unit,
                    onClick = { onIntent(HomeIntent.UnitClicked(unit.id)) },
                    onFavouriteClick = { onIntent(HomeIntent.FavouriteClicked(unit.id)) },
                    saved = unit.id in state.savedIds,
                    onCompareClick = { onIntent(HomeIntent.CompareClicked(unit.id)) },
                    isCompared = unit.id in state.compareIds,
                    inBudget = false,
                    showDiscount = false,
                    modifier = Modifier.width(SwapCardWidth)
                )
            }
        }
    }
}

private data class SwapRule(val icon: ImageVector, @StringRes val title: Int)

@Composable
internal fun SwapRulesSection(onVerify: () -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val rules = listOf(
        SwapRule(DealIcons.FileText, R.string.home_swap_rule_dues_title),
        SwapRule(DealIcons.Landmark, R.string.home_swap_rule_cheque_title),
        SwapRule(DealIcons.Percent, R.string.home_swap_rule_fee_title),
        SwapRule(DealIcons.Scale, R.string.home_swap_rule_valuation_title),
        SwapRule(DealIcons.Receipt, R.string.home_swap_rule_tax_title),
        SwapRule(DealIcons.EyeOff, R.string.home_swap_rule_privacy_title)
    )
    Column(
        modifier.fillMaxWidth().padding(DealSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Text(
            stringResource(R.string.home_swap_rules_title),
            style = MaterialTheme.typography.headlineLarge,
            color = colors.brandInk,
            textAlign = TextAlign.Center
        )
        Text(
            stringResource(R.string.home_swap_rules_subtitle),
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
                    SwapRuleCard(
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
private fun SwapRuleCard(rule: SwapRule, modifier: Modifier = Modifier) {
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
        Text(
            stringResource(rule.title),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = colors.ink
        )
    }
}

private val swapFaq = listOf(
    R.string.home_swap_faq_work_q to R.string.home_swap_faq_work_a,
    R.string.home_swap_faq_diff_q to R.string.home_swap_faq_diff_a,
    R.string.home_swap_faq_tax_q to R.string.home_swap_faq_tax_a,
    R.string.home_swap_faq_fee_q to R.string.home_swap_faq_fee_a,
    R.string.home_swap_faq_privacy_q to R.string.home_swap_faq_privacy_a,
    R.string.home_swap_faq_protected_q to R.string.home_swap_faq_protected_a
)

/** "Common questions" on Home > Swap: one answer open at a time, the first one open at start. */
@Composable
internal fun SwapFaqSection(modifier: Modifier = Modifier) {
    var expanded by rememberSaveable { mutableStateOf<Int?>(0) }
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
        swapFaq.forEachIndexed { index, (question, answer) ->
            QuestionCard(
                question = question,
                answer = answer,
                expanded = expanded == index,
                onClick = {
                    expanded = if (expanded == index) null else index
                }
            )
        }
    }
}

@DealPreviews
@Composable
private fun OnlyOnDealPreview() {
    DealPreviewSurface { Box { OnlyOnDealSection() } }
}
