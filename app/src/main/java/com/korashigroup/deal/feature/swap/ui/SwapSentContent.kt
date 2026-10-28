package com.korashigroup.deal.feature.swap.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealButton
import com.korashigroup.deal.core.designsystem.component.DealButtonVariant
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.ui.unit.previewUnit

private val StepIconSize = DealSize.headerButton + DealSpacing.sm
private val PhotoWidth = 112.dp
private val PhotoHeight = 88.dp

private data class SentStep(val icon: ImageVector, val title: Int, val text: Int)

/**
 * "Swap request received." (iOS IMG_1137–1138): the unit asked for, what happens next, Keep browsing and WhatsApp.
 * It takes the Swap tab's place until Keep browsing.
 */
@Composable
internal fun SwapSentContent(
    unit: UnitListing,
    onIntent: (SwapIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val steps = listOf(
        SentStep(DealIcons.Phone, R.string.swap_sent_call, R.string.swap_sent_call_text),
        SentStep(
            DealIcons.ShieldCheck,
            R.string.swap_sent_contracts,
            R.string.swap_sent_contracts_text
        ),
        SentStep(DealIcons.Users, R.string.swap_sent_buyer, R.string.swap_sent_buyer_text),
        SentStep(
            DealIcons.ArrowLeftRight,
            R.string.swap_sent_transfers,
            R.string.swap_sent_transfers_text
        )
    )
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = DealSpacing.pageHorizontal, vertical = DealSpacing.xxxl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xl)
    ) {
        Icon(
            DealIcons.Check,
            contentDescription = null,
            tint = colors.onBrand,
            modifier = Modifier
                .clip(CircleShape)
                .background(colors.brand)
                .padding(DealSpacing.xxl)
                .size(DealSize.iconLarge + DealSpacing.lg)
        )
        Text(
            stringResource(R.string.swap_sent_title),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            color = colors.ink
        )
        Text(
            stringResource(R.string.swap_sent_text),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Normal,
            color = colors.inkSoft
        )
        UnitRow(unit, onClick = { onIntent(SwapIntent.UnitClicked(unit.id)) })
        Text(
            stringResource(R.string.swap_sent_next),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = colors.ink
        )
        steps.forEach { SentStepRow(it) }
        DealButton(
            text = stringResource(R.string.swap_sent_keep_browsing),
            onClick = { onIntent(SwapIntent.KeepBrowsingClicked) },
            modifier = Modifier.fillMaxWidth()
        )
        DealButton(
            text = stringResource(R.string.swap_sent_whatsapp),
            onClick = { onIntent(SwapIntent.WhatsAppClicked) },
            variant = DealButtonVariant.Ghost,
            leadingIcon = DealIcons.MessageCircle,
            modifier = Modifier.fillMaxWidth()
        )
        // Room for the floating support buttons over the last button.
        Spacer(Modifier.height(DealSize.floatingButton))
    }
}

/** The unit asked for: photo, compound, location and verification code; opens the unit, as on the website. */
@Composable
private fun UnitRow(unit: UnitListing, onClick: () -> Unit) {
    val colors = DealTheme.colors
    val language = appLanguage()
    val shape = RoundedCornerShape(DealRadius.xxxl)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(DealSpacing.lg),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        AsyncImage(
            model = unit.images.firstOrNull(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(PhotoWidth, PhotoHeight)
                .clip(RoundedCornerShape(DealRadius.xl))
                .background(colors.sand)
        )
        Column(Modifier.weight(1f)) {
            OneLine(
                unit.compound.get(language),
                MaterialTheme.typography.titleMedium,
                FontWeight.Bold
            )
            OneLine(unit.place.location.get(language), MaterialTheme.typography.bodyLarge)
            unit.verification.code?.let { code ->
                Text(
                    code,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    color = colors.muted,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun OneLine(text: String, style: TextStyle, weight: FontWeight = FontWeight.Normal) {
    Text(
        text,
        style = style,
        fontWeight = weight,
        color = if (weight == FontWeight.Bold) DealTheme.colors.ink else DealTheme.colors.inkSoft,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun SentStepRow(step: SentStep) {
    val colors = DealTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        Icon(
            step.icon,
            contentDescription = null,
            tint = colors.brand,
            modifier = Modifier
                .size(StepIconSize)
                .clip(CircleShape)
                .background(colors.brandSoft)
                .padding(DealSpacing.md)
        )
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(step.title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
            Text(
                stringResource(step.text),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.muted
            )
        }
    }
}

@DealPreviews
@Composable
private fun SwapSentPreview() {
    DealPreviewSurface { SwapSentContent(previewUnit, onIntent = {}) }
}
