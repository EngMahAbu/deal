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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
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
import com.korashigroup.deal.core.model.hasSellerDiscount
import com.korashigroup.deal.core.model.isReadyNow
import com.korashigroup.deal.core.model.savings
import com.korashigroup.deal.core.model.sellerDiscount
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.ui.compactAmount
import com.korashigroup.deal.core.util.formatNumber
import kotlin.math.roundToLong

/** Height of every unit card, whatever its width: fits the longest content (two chip rows, a two-line savings note). */
private val CardHeight = 536.dp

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
    showDiscount: Boolean = true,
    onFavouriteClick: (() -> Unit)? = null,
    saved: Boolean = false,
    onCompareClick: (() -> Unit)? = null,
    isCompared: Boolean = false
) {
    val colors = DealTheme.colors
    // A fixed height keeps every card the same height. It is tall enough for the longest content
    // (two rows of chips, a two-line savings note), and the facts use capped line counts so they always fit.
    Box(
        modifier
            .height(CardHeight)
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.brand)
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        AsyncImage(
            model = unit.images.firstOrNull(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0f to colors.brandInk.copy(alpha = 0.35f),
                        0.25f to Color.Transparent,
                        0.5f to colors.brandInk.copy(alpha = 0.75f),
                        1f to colors.brandInk.copy(alpha = 0.95f)
                    )
                )
        )
        // A column, not stacked layers: if the facts ever outgrow the card they are clipped at the bottom
        // instead of sliding under the top badges.
        Column(
            Modifier
                .fillMaxSize()
                .padding(DealSpacing.lg)
        ) {
            TopBar(
                unit = unit,
                inBudget = inBudget,
                onFavouriteClick = onFavouriteClick,
                saved = saved,
                showDiscount = showDiscount
            )
            Spacer(Modifier.weight(1f).heightIn(min = DealSpacing.lg))
            CardFacts(
                unit = unit,
                onClick = onClick,
                showDiscount = showDiscount,
                onCompareClick = onCompareClick,
                isCompared = isCompared,
                modifier = Modifier
            )
        }
    }
}

/** Status chips wrap on the start side; the favorite button sits on the end side so the two never meet. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TopBar(
    unit: UnitListing,
    inBudget: Boolean,
    onFavouriteClick: (() -> Unit)?,
    saved: Boolean,
    showDiscount: Boolean = true
) {
    val colors = DealTheme.colors
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm),
        verticalAlignment = Alignment.Top
    ) {
        FlowRow(
            Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
        ) {
            if (showDiscount && unit.hasSellerDiscount) {
                Badge(
                    text = stringResource(
                        R.string.unit_card_deal_off,
                        compactAmount(unit.sellerDiscount)
                    ),
                    icon = DealIcons.FlameFilled,
                    container = colors.accent
                )
            }
            if (unit.verification.verifiedContract) {
                Badge(
                    text = stringResource(R.string.unit_card_verified),
                    icon = DealIcons.BadgeCheck,
                    container = colors.ink.copy(alpha = 0.6f)
                )
            }
            if (inBudget) {
                Badge(
                    text = stringResource(R.string.unit_card_in_budget),
                    icon = null,
                    container = colors.surface,
                    content = colors.brandInk
                )
            }
        }
        if (onFavouriteClick != null) {
            Surface(
                onClick = onFavouriteClick,
                shape = CircleShape,
                color = colors.surface,
                contentColor = if (saved) colors.accent else colors.inkSoft,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CardFacts(
    unit: UnitListing,
    onClick: () -> Unit,
    showDiscount: Boolean,
    onCompareClick: (() -> Unit)?,
    isCompared: Boolean,
    modifier: Modifier
) {
    val language = appLanguage()
    val onPhoto = DealTheme.colors.onBrand
    Column(
        modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        Text(
            unit.compound.get(language),
            style = MaterialTheme.typography.headlineSmall,
            color = onPhoto,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        LocationLine(unit, language)
        Text(
            stringResource(R.string.unit_card_cash_required),
            style = MaterialTheme.typography.bodyMedium,
            color = onPhoto.copy(alpha = 0.8f)
        )
        Text(
            stringResource(
                R.string.price_egp,
                formatNumber(if (showDiscount) unit.cashRequired else unit.price.paidCash)
            ),
            style = MaterialTheme.typography.headlineSmall,
            color = onPhoto,
            maxLines = 1
        )
        // On its own line, as on the website: beside the price it has no room on a phone-width card.
        if (showDiscount && unit.hasSellerDiscount) {
            Text(
                stringResource(R.string.price_egp, formatNumber(unit.price.paidCash)),
                style = MaterialTheme.typography.bodyMedium,
                color = onPhoto.copy(alpha = 0.6f),
                textDecoration = TextDecoration.LineThrough,
                maxLines = 1
            )
        }
        FactChips(unit, language)
        SavingsLine(unit)
        Spacer(Modifier.height(DealSpacing.xs))
        if (onCompareClick != null) {
            CompareCardButton(
                isCompared = isCompared,
                onClick = onCompareClick
            )
        } else {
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
}

@Composable
private fun CompareCardButton(
    isCompared: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val onPhoto = colors.onBrand
    if (isCompared) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(DealRadius.xxxl),
            color = colors.surface,
            contentColor = colors.brand,
            modifier = modifier
                .fillMaxWidth()
                .height(DealSize.buttonHeight)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    DealIcons.Check,
                    contentDescription = null,
                    tint = colors.brand,
                    modifier = Modifier.size(DealSize.iconMedium)
                )
                Spacer(Modifier.width(DealSpacing.sm))
                Text(
                    stringResource(R.string.unit_card_in_compare),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.brand
                )
            }
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(DealRadius.xxxl),
            border = BorderStroke(DealSize.border, onPhoto.copy(alpha = 0.5f)),
            modifier = modifier
                .fillMaxWidth()
                .height(DealSize.buttonHeight)
        ) {
            Icon(
                DealIcons.Scale,
                contentDescription = null,
                tint = onPhoto,
                modifier = Modifier.size(DealSize.iconMedium)
            )
            Spacer(Modifier.width(DealSpacing.sm))
            Text(
                stringResource(R.string.unit_card_compare),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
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
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FactChips(unit: UnitListing, language: String) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        DeliveryChip(unit)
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
    }
}

/**
 * The website card's delivery chip: a key with "Delivery 2028" on navy-soft, or "Ready now" on green-soft. The year
 * comes from the Arabic status without "استلام ", like the website's `pl` helper.
 */
@Composable
private fun DeliveryChip(unit: UnitListing) {
    val colors = DealTheme.colors
    val ready = unit.isReadyNow
    val deliveryYear = unit.delivery.status.ar.replace("استلام ", "").trim()
    if (!ready && deliveryYear.isBlank()) return
    val content = if (ready) colors.success else colors.brandInk
    Row(
        Modifier
            .clip(CircleShape)
            .background(if (ready) colors.successSoft else colors.brandSoft)
            .padding(horizontal = DealSpacing.md, vertical = DealSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        Icon(
            DealIcons.KeyRound,
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(DealSize.iconSmall)
        )
        Text(
            if (ready) {
                stringResource(R.string.unit_card_ready_now)
            } else {
                stringResource(R.string.unit_card_delivery, deliveryYear)
            },
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = content,
            maxLines = 1
        )
    }
}

/** The website's "about X below market" line, under a thin rule. */
@Composable
private fun SavingsLine(unit: UnitListing) {
    if (unit.savings <= 0) return
    val colors = DealTheme.colors
    Column(
        Modifier.padding(top = DealSpacing.xs),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        HorizontalDivider(thickness = DealSize.border, color = colors.onBrand.copy(alpha = 0.2f))
        Text(
            stringResource(R.string.unit_card_savings, compactAmount(unit.savings)),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = colors.success
        )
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
private fun Badge(
    text: String,
    icon: ImageVector?,
    container: Color,
    content: Color = DealTheme.colors.onBrand
) {
    Row(
        Modifier
            .clip(CircleShape)
            .background(container)
            .padding(horizontal = DealSpacing.md, vertical = DealSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        if (icon != null) {
            Icon(
                icon,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(DealSize.iconMedium)
            )
        }
        Text(
            text,
            style = MaterialTheme.typography.titleSmall,
            color = content,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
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
            onCompareClick = {},
            isCompared = false,
            modifier = Modifier.width(PreviewWidth)
        )
    }
}

@DealPreviews
@Composable
private fun UnitCardComparedPreview() {
    DealPreviewSurface {
        UnitCard(
            unit = previewUnit,
            onClick = {},
            inBudget = true,
            onFavouriteClick = {},
            onCompareClick = {},
            isCompared = true,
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
