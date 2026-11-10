package com.korashigroup.deal.feature.home.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import coil3.compose.AsyncImage
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.CancellationEstimate
import com.korashigroup.deal.core.util.SupportContacts
import com.korashigroup.deal.feature.faq.ui.QuestionCard

/** Advisor photo the website uses in "Why sell through DEAL" (its settings' peopleImage). */
private const val SELL_PEOPLE_IMAGE =
    "https://images.unsplash.com/photo-1600880292203-757bb62b4baf?auto=format&fit=crop&w=1200&q=70"

internal const val HOME_SELL_LIST_TAG = "home_sell_list"

// Home > Sell my unit, synchronized with the website order.
@Composable
internal fun SellHomeContent(estimate: CancellationEstimate, onIntent: (HomeIntent) -> Unit) {
    val listUnit = { onIntent(HomeIntent.ListUnitClicked) }
    val statement = { onIntent(HomeIntent.StatementClicked) }
    val call = { onIntent(HomeIntent.HotlineClicked) }
    LazyColumn(Modifier.fillMaxSize().testTag(HOME_SELL_LIST_TAG)) {
        item(key = "hero") { HomeHero(sellHeroContent()) }
        item(key = "pitch") { SellPitchCard(onListUnit = listUnit) }
        item(key = "compare") { CompareSection(onListUnit = listUnit) }
        item(key = "statement") {
            SellStatementStrip(
                onStatement = statement,
                onCall = call
            )
        }
        item(key = "steps") { StepsSection(sellSteps()) }
        item(key = "calculator") { CancellationSection(estimate, onIntent) }
        item(key = "why") { WhySellSection(onStatement = statement) }
        item(key = "rules") {
            SellRulesSection(onVerify = { onIntent(HomeIntent.VerifyUnitClicked) })
        }
        item(key = "faq") {
            SellFaqSection()
        }
        item(key = "closing") {
            SellClosingCard(
                onStatement = statement,
                onWhatsApp = { onIntent(HomeIntent.WhatsAppClicked) }
            )
        }
        item(key = "note") {
            Text(
                stringResource(R.string.home_figures_note),
                style = MaterialTheme.typography.bodyMedium,
                color = DealTheme.colors.inkSoft,
                modifier = Modifier.padding(horizontal = DealSpacing.lg)
            )
        }
        // Room for the floating support buttons over the last card.
        item(key = "bottom-space") {
            Spacer(Modifier.height(DealSize.floatingButton + DealSpacing.xxl))
        }
    }
}

@Composable
private fun sellHeroContent() = HeroContent(
    badge = R.string.home_sell_badge,
    line1 = R.string.home_sell_line1,
    line2 = R.string.home_sell_line2,
    lead = R.string.home_sell_lead,
    body = R.string.home_sell_body,
    points = listOf(
        R.string.home_sell_point1,
        R.string.home_sell_point2,
        R.string.home_sell_point3,
        R.string.home_sell_point4
    ),
    tiles = emptyList()
)

@Composable
internal fun sellSteps(): List<Step> = listOf(
    Step(DealIcons.StepBudget, R.string.home_sell_step1_title, R.string.home_sell_step1_text),
    Step(DealIcons.StepPapers, R.string.home_sell_step2_title, R.string.home_sell_step2_text),
    Step(DealIcons.StepIntent, R.string.home_sell_step3_title, R.string.home_sell_step3_text),
    Step(DealIcons.StepTransfer, R.string.home_sell_step4_title, R.string.home_sell_step4_text)
)

/** A white rounded card with the hairline border used all over Home. */
@Composable
internal fun HomeCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val colors = DealTheme.colors
    Box(
        modifier
            .fillMaxWidth()
            .padding(DealSpacing.lg)
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xxxl))
    ) { content() }
}

/** An orange pill above a section title ("How it works", "Thinking of cancelling?"). */
@Composable
internal fun Kicker(text: String, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = colors.onBrand,
        modifier = modifier
            .clip(CircleShape)
            .background(colors.accent)
            .padding(horizontal = DealSpacing.xl, vertical = DealSpacing.sm)
    )
}

/** Full-width filled button with a leading icon. */
@Composable
internal fun IconButtonFilled(
    text: String,
    icon: ImageVector,
    container: Color,
    content: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(DealRadius.xxl),
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content),
        modifier = modifier.height(DealSize.buttonHeight)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(DealSize.iconMedium))
        Text(
            text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = DealSpacing.sm)
        )
    }
}

/** "Sell your unit for what you paid" and List your unit. */
@Composable
private fun SellPitchCard(onListUnit: () -> Unit) {
    PitchCard(
        title = stringResource(R.string.home_sell_pitch_title),
        button = stringResource(R.string.home_sell_list_unit),
        icon = DealIcons.Tag,
        onClick = onListUnit
    )
}

// The website shows the Zero fee · Zero overprice · Bank cheque strip only on the Buy tab's search card.

/** The Sell and Swap tabs' first card: a title, a line and one action. */
@Composable
internal fun PitchCard(
    title: String,
    button: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null
) {
    val colors = DealTheme.colors
    HomeCard(modifier) {
        Column(
            Modifier.padding(DealSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = colors.ink)
            if (text != null) {
                Text(text, style = MaterialTheme.typography.bodyLarge, color = colors.inkSoft)
            }
            IconButtonFilled(
                text = button,
                icon = icon,
                container = colors.brand,
                content = colors.onBrand,
                onClick = onClick,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/** "Free statement" button and warning hotline strip directly after the comparison section. */
@Composable
internal fun SellStatementStrip(
    onStatement: () -> Unit,
    onCall: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    HomeCard(modifier) {
        Column(
            Modifier.padding(DealSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            IconButtonFilled(
                text = stringResource(R.string.home_sell_free_statement),
                icon = DealIcons.ClipboardList,
                container = colors.accent,
                content = colors.onBrand,
                onClick = onStatement
            )
            FlowRow(
                modifier = Modifier
                    .clip(RoundedCornerShape(DealRadius.xl))
                    .background(colors.brandSoft.copy(alpha = 0.6f))
                    .border(
                        BorderStroke(DealSize.border, colors.brand.copy(alpha = 0.2f)),
                        RoundedCornerShape(DealRadius.xl)
                    )
                    .clickable(role = Role.Button, onClick = onCall)
                    .padding(horizontal = DealSpacing.md, vertical = DealSpacing.sm),
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    stringResource(R.string.home_sell_warning),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = colors.ink
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
                ) {
                    Icon(
                        DealIcons.Headphones,
                        contentDescription = null,
                        tint = colors.brand,
                        modifier = Modifier.size(DealSize.iconSmall)
                    )
                    Text(
                        stringResource(R.string.home_sell_call, SupportContacts.HOTLINE),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.brand
                    )
                }
                Text(
                    stringResource(R.string.home_sell_before_cancel),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted
                )
            }
        }
    }
}

/** "Why sell through DEAL?": advisor photo with the statement offer, then four reasons. */
@Composable
private fun WhySellSection(onStatement: () -> Unit) {
    val colors = DealTheme.colors
    Column(
        Modifier.fillMaxWidth().padding(vertical = DealSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Kicker(stringResource(R.string.home_why_kicker))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = DealSpacing.lg)
        ) {
            Text(
                stringResource(R.string.home_why_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = colors.brandInk
            )
            Spacer(Modifier.width(DealSpacing.xs))
            Image(
                painterResource(R.drawable.logo_deal),
                contentDescription = stringResource(R.string.app_name),
                modifier = Modifier.height(DealSize.iconLarge)
            )
            Spacer(Modifier.width(DealSpacing.xs))
            Text(
                stringResource(R.string.home_why_title_end),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = colors.brandInk
            )
        }
        StatementCard(onStatement)
        val reasons = listOf(
            Triple(DealIcons.SquareDollar, R.string.home_why1_title, R.string.home_why1_text),
            Triple(DealIcons.Headphones, R.string.home_why2_title, R.string.home_why2_text),
            Triple(DealIcons.EyeOff, R.string.home_why3_title, R.string.home_why3_text),
            Triple(DealIcons.Scale, R.string.home_why4_title, R.string.home_why4_text)
        )
        reasons.chunked(2).forEach { pair ->
            Row(
                Modifier.fillMaxWidth().height(
                    IntrinsicSize.Max
                ).padding(horizontal = DealSpacing.lg),
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
            ) {
                pair.forEach { (icon, title, text) -> ReasonCard(icon, title, text) }
            }
        }
    }
}

@Composable
private fun StatementCard(onStatement: () -> Unit) {
    val colors = DealTheme.colors
    HomeCard {
        Column {
            Box(Modifier.fillMaxWidth().height(PhotoHeight)) {
                AsyncImage(
                    model = SELL_PEOPLE_IMAGE,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize().background(colors.brand)
                )
                Box(
                    Modifier.matchParentSize().background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, colors.brand.copy(alpha = 0.7f))
                        )
                    )
                )
                Text(
                    stringResource(R.string.home_why_photo_caption),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBrand,
                    modifier = Modifier.align(Alignment.BottomStart).padding(DealSpacing.lg)
                )
            }
            Column(
                Modifier.padding(DealSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        DealIcons.ClipboardCheck,
                        contentDescription = null,
                        tint = colors.onBrand,
                        modifier = Modifier
                            .clip(RoundedCornerShape(DealRadius.xl))
                            .background(colors.brand)
                            .padding(DealSpacing.md)
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        stringResource(R.string.home_why_free),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.accent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(DealRadius.md))
                            .background(colors.accentSoft)
                            .padding(horizontal = DealSpacing.md, vertical = DealSpacing.xs)
                    )
                }
                Text(
                    stringResource(R.string.home_why_statement_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.ink
                )
                Text(
                    stringResource(R.string.home_why_statement_text),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.inkSoft
                )
                Button(
                    onClick = onStatement,
                    shape = RoundedCornerShape(DealRadius.xxl),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.brand,
                        contentColor = colors.onBrand
                    ),
                    modifier = Modifier.height(DealSize.buttonHeight)
                ) {
                    Text(
                        stringResource(R.string.home_get_statement),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private val PhotoHeight = DealSize.buttonHeight * 4

@Composable
private fun RowScope.ReasonCard(icon: ImageVector, title: Int, text: Int) {
    val colors = DealTheme.colors
    Column(
        Modifier
            .weight(1f)
            .fillMaxHeight()
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xxxl))
            .padding(DealSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = colors.brand,
            modifier = Modifier
                .clip(RoundedCornerShape(DealRadius.xl))
                .background(colors.brandSoft)
                .padding(DealSpacing.md)
        )
        Text(
            stringResource(title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.ink
        )
        Text(
            stringResource(text),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkSoft
        )
    }
}

private class SellRule(val icon: ImageVector, @StringRes val title: Int)

/** "Selling rules": the six rules every sale follows, then the verify-a-unit card. */
@Composable
internal fun SellRulesSection(onVerify: () -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val rules = listOf(
        SellRule(DealIcons.Wallet, R.string.home_sell_rule_fee_title),
        SellRule(DealIcons.Landmark, R.string.home_sell_rule_cheque_title),
        SellRule(DealIcons.Receipt, R.string.home_sell_rule_arrears_title),
        SellRule(DealIcons.EyeOff, R.string.home_sell_rule_privacy_title),
        SellRule(DealIcons.UserCheck, R.string.home_sell_rule_buyers_title),
        SellRule(DealIcons.Undo, R.string.home_sell_rule_withdraw_title)
    )
    Column(
        modifier.fillMaxWidth().padding(DealSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Text(
            stringResource(R.string.home_seller_rules),
            style = MaterialTheme.typography.headlineLarge,
            color = colors.brandInk,
            textAlign = TextAlign.Center
        )
        Text(
            stringResource(R.string.home_sell_rules_subtitle),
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
                    SellRuleCard(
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
private fun SellRuleCard(rule: SellRule, modifier: Modifier = Modifier) {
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

private val sellFaq = listOf(
    R.string.faq_arrears_q to R.string.faq_arrears_a,
    R.string.faq_money_back_q to R.string.faq_money_back_a,
    R.string.faq_keep_q to R.string.faq_keep_a,
    R.string.faq_privacy_q to R.string.faq_privacy_a,
    R.string.home_sell_faq_fee_q to R.string.home_sell_faq_fee_a,
    R.string.faq_protected_q to R.string.faq_protected_a
)

/** "Common questions" on Home > Sell: one answer open at a time, the first one open at start. */
@Composable
internal fun SellFaqSection(modifier: Modifier = Modifier) {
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
        sellFaq.forEachIndexed { index, (question, answer) ->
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

@Composable
private fun SellClosingCard(onStatement: () -> Unit, onWhatsApp: () -> Unit) {
    val colors = DealTheme.colors
    PhotoCtaCard(
        title = stringResource(R.string.home_sell_cta_title),
        text = stringResource(R.string.home_sell_cta_text)
    ) {
        IconButtonFilled(
            text = stringResource(R.string.home_get_statement),
            icon = DealIcons.ClipboardCheck,
            container = colors.accent,
            content = colors.onBrand,
            onClick = onStatement,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedButton(
            onClick = onWhatsApp,
            shape = RoundedCornerShape(DealRadius.xxl),
            border = BorderStroke(DealSize.border, colors.onBrand.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().height(DealSize.buttonHeight)
        ) {
            Icon(
                DealIcons.MessageCircle,
                contentDescription = null,
                tint = colors.onBrand,
                modifier = Modifier.size(DealSize.iconMedium)
            )
            Text(
                stringResource(R.string.home_whatsapp),
                style = MaterialTheme.typography.titleMedium,
                color = colors.onBrand,
                modifier = Modifier.padding(start = DealSpacing.sm)
            )
        }
    }
}

@DealPreviews
@Composable
private fun SellPitchPreview() {
    DealPreviewSurface {
        Column {
            SellPitchCard(onListUnit = {})
            SellStatementStrip(onStatement = {}, onCall = {})
            SellRulesSection(onVerify = {})
            SellFaqSection()
        }
    }
}
