package com.korashigroup.deal.feature.home.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import coil3.compose.AsyncImage
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme

/** Hero photo the website uses on Home (its settings' heroImage). */
internal const val HOME_HERO_IMAGE =
    "https://images.unsplash.com/photo-1600596542815-ffad4c1539a9?auto=format&fit=crop&w=1200&q=80"

// The glass card over the hero photo: white at low alpha, as in the iOS app.
private const val GLASS_ALPHA = 0.1f
private const val GLASS_BORDER_ALPHA = 0.25f

internal data class HeroTile(val icon: ImageVector, val title: Int, val text: Int)

/** The copy of a Home tab's hero: badge, two-part headline, lead and body, check points and glass tiles. */
internal data class HeroContent(
    val badge: Int,
    val line1: Int,
    val line2: Int,
    val lead: Int,
    val body: Int,
    val points: List<Int>,
    val tiles: List<HeroTile>
)

/** Top of Home > Buy: photo, badge, headline, lead text and check points. */
@Composable
fun BuyHero(modifier: Modifier = Modifier) {
    HomeHero(
        HeroContent(
            badge = R.string.home_buy_badge,
            line1 = R.string.home_buy_line1,
            line2 = R.string.home_buy_line2,
            lead = R.string.home_buy_lead,
            body = R.string.home_buy_body,
            points = listOf(
                R.string.home_buy_point1,
                R.string.home_buy_point2,
                R.string.home_buy_point3,
                R.string.home_buy_point4
            ),
            // The website dropped the Buy hero's three tiles (2026-11-09); Sell and Swap keep theirs.
            tiles = emptyList()
        ),
        modifier
    )
}

/** The hero every Home tab opens with (Buy, Sell, Swap share the layout, only the copy changes). */
@Composable
internal fun HomeHero(content: HeroContent, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val onPhoto = colors.onBrand
    Box(modifier.fillMaxWidth()) {
        AsyncImage(
            model = HOME_HERO_IMAGE,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
                .background(colors.brand)
        )
        Box(Modifier.matchParentSize().background(colors.brandInk.copy(alpha = 0.55f)))
        Column(
            Modifier
                .padding(DealSpacing.lg)
                .clip(RoundedCornerShape(DealRadius.xxxl))
                .background(onPhoto.copy(alpha = GLASS_ALPHA))
                .border(
                    BorderStroke(DealSize.border, onPhoto.copy(alpha = GLASS_BORDER_ALPHA)),
                    RoundedCornerShape(DealRadius.xxxl)
                )
                .padding(DealSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
        ) {
            HeroBadge(stringResource(content.badge))
            Text(
                buildAnnotatedString {
                    append(stringResource(content.line1))
                    append("\n")
                    withStyle(
                        SpanStyle(
                            color = colors.accentLight,
                            textDecoration = TextDecoration.Underline
                        )
                    ) {
                        append(stringResource(content.line2))
                    }
                },
                style = MaterialTheme.typography.headlineLarge,
                color = onPhoto
            )
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = colors.accentLight, fontWeight = FontWeight.Bold)) {
                        append(stringResource(content.lead))
                    }
                    append(" ")
                    append(stringResource(content.body))
                },
                style = MaterialTheme.typography.bodyLarge,
                color = onPhoto
            )
            content.points.forEach { CheckPoint(stringResource(it)) }
            content.tiles.forEach { GlassTile(it) }
        }
    }
}

@Composable
private fun HeroBadge(text: String) {
    val colors = DealTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .border(
                BorderStroke(DealSize.border, colors.onBrand.copy(alpha = GLASS_BORDER_ALPHA)),
                RoundedCornerShape(DealRadius.xxxl)
            )
            .padding(DealSpacing.lg),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(DealIcons.ShieldCheck, contentDescription = null, tint = colors.accentLight)
        Text(
            text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.onBrand
        )
    }
}

@Composable
private fun CheckPoint(text: String) {
    val colors = DealTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
        Surface(shape = CircleShape, color = colors.accent, contentColor = colors.onBrand) {
            Icon(
                DealIcons.Check,
                contentDescription = null,
                modifier = Modifier.padding(DealSpacing.xs).size(DealSize.iconSmall)
            )
        }
        val annotatedText = buildAnnotatedString {
            val pattern = Regex("""(مجاناً?|\bfree\b)""", RegexOption.IGNORE_CASE)
            var lastIndex = 0
            for (match in pattern.findAll(text)) {
                if (match.range.first > lastIndex) {
                    append(text.substring(lastIndex, match.range.first))
                }
                withStyle(
                    SpanStyle(
                        color = colors.accentLight,
                        fontWeight = FontWeight.Bold
                    )
                ) {
                    append(match.value)
                }
                lastIndex = match.range.last + 1
            }
            if (lastIndex < text.length) {
                append(text.substring(lastIndex))
            }
        }
        Text(annotatedText, style = MaterialTheme.typography.bodyLarge, color = colors.onBrand)
    }
}

@Composable
private fun GlassTile(tile: HeroTile) {
    val colors = DealTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxl))
            .background(colors.onBrand.copy(alpha = GLASS_ALPHA))
            .border(
                BorderStroke(DealSize.border, colors.onBrand.copy(alpha = GLASS_BORDER_ALPHA)),
                RoundedCornerShape(DealRadius.xxl)
            )
            .padding(DealSpacing.lg),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            tile.icon,
            contentDescription = null,
            tint = colors.accentLight,
            modifier = Modifier
                .clip(RoundedCornerShape(DealRadius.xl))
                .border(
                    BorderStroke(DealSize.border, colors.accentLight),
                    RoundedCornerShape(DealRadius.xl)
                )
                .background(colors.accentLight.copy(alpha = 0.15f))
                .padding(DealSpacing.md)
        )
        Column {
            Text(
                stringResource(tile.title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onBrand
            )
            Text(
                stringResource(tile.text),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onBrand.copy(alpha = 0.75f)
            )
        }
    }
}

@DealPreviews
@Composable
private fun BuyHeroPreview() {
    DealPreviewSurface { BuyHero() }
}
