package com.korashigroup.deal.feature.home.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.layout.ContentScale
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
import com.korashigroup.deal.core.model.BUYER_FEE_PERCENT

/** House-and-keys photo the website uses behind its closing card (its settings' keysImage). */
internal const val HOME_CTA_IMAGE =
    "https://images.unsplash.com/photo-1560518883-ce09059eeffa?auto=format&fit=crop&w=1200&q=70"

internal data class Step(val icon: ImageVector, val title: Int, val text: Int)

/** "Four steps, that's it": numbered cards in a 2×2 grid. */
@Composable
internal fun StepsSection(steps: List<Step>, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Column(
        modifier.fillMaxWidth().padding(DealSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        Text(
            stringResource(R.string.home_steps_kicker),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.onBrand,
            modifier = Modifier
                .clip(CircleShape)
                .background(colors.accent)
                .padding(horizontal = DealSpacing.xl, vertical = DealSpacing.sm)
        )
        Text(
            stringResource(R.string.home_steps_title),
            style = MaterialTheme.typography.headlineLarge,
            color = colors.brandInk,
            textAlign = TextAlign.Center
        )
        steps.chunked(2).forEachIndexed { row, pair ->
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
            ) {
                pair.forEachIndexed { column, step ->
                    StepCard(
                        number = row * 2 + column + 1,
                        step = step,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun StepCard(number: Int, step: Step, modifier: Modifier) {
    val colors = DealTheme.colors
    Column(
        modifier
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.sandSoft)
            .border(BorderStroke(DealSize.border, colors.sand), RoundedCornerShape(DealRadius.xxxl))
            .padding(DealSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        Box {
            Icon(
                step.icon,
                contentDescription = null,
                tint = colors.brand,
                modifier = Modifier
                    .padding(DealSpacing.xs)
                    .clip(CircleShape)
                    .background(colors.sand)
                    .padding(DealSpacing.xl)
            )
            Text(
                number.toString(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = colors.onBrand,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .size(DealSize.iconLarge)
                    .clip(CircleShape)
                    .background(colors.accent)
            )
        }
        Text(
            stringResource(step.title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.ink,
            textAlign = TextAlign.Center
        )
        Text(
            stringResource(step.text),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.muted,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * "Your money stays safe": six rule tiles, the seller and buyer rules buttons and the verify card. Pass a null
 * [onVerify] to leave the verify card out, as the Your protection page does.
 */
@Composable
fun SafetySection(
    onSellerRules: () -> Unit,
    onBuyerRules: () -> Unit,
    onVerify: (() -> Unit)?,
    modifier: Modifier = Modifier,
    swap: Boolean = false
) {
    val colors = DealTheme.colors
    // On Swap there is no buyer paying up front, so the first rule is the notarised transfer (iOS app).
    val firstTile = if (swap) {
        DealIcons.ShieldCheck to stringResource(R.string.home_safe_notarised)
    } else {
        DealIcons.Hand to stringResource(R.string.home_safe_no_money)
    }
    val tiles = listOf(
        firstTile,
        DealIcons.Landmark to stringResource(R.string.home_safe_bank_cheque),
        DealIcons.Ban to stringResource(R.string.home_safe_zero_overprice),
        DealIcons.FileText to stringResource(R.string.home_safe_dues),
        DealIcons.UserCheck to stringResource(R.string.home_safe_owners),
        DealIcons.Percent to
            stringResource(R.string.home_safe_buyer_fee, BUYER_FEE_PERCENT.toString())
    )
    Column(
        modifier.fillMaxWidth().padding(DealSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Text(
            stringResource(R.string.home_safe_title),
            style = MaterialTheme.typography.headlineLarge,
            color = colors.brandInk,
            textAlign = TextAlign.Center
        )
        Text(
            stringResource(R.string.home_safe_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.muted,
            textAlign = TextAlign.Center
        )
        tiles.chunked(2).forEach { pair ->
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
            ) {
                pair.forEach { (icon, text) ->
                    RuleTile(icon, text, Modifier.weight(1f).fillMaxHeight())
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            RulesButton(
                stringResource(R.string.home_seller_rules),
                onSellerRules,
                Modifier.weight(1f)
            )
            RulesButton(
                stringResource(R.string.home_buyer_rules),
                onBuyerRules,
                Modifier.weight(1f)
            )
        }
        if (onVerify != null) VerifyCard(onVerify)
    }
}

@Composable
private fun RuleTile(icon: ImageVector, text: String, modifier: Modifier) {
    val colors = DealTheme.colors
    Column(
        modifier
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xxxl))
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = colors.brand,
            modifier = Modifier
                .clip(RoundedCornerShape(DealRadius.xl))
                .background(colors.brandSoft)
                .padding(DealSpacing.lg)
        )
        Text(
            text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.ink
        )
    }
}

@Composable
private fun RulesButton(text: String, onClick: () -> Unit, modifier: Modifier) {
    val colors = DealTheme.colors
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(DealRadius.xxxl),
        border = BorderStroke(DealSize.border, colors.line),
        modifier = modifier.height(DealSize.buttonHeight)
    ) {
        Icon(
            DealIcons.Newspaper,
            contentDescription = null,
            tint = colors.ink,
            modifier = Modifier.size(DealSize.iconMedium)
        )
        Text(
            text,
            style = MaterialTheme.typography.titleSmall,
            color = colors.ink,
            modifier = Modifier.padding(start = DealSpacing.sm)
        )
    }
}

@Composable
private fun VerifyCard(onClick: () -> Unit) {
    val colors = DealTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xxxl))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(DealSpacing.lg),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            DealIcons.ShieldCheck,
            contentDescription = null,
            tint = colors.onBrand,
            modifier = Modifier
                .clip(RoundedCornerShape(DealRadius.xl))
                .background(colors.brand)
                .padding(DealSpacing.lg)
        )
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(R.string.home_verify_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
            Text(
                stringResource(R.string.home_verify_text),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted
            )
        }
    }
}

/** Closing card of Home > Buy: house photo, short text and "See all deals". */
@Composable
fun BuyClosingCard(onSeeAll: () -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    PhotoCtaCard(
        title = stringResource(R.string.home_buy_cta_title),
        text = stringResource(R.string.home_buy_cta_text),
        modifier = modifier
    ) {
        Button(
            onClick = onSeeAll,
            shape = RoundedCornerShape(DealRadius.xxl),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.surface,
                contentColor = colors.brand
            ),
            modifier = Modifier.fillMaxWidth().height(DealSize.buttonHeight)
        ) {
            Icon(
                DealIcons.Search,
                contentDescription = null,
                modifier = Modifier.size(DealSize.iconMedium)
            )
            Text(
                stringResource(R.string.home_buy_cta_button),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = DealSpacing.sm)
            )
        }
    }
}

/** A dark card over the house-and-keys photo: title, text and the tab's buttons (every Home tab ends with one). */
@Composable
internal fun PhotoCtaCard(
    title: String,
    text: String,
    modifier: Modifier = Modifier,
    buttons: @Composable ColumnScope.() -> Unit
) {
    val colors = DealTheme.colors
    Box(
        modifier
            .fillMaxWidth()
            .padding(DealSpacing.lg)
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.brandInk)
    ) {
        AsyncImage(
            model = HOME_CTA_IMAGE,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(Modifier.matchParentSize().background(colors.brandInk.copy(alpha = 0.75f)))
        Column(
            Modifier.padding(DealSpacing.xxl),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = colors.onBrand)
            Text(
                text,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onBrand.copy(alpha = 0.85f)
            )
            buttons()
        }
    }
}

@Composable
internal fun buySteps(): List<Step> = listOf(
    Step(DealIcons.FileText, R.string.home_buy_step1_title, R.string.home_buy_step1_text),
    Step(DealIcons.Users, R.string.home_buy_step2_title, R.string.home_buy_step2_text),
    Step(DealIcons.FileSearch, R.string.home_buy_step3_title, R.string.home_buy_step3_text),
    Step(DealIcons.Home, R.string.home_buy_step4_title, R.string.home_buy_step4_text)
)

@DealPreviews
@Composable
private fun StepsSectionPreview() {
    DealPreviewSurface { StepsSection(buySteps()) }
}

@DealPreviews
@Composable
private fun SafetySectionPreview() {
    DealPreviewSurface { SafetySection(onSellerRules = {}, onBuyerRules = {}, onVerify = {}) }
}

@DealPreviews
@Composable
private fun BuyClosingCardPreview() {
    DealPreviewSurface { BuyClosingCard(onSeeAll = {}) }
}
