package com.korashigroup.deal.core.ui.unit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.model.cashRequired
import com.korashigroup.deal.core.model.discountPercent
import com.korashigroup.deal.core.model.hasSellerDiscount
import com.korashigroup.deal.core.model.savingsPercent
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.util.formatNumber
import kotlin.math.roundToLong

/** Width / height of the card, after the iOS app (a tall photo card). */
private const val CARD_ASPECT_RATIO = 0.68f

private val PreviewWidth = 320.dp

/** Alpha of the white "glass" chips and buttons drawn over the photo. */
private const val GLASS_ALPHA = 0.18f

/**
 * The unit card from the iOS app: the unit's first photo fills the card and the facts sit on a dark gradient at
 * the bottom. Used on Home, Buy, similar units and favourites. Numbers follow the website (`UnitPricing.kt`).
 *
 * @param inBudget shows the "In budget" tag, for lists filtered by the user's budget.
 * @param onFavouriteClick shows the heart when set.
 * @param saved fills the heart in red, as on the iOS Saved screen.
 */
@Composable
fun UnitCard(
    unit: UnitListing,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    inBudget: Boolean = false,
    onFavouriteClick: (() -> Unit)? = null,
    saved: Boolean = false,
    onCompareClick: (() -> Unit)? = null,
    isCompared: Boolean = false
) {
    val colors = DealTheme.colors
    Box(
        modifier
            .aspectRatio(CARD_ASPECT_RATIO)
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.brand)
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        AsyncImage(
            model = unit.images.firstOrNull(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.25f to Color.Transparent,
                        0.6f to colors.brandInk.copy(alpha = 0.75f),
                        1f to colors.brandInk.copy(alpha = 0.95f)
                    )
                )
        )
        TopBadges(
            unit = unit,
            onFavouriteClick = onFavouriteClick,
            saved = saved,
            onCompareClick = onCompareClick,
            isCompared = isCompared,
            modifier = Modifier.align(Alignment.TopStart)
        )
        CardFacts(unit, inBudget, onClick, Modifier.align(Alignment.BottomStart))
    }
}

@Composable
private fun TopBadges(
    unit: UnitListing,
    onFavouriteClick: (() -> Unit)?,
    saved: Boolean,
    onCompareClick: (() -> Unit)?,
    isCompared: Boolean,
    modifier: Modifier
) {
    val colors = DealTheme.colors
    Row(
        modifier
            .fillMaxWidth()
            .padding(DealSpacing.lg),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
            if (unit.hasSellerDiscount) {
                Badge(
                    text = stringResource(R.string.unit_card_deal_off, unit.discountPercent),
                    icon = DealIcons.Flame,
                    container = colors.accent
                )
            }
            if (unit.terms.negotiable) {
                Badge(
                    text = stringResource(R.string.unit_card_negotiable),
                    icon = DealIcons.TrendingDown,
                    container = colors.success
                )
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onCompareClick != null) {
                Surface(
                    onClick = onCompareClick,
                    shape = CircleShape,
                    color = if (isCompared) colors.brand else colors.surface,
                    contentColor = if (isCompared) colors.onBrand else colors.ink,
                    modifier = Modifier.size(DealSize.headerButton)
                ) {
                    Icon(
                        DealIcons.ArrowLeftRight,
                        contentDescription = stringResource(
                            if (isCompared) {
                                R.string.unit_card_uncompare
                            } else {
                                R.string.unit_card_compare
                            }
                        ),
                        modifier = Modifier.padding(DealSpacing.md)
                    )
                }
            }
            if (onFavouriteClick != null) {
                Surface(
                    onClick = onFavouriteClick,
                    shape = CircleShape,
                    color = colors.surface,
                    contentColor = if (saved) colors.danger else colors.ink,
                    modifier = Modifier.size(DealSize.headerButton)
                ) {
                    Icon(
                        if (saved) DealIcons.HeartFilled else DealIcons.Heart,
                        contentDescription = stringResource(
                            if (saved) R.string.unit_card_unsave else R.string.unit_card_save
                        ),
                        modifier = Modifier.padding(DealSpacing.md)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CardFacts(
    unit: UnitListing,
    inBudget: Boolean,
    onClick: () -> Unit,
    modifier: Modifier
) {
    val colors = DealTheme.colors
    val language = appLanguage()
    val onPhoto = colors.onBrand
    Column(
        modifier
            .fillMaxWidth()
            .padding(DealSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (unit.verification.verifiedContract) {
                Badge(
                    text = stringResource(R.string.unit_card_verified),
                    icon = DealIcons.BadgeCheck,
                    container = colors.ink.copy(alpha = 0.6f)
                )
            }
            Spacer(Modifier.weight(1f))
            if (inBudget) {
                Text(
                    stringResource(R.string.unit_card_in_budget),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.brandInk,
                    modifier = Modifier
                        .clip(RoundedCornerShape(DealRadius.lg))
                        .background(colors.surface)
                        .padding(horizontal = DealSpacing.md, vertical = DealSpacing.xs)
                )
            }
        }
        Text(
            unit.compound.get(language),
            style = MaterialTheme.typography.headlineSmall,
            color = onPhoto,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        LocationLine(unit, language)
        Text(
            stringResource(R.string.unit_card_cash_required),
            style = MaterialTheme.typography.bodyMedium,
            color = onPhoto.copy(alpha = 0.8f)
        )
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
        ) {
            Text(
                stringResource(R.string.price_egp, formatNumber(unit.cashRequired)),
                style = MaterialTheme.typography.headlineSmall,
                color = onPhoto,
                maxLines = 1
            )
            if (unit.hasSellerDiscount) {
                Text(
                    stringResource(R.string.price_egp, formatNumber(unit.price.paidCash)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = onPhoto.copy(alpha = 0.6f),
                    textDecoration = TextDecoration.LineThrough,
                    maxLines = 1
                )
            }
        }
        FactChips(unit, language)
        Spacer(Modifier.height(DealSpacing.xs))
        OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(DealRadius.xxxl),
            border = BorderStroke(DealSize.border, onPhoto.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(DealSize.buttonHeight)
        ) {
            Text(
                stringResource(R.string.unit_card_more_details),
                style = MaterialTheme.typography.titleMedium,
                color = onPhoto
            )
        }
    }
}

@Composable
private fun LocationLine(unit: UnitListing, language: String) {
    val onPhoto = DealTheme.colors.onBrand.copy(alpha = 0.85f)
    val parts = listOf(unit.place.location.get(language), unit.developer.get(language)).filter {
        it.isNotBlank()
    }
    if (parts.isEmpty()) return
    Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)) {
        Icon(
            DealIcons.MapPin,
            contentDescription = null,
            tint = onPhoto,
            modifier = Modifier.size(DealSize.iconMedium)
        )
        Text(
            parts.joinToString(" · "),
            style = MaterialTheme.typography.bodyLarge,
            color = onPhoto,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FactChips(unit: UnitListing, language: String) {
    val colors = DealTheme.colors
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        unit.type.get(language).takeIf { it.isNotBlank() }?.let { FactChip(it) }
        if (unit.specs.bedrooms > 0) {
            FactChip(stringResource(R.string.unit_card_beds, formatNumber(unit.specs.bedrooms)))
        }
        if (unit.specs.areaM2 > 0) {
            FactChip(
                stringResource(
                    R.string.unit_card_area,
                    formatNumber(unit.specs.areaM2.roundToLong())
                )
            )
        }
        if (unit.savingsPercent > 0) {
            FactChip(
                stringResource(R.string.unit_card_savings, unit.savingsPercent),
                container = colors.accent
            )
        }
    }
}

@Composable
private fun FactChip(
    text: String,
    container: Color = DealTheme.colors.onBrand.copy(alpha = GLASS_ALPHA)
) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = DealTheme.colors.onBrand,
        maxLines = 1,
        modifier = Modifier
            .clip(CircleShape)
            .background(container)
            .padding(horizontal = DealSpacing.md, vertical = DealSpacing.xs)
    )
}

@Composable
private fun Badge(text: String, icon: ImageVector, container: Color) {
    Row(
        Modifier
            .clip(CircleShape)
            .background(container)
            .padding(horizontal = DealSpacing.md, vertical = DealSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = DealTheme.colors.onBrand,
            modifier = Modifier.size(DealSize.iconMedium)
        )
        Text(
            text,
            style = MaterialTheme.typography.titleSmall,
            color = DealTheme.colors.onBrand,
            fontWeight = FontWeight.Bold
        )
    }
}

@DealPreviews
@Composable
private fun UnitCardPreview() {
    DealPreviewSurface {
        UnitCard(
            unit = previewUnit,
            onClick = {},
            inBudget = true,
            onFavouriteClick = {},
            modifier = Modifier.width(PreviewWidth)
        )
    }
}

@DealPreviews
@Composable
private fun UnitCardPlainPreview() {
    DealPreviewSurface {
        UnitCard(
            unit = previewUnitPlain,
            onClick = {},
            modifier = Modifier.width(PreviewWidth)
        )
    }
}
