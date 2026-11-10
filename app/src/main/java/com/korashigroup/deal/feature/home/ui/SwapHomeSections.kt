package com.korashigroup.deal.feature.home.ui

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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

internal const val HOME_SWAP_LIST_TAG = "home_swap_list"

/** Width of a card in the sideways list, as on Home > Buy; the next card peeks in at the edge. */
private val SwapCardWidth = 300.dp

// The website's illustrative swap: your unit has 1.5M paid, theirs 2M, so you pay the 500K difference.
private const val EXAMPLE_YOURS_PAID = 1_500_000L
private const val EXAMPLE_THEIRS_PAID = 2_000_000L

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
                text = stringResource(R.string.home_swap_pitch_text),
                button = stringResource(R.string.home_swap_try),
                icon = DealIcons.ArrowLeftRight,
                onClick = swap
            )
        }
        item(key = "steps") { StepsSection(swapSteps()) }
        item(key = "only-on-deal") { OnlyOnDealSection(onSwap = swap) }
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
                icon = DealIcons.ArrowLeftRight,
                container = DealTheme.colors.brand,
                content = DealTheme.colors.onBrand,
                onClick = swap,
                modifier = Modifier.fillMaxWidth().padding(DealSpacing.lg)
            )
        }
        item(key = "safety") {
            SafetySection(
                onSellerRules = { onIntent(HomeIntent.SellerRulesClicked) },
                onBuyerRules = { onIntent(HomeIntent.BuyerRulesClicked) },
                onVerify = { onIntent(HomeIntent.VerifyUnitClicked) },
                swap = true
            )
        }
        item(key = "closing") {
            val colors = DealTheme.colors
            PhotoCtaCard(
                title = stringResource(R.string.home_swap_cta_title),
                text = stringResource(R.string.home_swap_cta_text)
            ) {
                IconButtonFilled(
                    text = stringResource(R.string.home_swap_start),
                    icon = DealIcons.ArrowLeftRight,
                    container = colors.surface,
                    content = colors.brand,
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
    points = listOf(
        R.string.home_swap_point1,
        R.string.home_swap_point2,
        R.string.home_swap_point3,
        R.string.home_swap_point4
    ),
    tiles = listOf(
        HeroTile(
            DealIcons.ArrowLeftRight,
            R.string.home_swap_card1_title,
            R.string.home_swap_card1_text
        ),
        HeroTile(
            DealIcons.ShieldCheck,
            R.string.home_swap_card2_title,
            R.string.home_swap_card2_text
        ),
        HeroTile(DealIcons.Building, R.string.home_swap_card3_title, R.string.home_swap_card3_text)
    )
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
private fun OnlyOnDealSection(onSwap: () -> Unit) {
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
        listOf(R.string.home_swap_why1, R.string.home_swap_why2, R.string.home_swap_why3).forEach {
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
        IconButtonFilled(
            text = stringResource(R.string.home_swap_try),
            icon = DealIcons.ArrowLeftRight,
            container = colors.brand,
            content = colors.onBrand,
            onClick = onSwap,
            modifier = Modifier.fillMaxWidth()
        )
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
            PaidBox(stringResource(R.string.home_swap_yours), compactAmount(EXAMPLE_YOURS_PAID))
            Icon(
                DealIcons.ArrowLeftRight,
                contentDescription = null,
                tint = colors.onBrand,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.brand)
                    .padding(DealSpacing.md)
            )
            PaidBox(stringResource(R.string.home_swap_theirs), compactAmount(EXAMPLE_THEIRS_PAID))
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
                color = colors.onBrand,
                modifier = Modifier.weight(1f)
            )
            Text(
                compactAmount(EXAMPLE_THEIRS_PAID - EXAMPLE_YOURS_PAID),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = colors.onBrand
            )
            Text(
                stringResource(R.string.currency_egp),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onBrand,
                modifier = Modifier.padding(start = DealSpacing.xs)
            )
        }
        Text(
            stringResource(R.string.home_swap_example_note),
            style = MaterialTheme.typography.bodyMedium,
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
            stringResource(R.string.home_swap_units_count, formatNumber(state.swapUnits.size)),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.ink,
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
                    inBudget = unit.id in state.buy.inBudgetIds,
                    modifier = Modifier.width(SwapCardWidth)
                )
            }
        }
    }
}

@DealPreviews
@Composable
private fun OnlyOnDealPreview() {
    DealPreviewSurface { Box { OnlyOnDealSection(onSwap = {}) } }
}
