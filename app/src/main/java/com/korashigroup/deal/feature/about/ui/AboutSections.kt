package com.korashigroup.deal.feature.about.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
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
import com.korashigroup.deal.core.model.BUYER_FEE_PERCENT
import com.korashigroup.deal.core.util.SupportContacts

private val HeroLogoHeight = 64.dp
private val InlineLogoHeight = 32.dp
private val WhatIconBox = 56.dp
private val PromiseIconBox = 48.dp

// Alphas of the problem cards on navy and of the contact card's text and outline, after the website
// (bg-white/[0.04], border-white/10, text-white/60, text-white/70, border-white/30).
private const val PROBLEM_CARD_ALPHA = 0.04f
private const val PROBLEM_BORDER_ALPHA = 0.1f
private const val PROBLEM_TEXT_ALPHA = 0.6f
private const val CONTACT_TEXT_ALPHA = 0.7f
private const val CONTACT_BORDER_ALPHA = 0.3f

/** One card of a section: icon, bold title and a line of explanation. */
private data class AboutItem(val icon: ImageVector, val title: String, val text: String)

private val page = Modifier.padding(horizontal = DealSpacing.pageHorizontal)

/** Big logo, "We are [logo]" and the one-line mission. */
@Composable
internal fun IntroSection(modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = DealSpacing.xxl, vertical = DealSpacing.xxxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xxl)
    ) {
        Image(
            painterResource(R.drawable.logo_deal),
            contentDescription = stringResource(R.string.header_logo),
            modifier = Modifier.height(HeroLogoHeight)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)
        ) {
            Text(
                stringResource(R.string.about_we_are),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
            Image(
                painterResource(R.drawable.logo_deal),
                contentDescription = stringResource(R.string.header_logo),
                modifier = Modifier.height(InlineLogoHeight)
            )
        }
        Text(
            stringResource(R.string.about_intro),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Normal,
            color = colors.inkSoft,
            textAlign = TextAlign.Center
        )
    }
}

/** Navy band with the three numbers that make cancelling with the developer hurt. */
@Composable
internal fun ProblemSection(modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val items = listOf(
        AboutItem(
            DealIcons.TrendingDown,
            stringResource(R.string.about_problem_penalty_value),
            stringResource(R.string.about_problem_penalty_text)
        ),
        AboutItem(
            DealIcons.Clock,
            stringResource(R.string.about_problem_wait_value),
            stringResource(R.string.about_problem_wait_text)
        ),
        AboutItem(
            DealIcons.Ban,
            stringResource(R.string.about_problem_warning_value),
            stringResource(R.string.about_problem_warning_text)
        )
    )
    Column(
        modifier
            .fillMaxWidth()
            .background(colors.brand)
            .padding(vertical = DealSpacing.xxxl)
            .then(page),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        SectionTitle(R.string.about_problem_title, colors.onBrand)
        items.forEach { item ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(DealRadius.xxxl))
                    .background(colors.onBrand.copy(alpha = PROBLEM_CARD_ALPHA))
                    .border(
                        BorderStroke(
                            DealSize.border,
                            colors.onBrand.copy(alpha = PROBLEM_BORDER_ALPHA)
                        ),
                        RoundedCornerShape(DealRadius.xxxl)
                    )
                    .padding(DealSpacing.xxl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
            ) {
                Icon(
                    item.icon,
                    contentDescription = null,
                    tint = colors.accentLight,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    item.title,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBrand,
                    textAlign = TextAlign.Center
                )
                Text(
                    item.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onBrand.copy(alpha = PROBLEM_TEXT_ALPHA),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/** Sellers, buyers and swappers; each card opens its tab, as on the website. */
@Composable
internal fun WhatWeDoSection(
    onSellers: () -> Unit,
    onBuyers: () -> Unit,
    onSwappers: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val items = listOf(
        AboutItem(
            DealIcons.Tag,
            stringResource(R.string.about_sellers_title),
            stringResource(R.string.about_sellers_text)
        ) to onSellers,
        AboutItem(
            DealIcons.Search,
            stringResource(R.string.about_buyers_title),
            stringResource(R.string.about_buyers_text)
        ) to onBuyers,
        AboutItem(
            DealIcons.Repeat,
            stringResource(R.string.about_swappers_title),
            stringResource(R.string.about_swappers_text)
        ) to onSwappers
    )
    Column(
        modifier
            .fillMaxWidth()
            .padding(vertical = DealSpacing.xxxl)
            .then(page),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        SectionTitle(R.string.about_what_title, colors.ink)
        items.forEach { (item, onClick) ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(DealRadius.xxxl))
                    .background(colors.surface)
                    .border(
                        BorderStroke(DealSize.border, colors.line),
                        RoundedCornerShape(DealRadius.xxxl)
                    )
                    .clickable(role = Role.Button, onClick = onClick)
                    .padding(DealSpacing.xxl),
                verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
            ) {
                Box(
                    Modifier
                        .size(WhatIconBox)
                        .clip(RoundedCornerShape(DealRadius.xxl))
                        .background(colors.brand),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        item.icon,
                        contentDescription = null,
                        tint = colors.onBrand,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    item.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.ink,
                    modifier = Modifier.padding(top = DealSpacing.md)
                )
                Text(item.text, style = MaterialTheme.typography.bodyLarge, color = colors.inkSoft)
            }
        }
    }
}

/** White band with four soft tiles: what DEAL does that a broker or the developer does not. */
@Composable
internal fun ApartSection(modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val items = listOf(
        AboutItem(
            DealIcons.CalendarClock,
            stringResource(R.string.about_apart_monthly_title),
            stringResource(R.string.about_apart_monthly_text)
        ),
        AboutItem(
            DealIcons.Repeat,
            stringResource(R.string.about_apart_swap_title),
            stringResource(R.string.about_apart_swap_text)
        ),
        AboutItem(
            DealIcons.Radar,
            stringResource(R.string.about_apart_track_title),
            stringResource(R.string.about_apart_track_text)
        ),
        AboutItem(
            DealIcons.ShieldCheck,
            stringResource(R.string.about_apart_review_title),
            stringResource(R.string.about_apart_review_text)
        )
    )
    Column(
        modifier
            .fillMaxWidth()
            .background(colors.surface)
            .padding(vertical = DealSpacing.xxxl)
            .then(page),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        SectionTitle(R.string.about_apart_title, colors.ink)
        items.forEach { item ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(DealRadius.xxxl))
                    .background(colors.paper)
                    .padding(DealSpacing.xxl),
                verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
            ) {
                Icon(
                    item.icon,
                    contentDescription = null,
                    tint = colors.ink,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    item.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.ink,
                    modifier = Modifier.padding(top = DealSpacing.sm)
                )
                Text(item.text, style = MaterialTheme.typography.bodyLarge, color = colors.muted)
            }
        }
    }
}

/** Clarity, safety, speed and fairness, then the link to "Your protection". */
@Composable
internal fun PromiseSection(onFullRules: () -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val items = listOf(
        AboutItem(
            DealIcons.Eye,
            stringResource(R.string.about_promise_clarity_title),
            stringResource(R.string.about_promise_clarity_text)
        ),
        AboutItem(
            DealIcons.Lock,
            stringResource(R.string.about_promise_safety_title),
            stringResource(R.string.about_promise_safety_text)
        ),
        AboutItem(
            DealIcons.Zap,
            stringResource(R.string.about_promise_speed_title),
            stringResource(R.string.about_promise_speed_text)
        ),
        AboutItem(
            DealIcons.Wallet,
            stringResource(R.string.about_promise_fairness_title),
            stringResource(R.string.about_promise_fairness_text, BUYER_FEE_PERCENT.toString())
        )
    )
    Column(
        modifier
            .fillMaxWidth()
            .padding(top = DealSpacing.xxxl)
            .then(page),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        SectionTitle(R.string.about_promise_title, colors.ink)
        items.forEach { item ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(DealRadius.xxxl))
                    .background(colors.surface)
                    .border(
                        BorderStroke(DealSize.border, colors.line),
                        RoundedCornerShape(DealRadius.xxxl)
                    )
                    .padding(DealSpacing.xl),
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)
            ) {
                Box(
                    Modifier
                        .size(PromiseIconBox)
                        .clip(RoundedCornerShape(DealRadius.xl))
                        .background(colors.brandSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(item.icon, contentDescription = null, tint = colors.brand)
                }
                Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs)) {
                    Text(
                        item.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.ink
                    )
                    Text(
                        item.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.inkSoft
                    )
                }
            }
        }
        TextButton(onClick = onFullRules) {
            Text(
                stringResource(R.string.about_full_rules),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.brand
            )
            Icon(
                DealIcons.ArrowForward,
                contentDescription = null,
                tint = colors.brand,
                modifier = Modifier.padding(start = DealSpacing.sm)
            )
        }
    }
}

/** Navy closing card: WhatsApp and the hotline. */
@Composable
internal fun ContactCard(
    onWhatsApp: () -> Unit,
    onHotline: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    Column(
        modifier
            .then(page)
            .padding(top = DealSpacing.xxxl)
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.brandInk)
            .padding(horizontal = DealSpacing.xxl, vertical = DealSpacing.xxxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Text(
            stringResource(R.string.about_contact_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = colors.onBrand,
            textAlign = TextAlign.Center
        )
        Text(
            stringResource(R.string.about_contact_text),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onBrand.copy(alpha = CONTACT_TEXT_ALPHA),
            textAlign = TextAlign.Center
        )
        Button(
            onClick = onWhatsApp,
            shape = RoundedCornerShape(DealRadius.xxl),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.accent,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = DealSpacing.sm)
                .height(DealSize.buttonHeight)
        ) {
            Icon(
                DealIcons.MessageCircle,
                contentDescription = null,
                modifier = Modifier.size(DealSize.iconLarge)
            )
            Text(
                stringResource(R.string.home_whatsapp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = DealSize.buttonIconGap)
            )
        }
        OutlinedButton(
            onClick = onHotline,
            shape = RoundedCornerShape(DealRadius.xxl),
            border = BorderStroke(
                DealSize.border,
                colors.onBrand.copy(alpha = CONTACT_BORDER_ALPHA)
            ),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onBrand),
            modifier = Modifier
                .fillMaxWidth()
                .height(DealSize.buttonHeight)
        ) {
            Icon(
                DealIcons.Phone,
                contentDescription = null,
                modifier = Modifier.size(DealSize.iconLarge)
            )
            Text(
                SupportContacts.HOTLINE,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = DealSize.buttonIconGap)
            )
        }
    }
}

@Composable
private fun SectionTitle(@StringRes title: Int, color: Color) {
    Text(
        stringResource(title),
        style = MaterialTheme.typography.headlineLarge,
        fontWeight = FontWeight.Bold,
        color = color,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = DealSpacing.sm)
    )
}

@DealPreviews
@Composable
private fun PromiseSectionPreview() {
    DealPreviewSurface { PromiseSection(onFullRules = {}) }
}

@DealPreviews
@Composable
private fun ContactCardPreview() {
    DealPreviewSurface { ContactCard(onWhatsApp = {}, onHotline = {}) }
}
