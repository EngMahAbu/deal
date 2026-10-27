package com.korashigroup.deal.feature.home.ui

import android.content.res.Resources
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.ui.BudgetSlider
import com.korashigroup.deal.core.ui.compactAmount
import com.korashigroup.deal.core.util.formatNumber
import com.korashigroup.deal.feature.home.domain.CancellationEstimate

/** "See what cancelling would cost you": the website's seller calculator. */
@Composable
internal fun CancellationSection(estimate: CancellationEstimate, onIntent: (HomeIntent) -> Unit) {
    val colors = DealTheme.colors
    Column(
        Modifier.fillMaxWidth().padding(top = DealSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Column(
            Modifier.padding(horizontal = DealSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            Kicker(stringResource(R.string.home_calc_kicker))
            Text(
                stringResource(R.string.home_calc_title),
                style = MaterialTheme.typography.headlineLarge,
                color = colors.brandInk
            )
            Text(
                stringResource(R.string.home_calc_text),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.inkSoft
            )
            IconButtonFilled(
                text = stringResource(R.string.home_sell_list_unit),
                icon = DealIcons.Tag,
                container = colors.accent,
                content = colors.onBrand,
                onClick = { onIntent(HomeIntent.ListUnitClicked) }
            )
        }
        HomeCard { CalculatorCard(estimate, onIntent) }
    }
}

@Composable
private fun CalculatorCard(estimate: CancellationEstimate, onIntent: (HomeIntent) -> Unit) {
    val colors = DealTheme.colors
    Column(
        Modifier.padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        Text(
            stringResource(R.string.home_calc_card_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colors.ink
        )
        BudgetSlider(
            icon = null,
            label = stringResource(R.string.home_calc_contract),
            value = estimate.contract,
            range = CancellationEstimate.ContractRange,
            step = CancellationEstimate.CONTRACT_STEP,
            onChange = { onIntent(HomeIntent.SellContractChanged(it)) }
        )
        BudgetSlider(
            icon = null,
            label = stringResource(R.string.home_calc_paid),
            value = estimate.paid,
            range = CancellationEstimate.PAID_MIN..estimate.contract,
            step = CancellationEstimate.PAID_STEP,
            onChange = { onIntent(HomeIntent.SellPaidChanged(it)) }
        )
        Row(
            Modifier.fillMaxWidth().height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            ResultBox(
                label = stringResource(R.string.home_calc_if_cancel),
                value = stringResource(
                    R.string.home_calc_range,
                    compactAmount(estimate.refundLow),
                    compactAmount(estimate.refundHigh)
                ),
                note = stringResource(R.string.home_calc_over_years),
                highlighted = false
            )
            ResultBox(
                label = stringResource(R.string.home_calc_sell_us),
                value = compactAmount(estimate.paid),
                note = stringResource(R.string.home_calc_cash_on_transfer),
                highlighted = true
            )
        }
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(DealRadius.xxl))
                .background(colors.dangerSoft)
                .padding(DealSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
        ) {
            Text(
                stringResource(
                    R.string.home_calc_costs,
                    compactAmount(estimate.lossLow),
                    compactAmount(estimate.lossHigh)
                ),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = colors.danger
            )
            Text(
                stringResource(
                    R.string.home_calc_costs_text,
                    formatNumber(estimate.lossPercentLow),
                    formatNumber(estimate.lossPercentHigh)
                ),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.danger
            )
        }
        TextButton(
            onClick = { onIntent(HomeIntent.ShareEstimateClicked) },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Icon(
                DealIcons.Share,
                contentDescription = null,
                tint = colors.brand,
                modifier = Modifier.size(DealSize.iconMedium)
            )
            Text(
                stringResource(R.string.home_calc_share),
                style = MaterialTheme.typography.titleSmall,
                color = colors.brand,
                modifier = Modifier.padding(start = DealSpacing.sm)
            )
        }
    }
}

@Composable
private fun RowScope.ResultBox(label: String, value: String, note: String, highlighted: Boolean) {
    val colors = DealTheme.colors
    val content = if (highlighted) colors.onBrand else colors.muted
    Column(
        Modifier
            .weight(1f)
            .fillMaxHeight()
            .clip(RoundedCornerShape(DealRadius.xxl))
            .background(if (highlighted) colors.brand else colors.sandSoft)
            .border(
                BorderStroke(DealSize.border, if (highlighted) colors.brand else colors.sand),
                RoundedCornerShape(DealRadius.xxl)
            )
            .padding(DealSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
        ) {
            if (!highlighted) {
                Icon(
                    DealIcons.ArrowDownRight,
                    contentDescription = null,
                    tint = content,
                    modifier = Modifier.size(DealSize.iconSmall)
                )
            }
            Text(label, style = MaterialTheme.typography.bodyMedium, color = content)
        }
        Text(
            value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = if (highlighted) colors.onBrand else colors.ink,
            textDecoration = if (highlighted) null else TextDecoration.LineThrough
        )
        Text(note, style = MaterialTheme.typography.bodySmall, color = content, maxLines = 1)
    }
}

/** One line of the comparison: a label, the value, and whether it counts against this option. */
private data class CompareRow(val label: Int, val value: Int, val bad: Boolean)

/** "Compare for yourself": selling through DEAL against cancelling and a broker. */
@Composable
internal fun CompareSection(onListUnit: () -> Unit) {
    val colors = DealTheme.colors
    Column(
        Modifier.fillMaxWidth().padding(vertical = DealSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Column(
            Modifier.padding(horizontal = DealSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            Kicker(stringResource(R.string.home_compare_kicker))
            Text(
                stringResource(R.string.home_compare_title),
                style = MaterialTheme.typography.headlineLarge,
                color = colors.brandInk
            )
        }
        UsCard()
        OptionCard(
            R.string.home_compare_developer,
            listOf(
                CompareRow(R.string.home_compare_get, R.string.home_compare_dev_get, bad = true),
                CompareRow(R.string.home_compare_when, R.string.home_compare_dev_when, bad = true),
                CompareRow(
                    R.string.home_compare_arrears,
                    R.string.home_compare_dev_arrears,
                    bad = true
                ),
                CompareRow(R.string.home_compare_privacy, R.string.home_compare_none, bad = false),
                CompareRow(R.string.home_compare_safe, R.string.home_compare_none, bad = false),
                CompareRow(R.string.home_compare_options, R.string.home_compare_no, bad = true)
            )
        )
        OptionCard(
            R.string.home_compare_broker,
            listOf(
                CompareRow(R.string.home_compare_get, R.string.home_compare_broker_get, bad = true),
                CompareRow(
                    R.string.home_compare_when,
                    R.string.home_compare_broker_when,
                    bad = false
                ),
                CompareRow(
                    R.string.home_compare_arrears,
                    R.string.home_compare_broker_arrears,
                    bad = true
                ),
                CompareRow(
                    R.string.home_compare_privacy,
                    R.string.home_compare_broker_privacy,
                    bad = true
                ),
                CompareRow(
                    R.string.home_compare_safe,
                    R.string.home_compare_broker_safe,
                    bad = true
                ),
                CompareRow(R.string.home_compare_options, R.string.home_compare_no, bad = true)
            )
        )
        IconButtonFilled(
            text = stringResource(R.string.home_sell_list_unit_now),
            icon = DealIcons.Tag,
            container = colors.accent,
            content = colors.onBrand,
            onClick = onListUnit,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
private fun UsCard() {
    val colors = DealTheme.colors
    val rows = listOf(
        CompareRow(R.string.home_compare_get, R.string.home_compare_us_get, bad = false),
        CompareRow(R.string.home_compare_when, R.string.home_compare_us_when, bad = false),
        CompareRow(R.string.home_compare_arrears, R.string.home_compare_us_arrears, bad = false),
        CompareRow(R.string.home_compare_privacy, R.string.home_compare_us_privacy, bad = false),
        CompareRow(R.string.home_compare_safe, R.string.home_compare_us_safe, bad = false),
        CompareRow(R.string.home_compare_options, R.string.home_compare_us_options, bad = false)
    )
    // The ribbon sits on the card's top edge, half outside it.
    Box(
        Modifier.fillMaxWidth().padding(horizontal = DealSpacing.lg).padding(top = DealSpacing.lg)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(DealRadius.xxxl))
                .background(colors.brandSoft)
                .border(
                    BorderStroke(DealSize.border * 2, colors.brand),
                    RoundedCornerShape(DealRadius.xxxl)
                )
                .padding(DealSpacing.xl)
                .padding(top = DealSpacing.md),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.home_compare_us),
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.brandInk,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    stringResource(R.string.home_compare_zero_fee),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBrand,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.brand)
                        .padding(horizontal = DealSpacing.md, vertical = DealSpacing.xs)
                )
            }
            rows.forEach {
                CompareLine(it, mark = colors.brand, markSoft = colors.brand, check = true)
            }
        }
        Row(
            Modifier
                .align(Alignment.TopCenter)
                .offset(y = -DealSpacing.lg)
                .clip(CircleShape)
                .background(colors.brand)
                .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
        ) {
            Icon(
                DealIcons.Star,
                contentDescription = null,
                tint = colors.onBrand,
                modifier = Modifier.size(DealSize.iconSmall)
            )
            Text(
                stringResource(R.string.home_compare_best),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.onBrand
            )
        }
    }
}

@Composable
private fun OptionCard(title: Int, rows: List<CompareRow>) {
    val colors = DealTheme.colors
    HomeCard {
        Column(
            Modifier.padding(DealSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
        ) {
            Text(
                stringResource(title),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.brandInk
            )
            rows.forEach {
                CompareLine(it, mark = colors.danger, markSoft = colors.dangerSoft, check = false)
            }
        }
    }
}

/** A check in a filled circle for DEAL, a red dot in a soft circle for a downside, nothing otherwise. */
@Composable
private fun CompareLine(row: CompareRow, mark: Color, markSoft: Color, check: Boolean) {
    val colors = DealTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)) {
        Box(Modifier.size(MarkSize), contentAlignment = Alignment.Center) {
            when {
                check -> Icon(
                    DealIcons.Check,
                    contentDescription = null,
                    tint = colors.onBrand,
                    modifier = Modifier
                        .size(MarkSize)
                        .clip(CircleShape)
                        .background(mark)
                        .padding(DealSpacing.xs)
                )

                row.bad -> Box(
                    Modifier.size(MarkSize).clip(CircleShape).background(markSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Box(Modifier.size(DealSpacing.md).clip(CircleShape).background(mark))
                }
            }
        }
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(row.label),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted
            )
            Text(
                stringResource(row.value),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.ink,
                textAlign = TextAlign.Start
            )
        }
    }
}

private val MarkSize = DealSize.iconLarge + DealSpacing.xs

@DealPreviews
@Composable
private fun CancellationSectionPreview() {
    DealPreviewSurface { CancellationSection(CancellationEstimate.Default, onIntent = {}) }
}

@DealPreviews
@Composable
private fun CompareSectionPreview() {
    DealPreviewSurface { CompareSection(onListUnit = {}) }
}

/** The website's share message for the calculator ("Send this to someone you trust"). */
internal fun estimateShareText(resources: Resources, estimate: CancellationEstimate): String {
    fun amount(value: Long) = compactAmount(resources, value)
    return resources.getString(
        R.string.home_calc_share_text,
        amount(estimate.contract),
        amount(estimate.paid),
        amount(estimate.refundLow),
        amount(estimate.refundHigh),
        amount(estimate.lossLow),
        amount(estimate.lossHigh)
    )
}
