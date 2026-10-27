package com.korashigroup.deal.feature.home.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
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
import com.korashigroup.deal.core.util.SupportContacts
import com.korashigroup.deal.feature.home.domain.CancellationEstimate

/** Advisor photo the website uses in "Why sell through DEAL" (its settings' peopleImage). */
private const val SELL_PEOPLE_IMAGE =
    "https://images.unsplash.com/photo-1600880292203-757bb62b4baf?auto=format&fit=crop&w=1200&q=70"

internal const val HOME_SELL_LIST_TAG = "home_sell_list"

// Home > Sell my unit, in the iOS order. Everything is static except the cancellation calculator.
@Composable
internal fun SellHomeContent(estimate: CancellationEstimate, onIntent: (HomeIntent) -> Unit) {
    val listUnit = { onIntent(HomeIntent.ListUnitClicked) }
    val statement = { onIntent(HomeIntent.StatementClicked) }
    LazyColumn(Modifier.fillMaxSize().testTag(HOME_SELL_LIST_TAG)) {
        item(key = "hero") { HomeHero(sellHeroContent()) }
        item(key = "pitch") { SellPitchCard(onListUnit = listUnit) }
        item(key = "benefits") {
            SellBenefitsCard(
                onListUnit = listUnit,
                onStatement = statement,
                onCall = { onIntent(HomeIntent.HotlineClicked) }
            )
        }
        item(key = "steps") { StepsSection(sellSteps()) }
        item(key = "calculator") { CancellationSection(estimate, onIntent) }
        item(key = "why") { WhySellSection(onStatement = statement) }
        item(key = "compare") { CompareSection(onListUnit = listUnit) }
        item(key = "safety") {
            SafetySection(
                onSellerRules = { onIntent(HomeIntent.SellerRulesClicked) },
                onBuyerRules = { onIntent(HomeIntent.BuyerRulesClicked) },
                onVerify = { onIntent(HomeIntent.VerifyUnitClicked) }
            )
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
    tiles = listOf(
        HeroTile(
            DealIcons.ShieldCheck,
            R.string.home_sell_card1_title,
            R.string.home_sell_card1_text
        ),
        HeroTile(DealIcons.Receipt, R.string.home_sell_card2_title, R.string.home_sell_card2_text),
        HeroTile(DealIcons.EyeOff, R.string.home_sell_card3_title, R.string.home_sell_card3_text)
    )
)

@Composable
internal fun sellSteps(): List<Step> = listOf(
    Step(DealIcons.FileText, R.string.home_sell_step1_title, R.string.home_sell_step1_text),
    Step(DealIcons.Users, R.string.home_sell_step2_title, R.string.home_sell_step2_text),
    Step(DealIcons.FileSearch, R.string.home_sell_step3_title, R.string.home_sell_step3_text),
    Step(DealIcons.Home, R.string.home_sell_step4_title, R.string.home_sell_step4_text)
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

/** "Sell your unit for what you paid": List your unit, then Zero fee · Zero overprice · Bank cheque. */
@Composable
private fun SellPitchCard(onListUnit: () -> Unit) {
    PitchCard(
        title = stringResource(R.string.home_sell_pitch_title),
        text = stringResource(R.string.home_sell_pitch_text),
        button = stringResource(R.string.home_sell_list_unit),
        icon = DealIcons.Tag,
        onClick = onListUnit
    )
}

/** The Sell and Swap tabs' first card: a title, a line, one action, and the three promises underneath. */
@Composable
internal fun PitchCard(
    title: String,
    text: String,
    button: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val colors = DealTheme.colors
    HomeCard {
        Column {
            Column(
                Modifier.padding(DealSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = colors.ink)
                Text(text, style = MaterialTheme.typography.bodyLarge, color = colors.inkSoft)
                IconButtonFilled(
                    text = button,
                    icon = icon,
                    container = colors.brand,
                    content = colors.onBrand,
                    onClick = onClick,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            HorizontalDivider(color = colors.line)
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).background(colors.sandSoft)) {
                PitchStat(R.string.home_sell_stat_zero, R.string.home_sell_stat_seller_fee)
                VerticalDivider(color = colors.line)
                PitchStat(R.string.home_sell_stat_zero, R.string.home_sell_stat_overprice)
                VerticalDivider(color = colors.line)
                PitchStat(R.string.home_sell_stat_cheque, R.string.home_sell_stat_at_developer)
            }
        }
    }
}

@Composable
private fun RowScope.PitchStat(value: Int, label: Int) {
    val colors = DealTheme.colors
    Column(
        Modifier.weight(
            1f
        ).fillMaxHeight().padding(vertical = DealSpacing.xl, horizontal = DealSpacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            stringResource(value),
            style = MaterialTheme.typography.titleLarge,
            color = colors.brand,
            textAlign = TextAlign.Center
        )
        Text(
            stringResource(label),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.ink,
            textAlign = TextAlign.Center
        )
    }
}

/** Three benefit tiles, List your unit, Free statement and the hotline row for a developer's warning. */
@Composable
private fun SellBenefitsCard(onListUnit: () -> Unit, onStatement: () -> Unit, onCall: () -> Unit) {
    val colors = DealTheme.colors
    HomeCard {
        Column(
            Modifier.padding(DealSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
        ) {
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
            ) {
                BenefitTile(
                    DealIcons.FileText,
                    colors.accent,
                    colors.accentSoft,
                    R.string.home_sell_benefit1_title,
                    R.string.home_sell_benefit1_text
                )
                BenefitTile(
                    DealIcons.EyeOff,
                    colors.brand,
                    colors.brandSoft,
                    R.string.home_sell_benefit2_title,
                    R.string.home_sell_benefit2_text
                )
                BenefitTile(
                    DealIcons.ClipboardList,
                    colors.success,
                    colors.successSoft,
                    R.string.home_sell_benefit3_title,
                    R.string.home_sell_benefit3_text
                )
            }
            HorizontalDivider(color = colors.line)
            IconButtonFilled(
                text = stringResource(R.string.home_sell_list_unit),
                icon = DealIcons.Tag,
                container = colors.accent,
                content = colors.onBrand,
                onClick = onListUnit,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedButton(
                onClick = onStatement,
                shape = RoundedCornerShape(DealRadius.xxl),
                border = BorderStroke(DealSize.border, colors.line),
                modifier = Modifier.fillMaxWidth().height(DealSize.buttonHeight)
            ) {
                Icon(
                    DealIcons.ClipboardList,
                    contentDescription = null,
                    tint = colors.ink,
                    modifier = Modifier.size(DealSize.iconMedium)
                )
                Text(
                    stringResource(R.string.home_sell_free_statement),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.ink,
                    modifier = Modifier.padding(start = DealSpacing.sm)
                )
            }
            WarningCallRow(onCall)
        }
    }
}

@Composable
private fun RowScope.BenefitTile(
    icon: ImageVector,
    tint: Color,
    tintSoft: Color,
    title: Int,
    text: Int
) {
    val colors = DealTheme.colors
    Column(
        Modifier
            .weight(1f)
            .fillMaxHeight()
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.paper)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xxxl))
            .padding(DealSpacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .clip(RoundedCornerShape(DealRadius.xl))
                .background(tintSoft)
                .padding(DealSpacing.md)
        )
        Text(
            stringResource(title),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = colors.ink,
            textAlign = TextAlign.Center
        )
        Text(
            stringResource(text),
            style = MaterialTheme.typography.bodySmall,
            color = colors.muted,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun WarningCallRow(onCall: () -> Unit) {
    val colors = DealTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxl))
            .background(colors.infoSoft)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xxl))
            .clickable(role = Role.Button, onClick = onCall)
            .padding(DealSpacing.lg),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Text(
            stringResource(R.string.home_sell_warning),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = colors.ink,
            modifier = Modifier.weight(1f)
        )
        Icon(
            DealIcons.Headphones,
            contentDescription = null,
            tint = colors.brand,
            modifier = Modifier.size(DealSize.iconLarge)
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                stringResource(R.string.home_sell_call, SupportContacts.HOTLINE),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.brand
            )
            Text(
                stringResource(R.string.home_sell_before_cancel),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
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
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm),
            modifier = Modifier.padding(horizontal = DealSpacing.lg)
        ) {
            Text(
                stringResource(R.string.home_why_title),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.brandInk
            )
            Image(
                painterResource(R.drawable.logo_deal),
                contentDescription = stringResource(R.string.app_name),
                modifier = Modifier.height(DealSize.headerLogoHeight)
            )
            Text(
                stringResource(R.string.home_why_title_end),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.brandInk
            )
        }
        StatementCard(onStatement)
        val reasons = listOf(
            Triple(DealIcons.SquareDollar, R.string.home_why1_title, R.string.home_why1_text),
            Triple(DealIcons.Headphones, R.string.home_why2_title, R.string.home_why2_text),
            Triple(DealIcons.EyeOff, R.string.home_why3_title, R.string.home_why3_text),
            Triple(DealIcons.Weight, R.string.home_why4_title, R.string.home_why4_text)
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
                        DealIcons.ClipboardList,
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
                        color = colors.accentInk,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.accentSoft)
                            .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.xs)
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

@Composable
private fun SellClosingCard(onStatement: () -> Unit, onWhatsApp: () -> Unit) {
    val colors = DealTheme.colors
    PhotoCtaCard(
        title = stringResource(R.string.home_sell_cta_title),
        text = stringResource(R.string.home_sell_cta_text)
    ) {
        IconButtonFilled(
            text = stringResource(R.string.home_get_statement),
            icon = DealIcons.ClipboardList,
            container = colors.surface,
            content = colors.brand,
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
            SellBenefitsCard(onListUnit = {}, onStatement = {}, onCall = {})
        }
    }
}
