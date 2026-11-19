package com.korashigroup.deal.feature.units.ui.detail

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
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
import com.korashigroup.deal.core.model.isReadyNow
import com.korashigroup.deal.core.model.monthlyInstallment
import com.korashigroup.deal.core.model.savings
import com.korashigroup.deal.core.model.savingsPercent
import com.korashigroup.deal.core.model.sellerDiscount
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.ui.compactAmount
import com.korashigroup.deal.core.ui.unit.UnitCard
import com.korashigroup.deal.core.util.formatNumber
import kotlin.math.roundToInt
import kotlin.math.roundToLong

private val BarHeight = 12.dp
private val SimilarCardWidth = 300.dp
private val CheckMarkSize = 28.dp

/**
 * Section after photos: 5/6 core property specs
 * (Type, Area, Bedrooms, Bathrooms, Finishing, Delivery) + Views.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun UnitSpecsGrid(unit: UnitListing, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val language = appLanguage()
    val specs = unit.specs

    val items = listOfNotNull(
        SpecItem(
            icon = DealIcons.Building,
            label = stringResource(R.string.unit_detail_spec_type),
            value = unit.type.get(language).ifBlank { unit.category }
        ),
        SpecItem(
            icon = DealIcons.Maximize2,
            label = stringResource(R.string.unit_detail_spec_area),
            value = stringResource(
                R.string.unit_detail_sqm,
                formatNumber(specs.areaM2.roundToLong())
            )
        ),
        if (specs.bedrooms > 0) {
            SpecItem(
                icon = DealIcons.BedDouble,
                label = stringResource(R.string.unit_detail_spec_bedrooms),
                value = formatNumber(specs.bedrooms)
            )
        } else {
            null
        },
        if (specs.bathrooms > 0) {
            SpecItem(
                icon = DealIcons.Bath,
                label = stringResource(R.string.unit_detail_spec_bathrooms),
                value = formatNumber(specs.bathrooms)
            )
        } else {
            null
        },
        specs.finishing.get(language).takeIf { it.isNotBlank() }?.let {
            SpecItem(
                icon = DealIcons.Paintbrush,
                label = stringResource(R.string.unit_detail_spec_finishing),
                value = it
            )
        },
        SpecItem(
            icon = DealIcons.Key,
            label = stringResource(R.string.unit_detail_spec_delivery),
            value = deliveryShort(unit)
        )
    )

    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxl))
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xxl))
            .padding(DealSpacing.md)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            items.chunked(2).forEachIndexed { index, rowItems ->
                if (index > 0) {
                    HorizontalDivider(color = colors.line)
                }
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SpecTile(rowItems[0], modifier = Modifier.weight(1f))
                    if (rowItems.size > 1) {
                        Box(
                            Modifier
                                .width(DealSize.border)
                                .height(44.dp)
                                .background(colors.line)
                        )
                        SpecTile(rowItems[1], modifier = Modifier.weight(1f))
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
            if (specs.views.isNotEmpty()) {
                HorizontalDivider(color = colors.line)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
                ) {
                    Text(
                        stringResource(R.string.unit_detail_spec_views_label),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
                    ) {
                        specs.views.forEach { view ->
                            Text(
                                view,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.inkSoft,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(colors.surface)
                                    .border(BorderStroke(DealSize.border, colors.line), CircleShape)
                                    .padding(
                                        horizontal = DealSpacing.md,
                                        vertical = DealSpacing.xxs
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class SpecItem(val icon: ImageVector, val label: String, val value: String)

@Composable
private fun SpecTile(item: SpecItem, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Row(
        modifier.padding(horizontal = DealSpacing.xs, vertical = DealSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        Box(
            Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(DealRadius.lg))
                .background(colors.brandSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                item.icon,
                contentDescription = null,
                tint = colors.brand,
                modifier = Modifier.size(DealSize.iconMedium)
            )
        }
        Column(Modifier.weight(1f)) {
            Text(item.label, style = MaterialTheme.typography.labelSmall, color = colors.muted)
            Text(
                item.value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * "The numbers" 6-tile grid from the website: Owner paid, Left to developer, Contract price,
 * Monthly, Instalments left, Duration.
 */
@Composable
internal fun TheNumbersCard(unit: UnitListing, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val language = appLanguage()
    val currency = stringResource(R.string.unit_detail_currency)

    val remainingCount = unit.installments.remainingCount?.takeIf { it > 0 }
        ?: if (unit.installments.value >
            0
        ) {
            (unit.price.remaining.toDouble() / unit.installments.value).roundToInt()
        } else {
            0
        }
    val monthsPerFreq = mapOf("شهري" to 1, "ربع سنوي" to 3, "نصف سنوي" to 6, "سنوي" to 12)
    val totalMonths = if (remainingCount > 0) {
        remainingCount * (monthsPerFreq[unit.installments.frequency] ?: 3)
    } else {
        (unit.installments.periodYears * 12).roundToInt()
    }

    val installmentsLeftStr = if (remainingCount > 0) {
        when (unit.installments.frequency) {
            "ربع سنوي" -> stringResource(
                R.string.unit_detail_installments_left_quarterly,
                formatNumber(remainingCount)
            )

            "شهري" -> stringResource(
                R.string.unit_detail_installments_left_monthly,
                formatNumber(remainingCount)
            )

            "نصف سنوي" -> stringResource(
                R.string.unit_detail_installments_left_semiannual,
                formatNumber(remainingCount)
            )

            "سنوي" -> stringResource(
                R.string.unit_detail_installments_left_annual,
                formatNumber(remainingCount)
            )

            else -> stringResource(
                R.string.unit_detail_installments_left_default,
                formatNumber(remainingCount)
            )
        }
    } else {
        null
    }

    val durationStr = if (totalMonths > 0) {
        val years = totalMonths / 12
        val months = totalMonths % 12
        formatDuration(years, months, language)
    } else {
        null
    }

    DetailCard(modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            Text(
                stringResource(R.string.unit_detail_numbers_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
            Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
                NumberTile(
                    label = stringResource(R.string.unit_detail_number_owner_paid),
                    value = "${formatNumber(unit.price.paidCash)} $currency",
                    modifier = Modifier.weight(1f)
                )
                NumberTile(
                    label = stringResource(R.string.unit_detail_number_left_to_developer),
                    value = "${formatNumber(unit.price.remaining)} $currency",
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
                NumberTile(
                    label = stringResource(R.string.unit_detail_number_contract_price),
                    value = "${formatNumber(unit.price.originalContract)} $currency",
                    modifier = Modifier.weight(1f)
                )
                NumberTile(
                    label = stringResource(R.string.unit_detail_number_monthly),
                    value = "${formatNumber(unit.monthlyInstallment)} $currency",
                    modifier = Modifier.weight(1f)
                )
            }
            if (installmentsLeftStr != null || durationStr != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
                    if (installmentsLeftStr != null) {
                        NumberTile(
                            label = stringResource(R.string.unit_detail_number_installments_left),
                            value = installmentsLeftStr,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (durationStr != null) {
                        NumberTile(
                            label = stringResource(R.string.unit_detail_number_duration),
                            value = durationStr,
                            modifier = Modifier.weight(1f)
                        )
                    } else if (installmentsLeftStr != null) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun NumberTile(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Column(
        modifier
            .clip(RoundedCornerShape(DealRadius.xl))
            .background(colors.paper)
            .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.md),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = colors.muted)
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.ink
        )
    }
}

private fun formatDuration(years: Int, months: Int, language: String): String = if (language ==
    "ar"
) {
    val yStr = when {
        years == 0 -> ""
        years == 1 -> "سنة"
        years == 2 -> "سنتين"
        years in 3..10 -> "$years سنين"
        else -> "$years سنة"
    }
    val mStr = when {
        months == 0 -> ""
        months == 1 -> "شهر"
        months == 2 -> "شهرين"
        months in 3..10 -> "$months شهور"
        else -> "$months شهر"
    }
    listOf(yStr, mStr).filter { it.isNotBlank() }.joinToString(" و ").ifBlank { "—" }
} else {
    val yStr = if (years > 0) "$years yr${if (years > 1) "s" else ""}" else ""
    val mStr = if (months > 0) "$months mo" else ""
    listOf(yStr, mStr).filter { it.isNotBlank() }.joinToString(" ").ifBlank { "—" }
}

/** "How much you save": contract price against today's developer price, as two bars. */
@Composable
internal fun SavingsCard(unit: UnitListing, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val market = unit.price.currentMarket
    if (market <= 0) return
    DetailCard(modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    stringResource(R.string.unit_detail_savings_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.ink,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Text(
                    stringResource(
                        R.string.unit_detail_savings_pill,
                        compactAmount(unit.savings),
                        unit.savingsPercent
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.accent,
                    maxLines = 1,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.accentSoft)
                        .padding(horizontal = DealSpacing.md, vertical = DealSpacing.xs)
                )
            }
            PriceBar(
                label = stringResource(R.string.unit_detail_contract_you_pay),
                amount = unit.price.originalContract,
                fraction = (unit.price.originalContract.toFloat() / market).coerceIn(0f, 1f),
                fill = colors.brand
            )
            PriceBar(
                label = stringResource(R.string.unit_detail_developer_today),
                amount = market,
                fraction = 1f,
                fill = colors.lineStrong
            )
            Text(
                listOfNotNull(
                    if (unit.hasSellerDiscount) {
                        stringResource(
                            R.string.unit_detail_savings_note_discount,
                            compactAmount(unit.sellerDiscount)
                        )
                    } else {
                        null
                    },
                    stringResource(
                        R.string.unit_detail_savings_note_fee,
                        BUYER_FEE_PERCENT.toString()
                    ),
                    stringResource(R.string.unit_detail_savings_note_estimate)
                ).joinToString(" "),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
        }
    }
}

@Composable
private fun PriceBar(label: String, amount: Long, fraction: Float, fill: Color) {
    val colors = DealTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
        Row {
            Text(
                label,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.inkSoft,
                modifier = Modifier.weight(1f)
            )
            Text(
                stringResource(R.string.unit_detail_amount, formatNumber(amount)),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(BarHeight)
                .clip(CircleShape)
                .background(colors.line)
        ) {
            Box(
                Modifier
                    .fillMaxWidth(fraction)
                    .height(BarHeight)
                    .clip(CircleShape)
                    .background(fill)
            )
        }
    }
}

/** Left to developer, contract price, delivery and area, two by two. */
@Composable
internal fun KeyFigures(unit: UnitListing, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
        Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            FigureTile(
                R.string.unit_detail_left_to_developer,
                compactAmount(unit.price.remaining),
                money = true
            )
            FigureTile(
                R.string.unit_detail_contract_price,
                compactAmount(unit.price.originalContract),
                money = true
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            FigureTile(R.string.unit_detail_delivery, deliveryShort(unit), money = false)
            FigureTile(
                R.string.unit_detail_area,
                stringResource(
                    R.string.unit_card_area,
                    formatNumber(unit.specs.areaM2.roundToLong())
                ),
                money = false
            )
        }
    }
}

@Composable
private fun RowScope.FigureTile(@StringRes label: Int, value: String, money: Boolean) {
    val colors = DealTheme.colors
    Column(
        Modifier
            .weight(1f)
            .clip(RoundedCornerShape(DealRadius.xxl))
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xxl))
            .padding(DealSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        Text(
            stringResource(label),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.muted
        )
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
        ) {
            Text(
                value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
            if (money) {
                Text(
                    stringResource(R.string.unit_detail_currency),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.ink,
                    modifier = Modifier.padding(bottom = DealSpacing.xxxs)
                )
            }
        }
    }
}

/** "2027", or "Ready now" (the website's helper `Ts`); the year comes from the delivery date when there is one. */
@Composable
private fun deliveryShort(unit: UnitListing): String = when {
    unit.isReadyNow -> stringResource(R.string.unit_detail_ready_now)
    !unit.delivery.date.isNullOrBlank() -> unit.delivery.date.take(YEAR_LENGTH)
    else -> unit.delivery.status.get(appLanguage())
}

private const val YEAR_LENGTH = 4

/** Area, beds, baths, finishing and delivery as outlined chips. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SpecChips(unit: UnitListing, modifier: Modifier = Modifier) {
    val language = appLanguage()
    val specs = unit.specs
    FlowRow(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        if (specs.areaM2 > 0) {
            SpecChip(
                DealIcons.SquareDashed,
                stringResource(R.string.unit_card_area, formatNumber(specs.areaM2.roundToLong()))
            )
        }
        if (specs.bedrooms > 0) {
            SpecChip(
                DealIcons.BedDouble,
                stringResource(R.string.unit_card_beds, formatNumber(specs.bedrooms))
            )
        }
        if (specs.bathrooms > 0) {
            SpecChip(
                DealIcons.Bath,
                stringResource(R.string.unit_detail_baths, formatNumber(specs.bathrooms))
            )
        }
        specs.finishing.get(language).takeIf {
            it.isNotBlank()
        }?.let { SpecChip(DealIcons.Paintbrush, it) }
        unit.delivery.status.get(language).takeIf {
            it.isNotBlank()
        }?.let { SpecChip(DealIcons.Key, it) }
    }
}

@Composable
private fun SpecChip(icon: ImageVector, text: String) {
    val colors = DealTheme.colors
    Row(
        Modifier
            .border(BorderStroke(DealSize.border, colors.lineStrong), CircleShape)
            .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = colors.inkSoft,
            modifier = Modifier.size(DealSize.iconMedium)
        )
        Text(text, style = MaterialTheme.typography.bodyLarge, color = colors.inkSoft)
    }
}

/** "We've checked": 4 verification checks with green circled checkmark, matching website. */
@Composable
internal fun WeveCheckedCard(unit: UnitListing, modifier: Modifier = Modifier) {
    val checks = listOf(
        unit.verification.verifiedContract to R.string.unit_detail_check_contract,
        (unit.verification.developerStatementVerified || unit.verification.verifiedContract) to
            R.string.unit_detail_check_payments,
        !unit.terms.hasLatePenalties to R.string.unit_detail_check_penalties,
        (unit.price.overprice == 0L) to R.string.unit_detail_check_overprice
    )
    DetailCard(modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            CardTitle(R.string.unit_detail_checked_title)
            checks.forEach { (ok, label) -> CheckLine(ok, stringResource(label)) }
        }
    }
}

/** "Payment plan": separate card with installment, schedule, total payment plan, and next due date. */
@Composable
internal fun PaymentPlanCard(unit: UnitListing, modifier: Modifier = Modifier) {
    val installments = unit.installments
    val currency = stringResource(R.string.unit_detail_currency)
    DetailCard(modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            CardTitle(R.string.unit_detail_plan_title)
            InfoRow(
                stringResource(R.string.unit_detail_plan_installment),
                "${formatNumber(installments.value)} $currency"
            )
            InfoRow(
                stringResource(R.string.unit_detail_plan_every),
                frequencyLabel(installments.frequency)
            )
            InfoRow(
                stringResource(R.string.unit_detail_plan_for),
                stringResource(
                    R.string.unit_detail_plan_years,
                    yearsLabel(installments.periodYears)
                )
            )
            installments.nextDate?.takeIf { it.isNotBlank() }?.let {
                InfoRow(stringResource(R.string.unit_detail_plan_next_due), it)
            }
        }
    }
}

@Composable
private fun CheckLine(ok: Boolean, text: String) {
    val colors = DealTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Icon(
            DealIcons.CircleCheck,
            contentDescription = null,
            tint = if (ok) Color(0xFF059669) else colors.lineStrong,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text,
            style = MaterialTheme.typography.bodyLarge,
            color = if (ok) colors.ink else colors.muted,
            textDecoration = if (ok) null else TextDecoration.LineThrough
        )
    }
}

/** The backend sends the frequency in Arabic only; unknown values are shown as sent. */
@Composable
internal fun frequencyLabel(frequency: String): String = when (frequency) {
    "شهري" -> stringResource(R.string.unit_detail_freq_monthly)
    "ربع سنوي" -> stringResource(R.string.unit_detail_freq_quarterly)
    "نصف سنوي" -> stringResource(R.string.unit_detail_freq_semiannual)
    "سنوي" -> stringResource(R.string.unit_detail_freq_annual)
    else -> frequency
}

/** 5.0 → "5", 2.5 → "2.5". */
private fun yearsLabel(years: Double): String =
    if (years % 1.0 == 0.0) formatNumber(years.toLong()) else years.toString()

/** Overdue and fines, transfer fee, maintenance deposit, tax, seller discount, swap, and the two-payment terms. */
@Composable
internal fun DuesCard(
    unit: UnitListing,
    onIntent: (UnitDetailIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val language = appLanguage()
    val terms = unit.terms

    val overdueValue = if (terms.hasLatePenalties || terms.overdueFinesAmount > 0) {
        val amount = stringResource(
            R.string.unit_detail_amount,
            formatNumber(terms.overdueFinesAmount)
        )
        if (terms.hasOverdueFinesDeducted) {
            stringResource(R.string.unit_detail_dues_deducted, amount)
        } else {
            amount
        }
    } else {
        stringResource(R.string.unit_detail_dues_none)
    }
    val overdueBad = terms.hasLatePenalties || terms.overdueFinesAmount > 0

    DetailCard(modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            CardTitle(R.string.unit_detail_dues_title)

            Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
                DuesTile(
                    label = stringResource(R.string.unit_detail_dues_overdue),
                    value = overdueValue,
                    isBad = overdueBad
                )
                DuesTile(
                    label = stringResource(R.string.unit_detail_dues_transfer),
                    value = stringResource(R.string.unit_detail_dues_transfer_buyer)
                )
                DuesTile(
                    label = stringResource(R.string.unit_detail_dues_maintenance),
                    value = stringResource(
                        if (terms.hasMaintenanceDepositPaid) {
                            R.string.unit_detail_dues_paid
                        } else {
                            R.string.unit_detail_dues_not_paid
                        }
                    )
                )
                taxLabel(terms.taxCategory)?.let {
                    DuesTile(
                        label = stringResource(R.string.unit_detail_dues_tax),
                        value = stringResource(it)
                    )
                }
                if (unit.hasSellerDiscount) {
                    val formatted = stringResource(
                        R.string.unit_detail_amount,
                        formatNumber(unit.sellerDiscount)
                    )
                    DuesTile(
                        label = stringResource(R.string.unit_detail_dues_seller_discount),
                        value = stringResource(
                            R.string.unit_detail_dues_discount_format,
                            formatted
                        )
                    )
                }
                if (terms.eligibleForSwap) {
                    val anyUnit = stringResource(R.string.unit_detail_dues_swap_any)
                    DuesTile(
                        label = stringResource(R.string.unit_detail_dues_swap),
                        value = terms.swapTarget.get(language).ifBlank { anyUnit }
                    )
                }
            }

            // Explanatory note matching website
            Text(
                stringResource(R.string.unit_detail_dues_note),
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSoft,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(DealRadius.xl))
                    .background(colors.paper)
                    .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.md)
            )

            // Before paying anything, read the buyer rules
            Row(
                Modifier
                    .clickable(role = Role.Button) {
                        onIntent(UnitDetailIntent.BuyerRulesClicked)
                    }
                    .padding(vertical = DealSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
            ) {
                Icon(
                    DealIcons.ScrollText,
                    contentDescription = null,
                    tint = colors.ink,
                    modifier = Modifier.size(DealSize.iconSmall)
                )
                Text(
                    stringResource(R.string.unit_detail_read_buyer_rules),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.ink,
                    textDecoration = TextDecoration.Underline
                )
            }

            // Cash in two payments terms
            val cashTerms = terms.cashInstallmentsTerms
            if (terms.acceptsInstallmentsForCash && !cashTerms.isNullOrBlank()) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(DealRadius.xl))
                        .background(colors.paper)
                        .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.md)
                ) {
                    Text(
                        buildAnnotatedString {
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = colors.ink)) {
                                append(stringResource(R.string.unit_detail_cash_two_payments))
                            }
                            withStyle(SpanStyle(color = colors.inkSoft)) {
                                append(cashTerms)
                            }
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
private fun DuesTile(label: String, value: String, isBad: Boolean = false) {
    val colors = DealTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xl))
            .background(colors.paper)
            .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.md),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.muted
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (isBad) colors.danger else colors.ink,
            textAlign = TextAlign.End,
            modifier = Modifier.padding(start = DealSpacing.md)
        )
    }
}

@StringRes
private fun taxLabel(category: String?): Int? = when (category) {
    "residential_exempt" -> R.string.unit_detail_tax_residential_exempt
    "commercial_vat" -> R.string.unit_detail_tax_commercial_vat
    "business_tax" -> R.string.unit_detail_tax_business
    else -> null
}

private fun percentLabel(percent: Double): String =
    if (percent % 1.0 == 0.0) formatNumber(percent.toLong()) else percent.toString()

@Composable
private fun CardTitle(@StringRes title: Int) {
    Text(
        stringResource(title),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = DealTheme.colors.ink
    )
}

@Composable
private fun InfoRow(label: String, value: String, valueColor: Color = DealTheme.colors.ink) {
    Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = DealTheme.colors.muted)
        Text(
            value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
internal fun AboutSection(unit: UnitListing, modifier: Modifier = Modifier) {
    val description = unit.description.get(appLanguage())
    if (description.isBlank()) return
    DetailCard(modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
            CardTitle(R.string.unit_detail_about)
            Text(
                description,
                style = MaterialTheme.typography.bodyMedium,
                color = DealTheme.colors.inkSoft,
                lineHeight = MaterialTheme.typography.bodyLarge.lineHeight
            )
        }
    }
}

/**
 * Banner replacing OffersRow: compares other units in the same project/compound.
 */
@Composable
internal fun CompareProjectBanner(
    unit: UnitListing,
    otherUnitsCount: Int,
    lowestCash: Long,
    onCompareClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (otherUnitsCount <= 0) return
    val colors = DealTheme.colors

    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxl))
            .background(colors.paper.copy(alpha = 0.7f))
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xxl))
            .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            Modifier.weight(1f, fill = false).padding(end = DealSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .border(BorderStroke(DealSize.border, colors.line), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    DealIcons.ChartColumn,
                    contentDescription = null,
                    tint = colors.brand,
                    modifier = Modifier.size(DealSize.iconMedium)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs)) {
                Text(
                    stringResource(
                        R.string.unit_detail_compare_project_title,
                        formatNumber(otherUnitsCount),
                        stringResource(R.string.unit_detail_compare_project_same)
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.ink
                )
                Text(
                    stringResource(
                        R.string.unit_detail_compare_project_subtitle,
                        formatNumber(lowestCash),
                        formatNumber(unit.cashRequired)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSoft
                )
            }
        }
        Text(
            stringResource(R.string.unit_detail_compare_project_action),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = colors.brand,
            modifier = Modifier
                .clickable(role = Role.Button, onClick = onCompareClick)
                .padding(DealSpacing.xs)
        )
    }
}

@Composable
internal fun SimilarUnits(
    units: List<UnitListing>,
    savedIds: Set<String>,
    compareIds: Set<String> = emptySet(),
    onIntent: (UnitDetailIntent) -> Unit
) {
    if (units.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
        Text(
            stringResource(R.string.unit_detail_similar),
            style = MaterialTheme.typography.headlineSmall,
            color = DealTheme.colors.ink,
            modifier = Modifier.padding(horizontal = DealSpacing.pageHorizontal)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = DealSpacing.pageHorizontal),
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            items(units, key = { it.id }) { unit ->
                UnitCard(
                    unit = unit,
                    onClick = { onIntent(UnitDetailIntent.SimilarUnitClicked(unit.id)) },
                    onFavouriteClick = {
                        onIntent(UnitDetailIntent.SimilarFavouriteClicked(unit.id))
                    },
                    saved = unit.id in savedIds,
                    onCompareClick = {
                        onIntent(UnitDetailIntent.SimilarCompareClicked(unit.id))
                    },
                    isCompared = unit.id in compareIds,
                    modifier = Modifier.width(SimilarCardWidth)
                )
            }
        }
    }
}
