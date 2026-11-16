package com.korashigroup.deal.feature.home.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.util.formatNumber

/** How an alternative's answer compares with selling through DEAL. */
private enum class Verdict { WORSE, NEUTRAL }

/** One comparison point: the question, DEAL's answer, and the two alternatives' answers. */
private data class ComparePoint(
    val icon: @Composable () -> ImageVector,
    @StringRes val question: Int,
    @StringRes val us: Int,
    @StringRes val developer: Int,
    val developerVerdict: Verdict,
    @StringRes val broker: Int,
    val brokerVerdict: Verdict
)

private val ComparePoints = listOf(
    ComparePoint(
        { DealIcons.Banknote },
        R.string.home_compare_get,
        R.string.home_compare_us_get,
        R.string.home_compare_dev_get,
        Verdict.WORSE,
        R.string.home_compare_broker_get,
        Verdict.WORSE
    ),
    ComparePoint(
        { DealIcons.Clock },
        R.string.home_compare_when,
        R.string.home_compare_us_when,
        R.string.home_compare_dev_when,
        Verdict.WORSE,
        R.string.home_compare_broker_when,
        Verdict.NEUTRAL
    ),
    ComparePoint(
        { DealIcons.Receipt },
        R.string.home_compare_arrears,
        R.string.home_compare_us_arrears,
        R.string.home_compare_dev_arrears,
        Verdict.WORSE,
        R.string.home_compare_broker_arrears,
        Verdict.WORSE
    ),
    ComparePoint(
        { DealIcons.EyeOff },
        R.string.home_compare_privacy,
        R.string.home_compare_us_privacy,
        R.string.home_compare_none,
        Verdict.NEUTRAL,
        R.string.home_compare_broker_privacy,
        Verdict.WORSE
    ),
    ComparePoint(
        { DealIcons.ShieldCheck },
        R.string.home_compare_safe,
        R.string.home_compare_us_safe,
        R.string.home_compare_none,
        Verdict.NEUTRAL,
        R.string.home_compare_broker_safe,
        Verdict.WORSE
    ),
    ComparePoint(
        { DealIcons.ArrowLeftRight },
        R.string.home_compare_options,
        R.string.home_compare_us_options,
        R.string.home_compare_no,
        Verdict.WORSE,
        R.string.home_compare_no,
        Verdict.WORSE
    )
)

/**
 * "Compare for yourself": one swipeable card per question, each setting selling through DEAL
 * against cancelling with the developer and selling through a broker.
 */
@Composable
internal fun CompareSection(onListUnit: () -> Unit) {
    val colors = DealTheme.colors
    val pagerState = rememberPagerState { ComparePoints.size }
    Column(
        Modifier.fillMaxWidth().padding(vertical = DealSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = DealSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            Kicker(stringResource(R.string.home_compare_kicker))
            Text(
                stringResource(R.string.home_compare_title),
                style = MaterialTheme.typography.headlineLarge,
                color = colors.brandInk,
                textAlign = TextAlign.Center
            )
        }
        // The end padding is wider so the next card peeks in and invites a swipe.
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(start = DealSpacing.lg, end = DealSpacing.huge),
            pageSpacing = DealSpacing.md,
            beyondViewportPageCount = ComparePoints.size,
            verticalAlignment = Alignment.Top
        ) { page ->
            ComparePointCard(ComparePoints[page], index = page + 1, total = ComparePoints.size)
        }
        PagerDots(count = ComparePoints.size, current = pagerState.currentPage)
        Box(
            Modifier.fillMaxWidth().padding(top = DealSpacing.md),
            contentAlignment = Alignment.Center
        ) {
            IconButtonFilled(
                text = stringResource(R.string.home_sell_list_unit_now),
                icon = DealIcons.Tag,
                container = colors.accent,
                content = colors.onBrand,
                onClick = onListUnit
            )
        }
    }
}

@Composable
private fun ComparePointCard(point: ComparePoint, index: Int, total: Int) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xxxl)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
            .padding(DealSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            Icon(
                point.icon(),
                contentDescription = null,
                tint = colors.brand,
                modifier = Modifier
                    .size(QuestionIconSize)
                    .clip(CircleShape)
                    .background(colors.brandSoft)
                    .padding(DealSpacing.sm)
            )
            Text(
                stringResource(point.question),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.brandInk,
                modifier = Modifier.weight(1f)
            )
            Text(
                stringResource(
                    R.string.home_compare_counter,
                    formatNumber(index),
                    formatNumber(total)
                ),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
        }
        UsAnswer(point.us)
        OtherAnswer(R.string.home_compare_developer, point.developer, point.developerVerdict)
        Box(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = DealSpacing.md)
                .height(DealSize.border)
                .background(colors.line)
        )
        OtherAnswer(R.string.home_compare_broker, point.broker, point.brokerVerdict)
    }
}

/** DEAL's answer: tinted, outlined and marked as the best choice. */
@Composable
private fun UsAnswer(@StringRes value: Int) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xxl)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.brandSoft)
            .border(BorderStroke(DealSize.border * 2, colors.brand), shape)
            .padding(DealSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Mark(DealIcons.Check, tint = colors.onBrand, background = colors.brand)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(DealSpacing.xxxs)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
            ) {
                Text(
                    stringResource(R.string.home_compare_us),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.brand
                )
                Text(
                    stringResource(R.string.home_compare_best_short),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBrand,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.accent)
                        .padding(horizontal = DealSpacing.sm, vertical = DealSpacing.xxxs)
                )
            }
            Text(
                stringResource(value),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
        }
    }
}

/** An alternative's answer: plain, with a red cross when it is worse than DEAL's. */
@Composable
private fun OtherAnswer(@StringRes title: Int, @StringRes value: Int, verdict: Verdict) {
    val colors = DealTheme.colors
    Row(
        Modifier.fillMaxWidth().padding(DealSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        when (verdict) {
            Verdict.WORSE -> Mark(
                DealIcons.Close,
                tint = colors.danger,
                background = colors.dangerSoft
            )

            Verdict.NEUTRAL -> Mark(
                DealIcons.Minus,
                tint = colors.muted,
                background = colors.sandSoft
            )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(DealSpacing.xxxs)) {
            Text(
                stringResource(title),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
            Text(
                stringResource(value),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.inkSoft
            )
        }
    }
}

@Composable
private fun Mark(icon: ImageVector, tint: Color, background: Color) {
    Icon(
        icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier
            .size(MarkSize)
            .clip(CircleShape)
            .background(background)
            .padding(DealSpacing.xxs)
    )
}

@Composable
private fun PagerDots(count: Int, current: Int) {
    val colors = DealTheme.colors
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.xxs, Alignment.CenterHorizontally)
    ) {
        repeat(count) { page ->
            val active = page == current
            Box(
                Modifier
                    .height(DealSpacing.xs)
                    .width(if (active) DealSpacing.lg else DealSpacing.xs)
                    .clip(CircleShape)
                    .background(if (active) colors.brand else colors.lineStrong)
            )
        }
    }
}

private val QuestionIconSize = DealSize.iconLarge + DealSpacing.md
private val MarkSize = DealSize.iconLarge

@DealPreviews
@Composable
private fun CompareSectionPreview() {
    DealPreviewSurface { CompareSection(onListUnit = {}) }
}
