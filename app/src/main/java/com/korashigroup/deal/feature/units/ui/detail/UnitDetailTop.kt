package com.korashigroup.deal.feature.units.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.BUYER_FEE_PERCENT
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.model.cashRequired
import com.korashigroup.deal.core.model.hasSellerDiscount
import com.korashigroup.deal.core.model.monthlyInstallment
import com.korashigroup.deal.core.model.sellerDiscount
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.ui.compactAmount
import com.korashigroup.deal.core.util.formatNumber

// Gallery sizes measured on the iOS screenshots (points).
private const val PHOTO_ASPECT_RATIO = 4f / 3f
private val ThumbnailWidth = 80.dp
private val ThumbnailHeight = 56.dp
private val ThumbnailBorder = 2.dp

/** White overlays on the brand price card. */
private const val ON_CARD_SOFT = 0.7f
private const val ON_CARD_PILL = 0.18f
private const val ON_CARD_BORDER = 0.4f

/** Swipeable photos with a "1 / 3" counter, and a row of thumbnails that pick the photo. */
@Composable
internal fun PhotoGallery(
    images: List<String>,
    selected: Int,
    onIntent: (UnitDetailIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val pageCount = images.size.coerceAtLeast(1)
    val pagerState = rememberPagerState(initialPage = selected) { pageCount }
    LaunchedEffect(pagerState.currentPage) {
        onIntent(UnitDetailIntent.PhotoSelected(pagerState.currentPage))
    }
    LaunchedEffect(selected) {
        if (selected != pagerState.currentPage) pagerState.animateScrollToPage(selected)
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(PHOTO_ASPECT_RATIO)
                .clip(RoundedCornerShape(DealRadius.xxxl))
                .background(colors.line)
        ) {
            HorizontalPager(pagerState, Modifier.fillMaxSize()) { page ->
                AsyncImage(
                    model = images.getOrNull(page),
                    contentDescription = stringResource(R.string.unit_detail_photo, page + 1),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            if (images.isNotEmpty()) {
                Row(
                    Modifier
                        .align(Alignment.BottomStart)
                        .padding(DealSpacing.lg)
                        .clip(CircleShape)
                        .background(colors.brandInk.copy(alpha = ON_CARD_SOFT))
                        .padding(horizontal = DealSpacing.md, vertical = DealSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
                ) {
                    Icon(
                        DealIcons.Images,
                        contentDescription = null,
                        tint = colors.onBrand,
                        modifier = Modifier.size(DealSize.iconMedium)
                    )
                    Text(
                        stringResource(
                            R.string.unit_detail_photo_count,
                            formatNumber(pagerState.currentPage + 1),
                            formatNumber(images.size)
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onBrand
                    )
                }
            }
        }
        if (images.size > 1) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
                itemsIndexed(images) { index, image ->
                    val isSelected = index == pagerState.currentPage
                    AsyncImage(
                        model = image,
                        contentDescription = stringResource(R.string.unit_detail_photo, index + 1),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(ThumbnailWidth, ThumbnailHeight)
                            .clip(RoundedCornerShape(DealRadius.xl))
                            .background(colors.line)
                            .border(
                                ThumbnailBorder,
                                if (isSelected) colors.brand else Color.Transparent,
                                RoundedCornerShape(DealRadius.xl)
                            )
                            .clickable(role = Role.Button) {
                                onIntent(UnitDetailIntent.PhotoSelected(index))
                            }
                    )
                }
            }
        }
    }
}

/** Developer chip, verification code with Verify, the compound name, location, then Save and Share. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun UnitHeader(
    unit: UnitListing,
    saved: Boolean,
    compared: Boolean = false,
    onIntent: (UnitDetailIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val language = appLanguage()
    Column(modifier, verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.sm),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            unit.developer.get(language).takeIf { it.isNotBlank() }?.let { developer ->
                Row(
                    Modifier
                        .clip(CircleShape)
                        .background(colors.brandSoft)
                        .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
                ) {
                    Icon(
                        DealIcons.Building,
                        contentDescription = null,
                        tint = colors.brand,
                        modifier = Modifier.size(DealSize.iconMedium)
                    )
                    Text(
                        developer,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.brand
                    )
                }
            }
            Text(
                unit.codeForDisplay,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.muted
            )
            Text(
                stringResource(R.string.unit_detail_verify),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.accent,
                modifier = Modifier.clickable(role = Role.Button) {
                    onIntent(UnitDetailIntent.VerifyClicked)
                }
            )
        }
        Text(
            unit.compound.get(language),
            style = MaterialTheme.typography.headlineMedium,
            color = colors.ink
        )
        unit.place.location.get(language).takeIf { it.isNotBlank() }?.let { location ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
            ) {
                Icon(
                    DealIcons.MapPin,
                    contentDescription = null,
                    tint = colors.muted,
                    modifier = Modifier.size(DealSize.iconMedium)
                )
                Text(location, style = MaterialTheme.typography.bodyLarge, color = colors.muted)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            PillButton(
                icon = if (saved) DealIcons.HeartFilled else DealIcons.Heart,
                text = stringResource(
                    if (saved) R.string.unit_detail_saved else R.string.unit_detail_save
                ),
                contentColor = if (saved) colors.danger else colors.ink
            ) {
                onIntent(UnitDetailIntent.SaveClicked)
            }
            PillButton(
                icon = DealIcons.ArrowLeftRight,
                text = stringResource(
                    if (compared) R.string.unit_detail_compared else R.string.unit_detail_compare
                ),
                contentColor = if (compared) colors.brand else colors.ink
            ) {
                onIntent(UnitDetailIntent.CompareClicked)
            }
            PillButton(DealIcons.Share, stringResource(R.string.unit_detail_share)) {
                onIntent(UnitDetailIntent.ShareClicked)
            }
        }
    }
}

@Composable
private fun PillButton(
    icon: ImageVector,
    text: String,
    contentColor: Color = DealTheme.colors.ink,
    onClick: () -> Unit
) {
    val colors = DealTheme.colors
    OutlinedButton(
        onClick = onClick,
        shape = CircleShape,
        border = BorderStroke(DealSize.border, colors.lineStrong),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = colors.surface,
            contentColor = contentColor
        ),
        modifier = Modifier.height(DealSize.chipHeight + DealSpacing.xs)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(DealSize.iconMedium))
        Text(
            text,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(start = DealSpacing.sm)
        )
    }
}

/**
 * The navy price card: the discount banner, cash now (and what the owner paid), negotiable note, the rough monthly
 * installment, then Book a free viewing and Ask on WhatsApp.
 */
@Composable
internal fun PriceCard(
    unit: UnitListing,
    onIntent: (UnitDetailIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val soft = colors.onBrand.copy(alpha = ON_CARD_SOFT)
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.brand)
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        if (unit.hasSellerDiscount) DiscountBanner(unit)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
        ) {
            Text(
                stringResource(R.string.unit_detail_cash_now),
                style = MaterialTheme.typography.bodyLarge,
                color = soft
            )
            if (unit.verification.developerStatementVerified ||
                unit.verification.verifiedContract
            ) {
                Icon(
                    DealIcons.BadgeCheck,
                    contentDescription = stringResource(R.string.unit_detail_checked_figure),
                    tint = colors.accentLight,
                    modifier = Modifier.size(DealSize.iconMedium)
                )
            }
        }
        Amount(
            amount = compactAmount(unit.cashRequired),
            style = MaterialTheme.typography.displaySmall
        )
        if (unit.hasSellerDiscount) {
            Text(
                buildAnnotatedString {
                    append(stringResource(R.string.unit_detail_instead_of))
                    append(' ')
                    withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) {
                        append(compactAmount(unit.price.paidCash))
                    }
                    append(' ')
                    append(stringResource(R.string.unit_detail_owner_paid))
                },
                style = MaterialTheme.typography.bodyMedium,
                color = soft
            )
        }
        if (unit.terms.negotiable) NegotiableNote()
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
            ) {
                Text(
                    stringResource(R.string.unit_detail_monthly),
                    style = MaterialTheme.typography.bodyLarge,
                    color = soft
                )
                Text(
                    stringResource(R.string.unit_detail_estimate),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBrand,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.onBrand.copy(alpha = ON_CARD_PILL))
                        .padding(horizontal = DealSpacing.md, vertical = DealSpacing.xxxs)
                )
            }
            Amount(compactAmount(unit.monthlyInstallment), MaterialTheme.typography.headlineSmall)
        }
        Spacer(Modifier.height(DealSpacing.xxs))
        Button(
            onClick = { onIntent(UnitDetailIntent.BookViewingClicked) },
            shape = RoundedCornerShape(DealRadius.xxl),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.surface,
                contentColor = colors.brand
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(DealSize.buttonHeight)
        ) {
            Icon(
                DealIcons.CalendarPlus,
                contentDescription = null,
                modifier = Modifier.size(DealSize.iconLarge)
            )
            Text(
                stringResource(R.string.unit_detail_book_viewing),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = DealSpacing.sm)
            )
        }
        OutlinedButton(
            onClick = { onIntent(UnitDetailIntent.WhatsAppClicked) },
            shape = RoundedCornerShape(DealRadius.xxl),
            border = BorderStroke(DealSize.border, colors.onBrand.copy(alpha = ON_CARD_BORDER)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onBrand),
            modifier = Modifier
                .fillMaxWidth()
                .height(DealSize.buttonHeight)
        ) {
            Icon(
                DealIcons.MessageCircle,
                contentDescription = null,
                modifier = Modifier.size(DealSize.iconLarge)
            )
            Text(
                stringResource(R.string.unit_detail_ask_whatsapp),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = DealSpacing.sm)
            )
        }
    }
}

@Composable
private fun DiscountBanner(unit: UnitListing) {
    val colors = DealTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxl))
            .background(colors.accent)
            .padding(DealSpacing.lg),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Icon(
            DealIcons.Flame,
            contentDescription = null,
            tint = colors.onBrand,
            modifier = Modifier.size(DealSize.iconMedium)
        )
        Text(
            stringResource(
                R.string.unit_detail_discount_banner,
                compactAmount(unit.sellerDiscount)
            ),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = colors.onBrand,
            modifier = Modifier.weight(1f)
        )
        Text(
            stringResource(R.string.unit_detail_hot_deal),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = colors.onBrand,
            modifier = Modifier
                .clip(CircleShape)
                .background(colors.onBrand.copy(alpha = ON_CARD_PILL))
                .padding(horizontal = DealSpacing.md, vertical = DealSpacing.xs)
        )
    }
}

@Composable
private fun NegotiableNote() {
    val colors = DealTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xl))
            .background(colors.success.copy(alpha = ON_CARD_PILL))
            .border(
                BorderStroke(DealSize.border, colors.success),
                RoundedCornerShape(DealRadius.xl)
            )
            .padding(horizontal = DealSpacing.md, vertical = DealSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        Text(
            stringResource(R.string.unit_detail_negotiable),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = colors.onBrand,
            modifier = Modifier.weight(1f)
        )
        Text(
            stringResource(R.string.unit_detail_open_to_offers),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = colors.onBrand
        )
    }
}

/** "1.7M EGP": the short amount large, the currency small beside it. */
@Composable
private fun Amount(amount: String, style: TextStyle) {
    val colors = DealTheme.colors
    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        Text(amount, style = style, color = colors.onBrand, fontWeight = FontWeight.Bold)
        Text(
            stringResource(R.string.unit_detail_currency),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onBrand.copy(alpha = ON_CARD_SOFT),
            modifier = Modifier.padding(bottom = DealSpacing.xs)
        )
    }
}

/** Never pay a deposit · our fee only after signing · free viewing. */
@Composable
internal fun TrustCard(modifier: Modifier = Modifier) {
    DetailCard(modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            TrustLine(DealIcons.Hand, stringResource(R.string.unit_detail_trust_deposit))
            TrustLine(
                DealIcons.Percent,
                stringResource(R.string.unit_detail_trust_fee, BUYER_FEE_PERCENT.toString())
            )
            TrustLine(DealIcons.Calendar, stringResource(R.string.unit_detail_trust_viewing))
        }
    }
}

@Composable
private fun TrustLine(icon: ImageVector, text: String) {
    val colors = DealTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = colors.brand,
            modifier = Modifier.size(DealSize.iconLarge)
        )
        Text(text, style = MaterialTheme.typography.bodyLarge, color = colors.ink)
    }
}

@Composable
internal fun OwnUnitLink(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Text(
        stringResource(R.string.unit_detail_own_unit),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = colors.brand,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxl))
            .background(colors.sandSoft)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xxl))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(DealSpacing.lg)
    )
}

/** The white rounded card with a hairline border that holds most sections. */
@Composable
internal fun DetailCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val colors = DealTheme.colors
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxl))
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xxl))
            .padding(DealSpacing.xl)
    ) { content() }
}
