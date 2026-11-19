package com.korashigroup.deal.feature.units.ui.detail

import android.widget.Toast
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealButton
import com.korashigroup.deal.core.designsystem.component.DealButtonVariant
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

/**
 * Swipeable photos with a "1 / 3" counter, discount badge overlay, and a row of thumbnails
 * that pick the photo.
 */
@Composable
internal fun PhotoGallery(
    images: List<String>,
    selected: Int,
    onIntent: (UnitDetailIntent) -> Unit,
    modifier: Modifier = Modifier,
    discount: Long = 0L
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
            if (discount > 0) {
                Row(
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(DealSpacing.lg)
                        .clip(RoundedCornerShape(DealRadius.xl))
                        .background(colors.accent)
                        .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
                ) {
                    Icon(
                        DealIcons.FlameFilled,
                        contentDescription = null,
                        tint = colors.onBrand,
                        modifier = Modifier.size(DealSize.iconMedium)
                    )
                    Text(
                        stringResource(
                            R.string.unit_detail_photo_discount,
                            compactAmount(discount)
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.onBrand
                    )
                }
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

/**
 * Header section before photos: badges, title, location & developer, unit code box,
 * and action buttons.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun UnitHeader(
    unit: UnitListing,
    saved: Boolean,
    onIntent: (UnitDetailIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val language = appLanguage()
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
        // Badges row
        if (unit.hasSellerDiscount || unit.verification.verifiedContract) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(DealSpacing.xs),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                if (unit.hasSellerDiscount) {
                    Row(
                        Modifier
                            .clip(CircleShape)
                            .background(colors.accent)
                            .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
                    ) {
                        Icon(
                            DealIcons.FlameFilled,
                            contentDescription = null,
                            tint = colors.onBrand,
                            modifier = Modifier.size(DealSize.iconMedium)
                        )
                        Text(
                            stringResource(
                                R.string.unit_detail_badge_discount,
                                compactAmount(unit.sellerDiscount)
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.onBrand
                        )
                    }
                }
                if (unit.verification.verifiedContract) {
                    Row(
                        Modifier
                            .clip(CircleShape)
                            .background(colors.brandSoft)
                            .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
                    ) {
                        Icon(
                            DealIcons.BadgeCheck,
                            contentDescription = null,
                            tint = colors.brand,
                            modifier = Modifier.size(DealSize.iconMedium)
                        )
                        Text(
                            stringResource(R.string.unit_detail_badge_verified),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.brand
                        )
                    }
                }
            }
        }

        // Title
        Text(
            unit.compound.get(language),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = colors.ink
        )

        // Location & Developer
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)
        ) {
            unit.place.location.get(language).takeIf { it.isNotBlank() }?.let { location ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
                ) {
                    Icon(
                        DealIcons.MapPin,
                        contentDescription = null,
                        tint = colors.muted,
                        modifier = Modifier.size(DealSize.iconMedium)
                    )
                    Text(
                        location,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSoft
                    )
                }
            }
            unit.developer.get(language).takeIf { it.isNotBlank() }?.let { developer ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
                ) {
                    Icon(
                        DealIcons.Building,
                        contentDescription = null,
                        tint = colors.muted,
                        modifier = Modifier.size(DealSize.iconMedium)
                    )
                    Text(
                        developer,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSoft
                    )
                }
            }
        }

        // Unit code box
        Row(
            Modifier
                .clip(RoundedCornerShape(DealRadius.xl))
                .background(colors.brandSoft)
                .border(
                    BorderStroke(DealSize.border, colors.brand.copy(alpha = 0.2f)),
                    RoundedCornerShape(DealRadius.xl)
                )
                .padding(horizontal = DealSpacing.md, vertical = DealSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
            ) {
                Icon(
                    DealIcons.Hash,
                    contentDescription = null,
                    tint = colors.brand,
                    modifier = Modifier.size(DealSize.iconSmall)
                )
                Text(
                    stringResource(R.string.unit_detail_code_label),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.inkSoft
                )
            }
            Text(
                unit.codeForDisplay,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = colors.brandInk
            )
            Row(
                Modifier
                    .clip(RoundedCornerShape(DealRadius.md))
                    .background(colors.surface)
                    .clickable(role = Role.Button) {
                        clipboardManager.setText(AnnotatedString(unit.codeForDisplay))
                        copied = true
                        Toast.makeText(
                            context,
                            R.string.unit_detail_code_copied,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .padding(horizontal = DealSpacing.sm, vertical = DealSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.xxs)
            ) {
                Icon(
                    if (copied) DealIcons.Check else DealIcons.Copy,
                    contentDescription = null,
                    tint = colors.brand,
                    modifier = Modifier.size(DealSize.iconSmall)
                )
                Text(
                    stringResource(
                        if (copied) {
                            R.string.unit_detail_code_copied
                        } else {
                            R.string.unit_detail_copy_code
                        }
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.brand
                )
            }
            Text(
                stringResource(R.string.unit_detail_verify),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colors.brand,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable(role = Role.Button) {
                    onIntent(UnitDetailIntent.VerifyClicked)
                }
            )
        }

        // Actions row: Share & Save
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            Button(
                onClick = { onIntent(UnitDetailIntent.ShareClicked) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accent,
                    contentColor = colors.onBrand
                ),
                shape = RoundedCornerShape(DealRadius.xl),
                modifier = Modifier
                    .weight(1f)
                    .height(DealSize.buttonHeight)
            ) {
                Icon(
                    DealIcons.Share,
                    contentDescription = null,
                    modifier = Modifier.size(DealSize.iconMedium)
                )
                Spacer(Modifier.width(DealSpacing.sm))
                Text(
                    stringResource(R.string.unit_detail_share),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Button(
                onClick = { onIntent(UnitDetailIntent.SaveClicked) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accent,
                    contentColor = colors.onBrand
                ),
                shape = RoundedCornerShape(DealRadius.xl),
                modifier = Modifier
                    .weight(1f)
                    .height(DealSize.buttonHeight)
            ) {
                Icon(
                    if (saved) DealIcons.HeartFilled else DealIcons.Heart,
                    contentDescription = null,
                    modifier = Modifier.size(DealSize.iconMedium)
                )
                Spacer(Modifier.width(DealSpacing.sm))
                Text(
                    stringResource(
                        if (saved) R.string.unit_detail_saved else R.string.unit_detail_save
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * The navy price card: the discount banner, cash now (and what the owner paid), negotiable note,
 * the rough monthly installment, then I'm interested in buying and Ask on WhatsApp. While [bookingForm] is open
 * the website's interest form takes the two buttons' place.
 */
@Composable
internal fun PriceCard(
    unit: UnitListing,
    bookingForm: ViewingBookingForm?,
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
    ) {
        if (unit.hasSellerDiscount) DiscountBanner(unit)
        Column(
            Modifier.padding(DealSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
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
                    Row(
                        Modifier
                            .clip(CircleShape)
                            .background(Color(0x3334D399))
                            .padding(horizontal = DealSpacing.sm, vertical = DealSpacing.xxs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DealSpacing.xxs)
                    ) {
                        Icon(
                            DealIcons.Check,
                            contentDescription = stringResource(
                                R.string.unit_detail_checked_figure
                            ),
                            tint = Color(0xFFA7F3D0),
                            modifier = Modifier.size(DealSize.iconSmall)
                        )
                        Text(
                            stringResource(R.string.unit_detail_verified_badge),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFA7F3D0)
                        )
                    }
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
            HorizontalDivider(
                color = colors.onBrand.copy(alpha = 0.12f),
                modifier = Modifier.padding(vertical = DealSpacing.xs)
            )
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
                ) {
                    Text(
                        stringResource(R.string.unit_detail_monthly),
                        style = MaterialTheme.typography.bodyLarge,
                        color = soft
                    )
                    Text(
                        stringResource(R.string.unit_detail_estimate),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onBrand,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.onBrand.copy(alpha = ON_CARD_PILL))
                            .padding(horizontal = DealSpacing.sm, vertical = DealSpacing.xxs)
                    )
                }
                Amount(
                    compactAmount(unit.monthlyInstallment),
                    MaterialTheme.typography.headlineSmall
                )
            }
            Spacer(Modifier.height(DealSpacing.xxs))
            if (bookingForm != null) {
                InterestForm(unit, bookingForm, onIntent)
            } else {
                BuyButtons(onIntent)
            }
        }
    }
}

@Composable
private fun BuyButtons(onIntent: (UnitDetailIntent) -> Unit) {
    val colors = DealTheme.colors
    DealButton(
        text = stringResource(R.string.unit_detail_book_viewing),
        onClick = { onIntent(UnitDetailIntent.BookViewingClicked) },
        variant = DealButtonVariant.Accent,
        leadingIcon = DealIcons.CalendarCheck,
        modifier = Modifier.fillMaxWidth()
    )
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

@Composable
private fun DiscountBanner(unit: UnitListing) {
    val colors = DealTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color(0xFFE05A08),
                        Color(0xFFEA620A),
                        Color(0xFFF26A0A)
                    )
                )
            )
            .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            Modifier
                .weight(1f, fill = false)
                .padding(end = DealSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
        ) {
            Icon(
                DealIcons.FlameFilled,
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
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            stringResource(R.string.unit_detail_hot_deal),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = colors.onBrand,
            modifier = Modifier
                .clip(CircleShape)
                .background(colors.onBrand.copy(alpha = 0.25f))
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

/**
 * Trust points: fee per contract, withdraw before promise of sale, and callback
 * in one business day.
 */
@Composable
internal fun TrustCard(modifier: Modifier = Modifier) {
    DetailCard(modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            TrustLine(
                DealIcons.Percent,
                stringResource(R.string.unit_detail_trust_deposit, BUYER_FEE_PERCENT.toString())
            )
            TrustLine(DealIcons.Undo, stringResource(R.string.unit_detail_trust_fee))
            TrustLine(DealIcons.Eye, stringResource(R.string.unit_detail_trust_viewing))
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
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        textDecoration = TextDecoration.Underline,
        color = colors.ink,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = DealSpacing.sm)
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
