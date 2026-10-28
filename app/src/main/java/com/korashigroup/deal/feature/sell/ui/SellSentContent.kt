package com.korashigroup.deal.feature.sell.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import com.korashigroup.deal.feature.sell.domain.SellSent

private val SentStepIcon = DealSize.headerButton + DealSpacing.sm

/** One row of "What happens next" after sending. */
private data class SentStep(val icon: ImageVector, val title: Int, val text: Int)

/**
 * "We got your request." (iOS IMG_1122–1124): the request number with Copy, what happens next, then Track your
 * request and Done. It takes the Sell tab's place until Done starts a new form.
 */
@Composable
internal fun SellSentContent(
    sent: SellSent,
    onIntent: (SellIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val steps = listOf(
        SentStep(DealIcons.Phone, R.string.sell_sent_call, R.string.sell_sent_call_text),
        SentStep(
            DealIcons.FileSearch,
            R.string.sell_sent_statement,
            R.string.sell_sent_statement_text
        ),
        SentStep(DealIcons.Users, R.string.sell_sent_buyer, R.string.sell_sent_buyer_text),
        SentStep(
            DealIcons.BadgeCheck,
            R.string.sell_sent_transfer,
            R.string.sell_sent_transfer_text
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
            stringResource(R.string.sell_sent_title),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            color = colors.ink
        )
        Text(
            stringResource(R.string.sell_sent_text),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Normal,
            color = colors.inkSoft
        )
        NumberCard(sent.code, onCopy = { onIntent(SellIntent.CopyCodeClicked) })
        if (sent.failedUploads > 0) {
            Text(
                stringResource(R.string.sell_sent_failed_uploads, sent.failedUploads.toString()),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.warning,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(DealRadius.xl))
                    .background(colors.warningSoft)
                    .padding(DealSpacing.lg)
            )
        }
        Text(
            stringResource(R.string.sell_sent_next),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = colors.ink,
            modifier = Modifier.padding(top = DealSpacing.md)
        )
        steps.forEachIndexed { index, step -> SentStepRow(step, highlighted = index == 0) }
        DealButton(
            text = stringResource(R.string.sell_sent_track),
            onClick = { onIntent(SellIntent.TrackClicked) },
            leadingIcon = DealIcons.Newspaper,
            modifier = Modifier.fillMaxWidth()
        )
        DealButton(
            text = stringResource(R.string.sell_sent_done),
            onClick = { onIntent(SellIntent.DoneClicked) },
            variant = DealButtonVariant.Ghost,
            modifier = Modifier.fillMaxWidth()
        )
        // Room for the floating support buttons over the last button.
        Spacer(Modifier.height(DealSize.floatingButton))
    }
}

@Composable
private fun NumberCard(code: String, onCopy: () -> Unit) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xxxl)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border * 2, colors.brand), shape)
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        Text(
            stringResource(R.string.sell_sent_number),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.muted
        )
        Text(
            code,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = colors.ink
        )
        DealButton(
            text = stringResource(R.string.sell_sent_copy),
            onClick = onCopy,
            variant = DealButtonVariant.Ghost,
            leadingIcon = DealIcons.Copy
        )
    }
}

@Composable
private fun SentStepRow(step: SentStep, highlighted: Boolean) {
    val colors = DealTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        Icon(
            step.icon,
            contentDescription = null,
            tint = if (highlighted) colors.onBrand else colors.ink,
            modifier = Modifier
                .size(SentStepIcon)
                .clip(CircleShape)
                .background(if (highlighted) colors.brand else colors.surface)
                .border(
                    BorderStroke(DealSize.border, if (highlighted) colors.brand else colors.line),
                    CircleShape
                )
                .padding(DealSpacing.md)
        )
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(step.title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.ink
            )
            Text(
                stringResource(step.text),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@DealPreviews
@Composable
private fun SellSentPreview() {
    DealPreviewSurface {
        SellSentContent(SellSent(code = "WHD-20802", failedUploads = 1), onIntent = {})
    }
}
