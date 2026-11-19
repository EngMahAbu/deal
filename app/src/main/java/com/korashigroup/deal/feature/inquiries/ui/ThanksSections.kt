package com.korashigroup.deal.feature.inquiries.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.korashigroup.deal.core.model.buyerFee
import com.korashigroup.deal.core.model.cashRequired
import com.korashigroup.deal.core.model.monthlyInstallment
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.ui.unit.UnitCard
import com.korashigroup.deal.core.util.formatNumber
import com.korashigroup.deal.feature.units.ui.detail.frequencyLabel
import kotlin.math.roundToLong

private val StepIconSize = DealSize.headerButton - DealSpacing.xxs
private val ThumbWidth = 96.dp
private val ThumbHeight = 80.dp
private val SuggestionCardWidth = 300.dp

/** One row of the "What happens next" list; [feeInDesc] fills the buyer fee percent into the description. */
internal data class ThanksStepItem(
    val icon: ImageVector,
    val titleRes: Int,
    val descRes: Int,
    val feeInDesc: Boolean = false
)

/** The website's steps per kind (component `R5`); alert and contact have none. */
@Composable
internal fun thanksSteps(kind: ThanksKind): List<ThanksStepItem> = when (kind) {
    ThanksKind.SELL -> listOf(
        ThanksStepItem(
            DealIcons.ClipboardCheck,
            R.string.thanks_step_sell_1_title,
            R.string.thanks_step_sell_1_desc
        ),
        ThanksStepItem(
            DealIcons.Phone,
            R.string.thanks_step_sell_2_title,
            R.string.thanks_step_sell_2_desc
        ),
        ThanksStepItem(
            DealIcons.Users,
            R.string.thanks_step_sell_3_title,
            R.string.thanks_step_sell_3_desc
        ),
        ThanksStepItem(
            DealIcons.Handshake,
            R.string.thanks_step_sell_4_title,
            R.string.thanks_step_sell_4_desc
        )
    )

    ThanksKind.VIEWING -> listOf(
        ThanksStepItem(
            DealIcons.Phone,
            R.string.thanks_step_viewing_1_title,
            R.string.thanks_step_viewing_1_desc
        ),
        ThanksStepItem(
            DealIcons.CalendarCheck,
            R.string.thanks_step_viewing_2_title,
            R.string.thanks_step_viewing_2_desc
        ),
        ThanksStepItem(
            DealIcons.FileSearch,
            R.string.thanks_step_viewing_3_title,
            R.string.thanks_step_viewing_3_desc
        ),
        ThanksStepItem(
            DealIcons.FilePenLine,
            R.string.thanks_step_viewing_4_title,
            R.string.thanks_step_viewing_4_desc
        ),
        ThanksStepItem(
            DealIcons.Handshake,
            R.string.thanks_step_viewing_5_title,
            R.string.thanks_step_viewing_5_desc,
            feeInDesc = true
        )
    )

    ThanksKind.STATEMENT -> listOf(
        ThanksStepItem(
            DealIcons.Phone,
            R.string.thanks_step_statement_1_title,
            R.string.thanks_step_statement_1_desc
        ),
        ThanksStepItem(
            DealIcons.FileSearch,
            R.string.thanks_step_statement_2_title,
            R.string.thanks_step_statement_2_desc
        ),
        ThanksStepItem(
            DealIcons.ClipboardCheck,
            R.string.thanks_step_statement_3_title,
            R.string.thanks_step_statement_3_desc
        ),
        ThanksStepItem(
            DealIcons.Handshake,
            R.string.thanks_step_statement_4_title,
            R.string.thanks_step_statement_4_desc
        )
    )

    ThanksKind.SWAP -> listOf(
        ThanksStepItem(
            DealIcons.Phone,
            R.string.thanks_step_swap_1_title,
            R.string.thanks_step_swap_1_desc
        ),
        ThanksStepItem(
            DealIcons.FileSearch,
            R.string.thanks_step_swap_2_title,
            R.string.thanks_step_swap_2_desc
        ),
        ThanksStepItem(
            DealIcons.Users,
            R.string.thanks_step_swap_3_title,
            R.string.thanks_step_swap_3_desc
        ),
        ThanksStepItem(
            DealIcons.Handshake,
            R.string.thanks_step_swap_4_title,
            R.string.thanks_step_swap_4_desc,
            feeInDesc = true
        )
    )

    ThanksKind.CONTACT, ThanksKind.ALERT -> emptyList()
}

@Composable
private fun money(amount: Long): String = stringResource(R.string.price_egp, formatNumber(amount))

/** The sell request number in a brand-bordered card, with a copy button that reads "Copied" for a moment. */
@Composable
internal fun RequestNumberCard(code: String, copied: Boolean, onCopy: () -> Unit) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.card)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(BorderStroke(DealSize.border * 2, colors.brand), shape)
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Text(
            stringResource(R.string.thanks_request_number_label),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.muted
        )
        Text(
            code,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = colors.ink
        )
        DealButton(
            text = stringResource(
                if (copied) R.string.thanks_copied else R.string.thanks_copy_number
            ),
            onClick = onCopy,
            variant = DealButtonVariant.Accent,
            leadingIcon = if (copied) DealIcons.Check else DealIcons.Copy
        )
    }
}

/** Photo, compound, location and code: the head of the viewing card and the whole swap card. */
@Composable
private fun UnitHeader(unit: UnitListing, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val language = appLanguage()
    Row(
        modifier.padding(DealSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        AsyncImage(
            model = unit.images.firstOrNull(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .width(ThumbWidth)
                .height(ThumbHeight)
                .clip(RoundedCornerShape(DealRadius.xl))
                .background(colors.paper)
        )
        Column(Modifier.weight(1f)) {
            Text(
                unit.compound.get(language),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                unit.place.location.get(language),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            unit.verification.code?.takeIf { it.isNotBlank() }?.let { code ->
                Text(
                    code,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.muted,
                    modifier = Modifier.padding(top = DealSpacing.xxs)
                )
            }
        }
    }
}

@Composable
private fun Modifier.thanksCard(): Modifier {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.card)
    return fillMaxWidth()
        .clip(shape)
        .background(colors.surface)
        .border(BorderStroke(DealSize.border, colors.line), shape)
}

/** The unit a swap was requested for; tapping it opens the unit. */
@Composable
internal fun SwapUnitCard(unit: UnitListing, onClick: () -> Unit) {
    UnitHeader(unit, Modifier.thanksCard().clickable(role = Role.Button, onClick = onClick))
}

/** The website's viewing card: what the buyer pays now, the instalment, what is left, and the unit's facts. */
@Composable
internal fun ViewingUnitCard(unit: UnitListing, onOpenUnit: () -> Unit) {
    val colors = DealTheme.colors
    val fee = BUYER_FEE_PERCENT.toString()
    val instalment = if (unit.installments.frequency.isNotBlank()) {
        "${money(unit.installments.value)} · ${frequencyLabel(unit.installments.frequency)}"
    } else {
        money(unit.monthlyInstallment)
    }
    val rows = buildList {
        add(stringResource(R.string.thanks_cash_now) to money(unit.cashRequired))
        add(stringResource(R.string.thanks_fee_row, fee) to money(unit.buyerFee))
        add(stringResource(R.string.thanks_installment) to instalment)
        add(stringResource(R.string.thanks_left_to_developer) to money(unit.price.remaining))
        if (unit.terms.overdueFinesAmount > 0) {
            add(stringResource(R.string.thanks_arrears) to money(unit.terms.overdueFinesAmount))
        }
    }

    Column(Modifier.thanksCard()) {
        UnitHeader(unit)
        HorizontalDivider(thickness = DealSize.border, color = colors.line)
        Column(
            Modifier.padding(DealSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            rows.forEach { (label, value) -> BreakdownRow(label, value) }
            HorizontalDivider(thickness = DealSize.border, color = colors.line)
            BreakdownRow(
                label = stringResource(R.string.thanks_total_now),
                value = money(unit.cashRequired + unit.buyerFee),
                total = true
            )
        }
        UnitFacts(
            unit,
            Modifier.padding(start = DealSpacing.lg, end = DealSpacing.lg, bottom = DealSpacing.xl)
        )
        HorizontalDivider(thickness = DealSize.border, color = colors.line)
        Text(
            stringResource(R.string.thanks_open_unit),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = colors.brand,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onOpenUnit)
                .padding(vertical = DealSpacing.md)
        )
    }
}

@Composable
private fun BreakdownRow(label: String, value: String, total: Boolean = false) {
    val colors = DealTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (total) FontWeight.Bold else FontWeight.Normal,
            color = if (total) colors.ink else colors.muted,
            modifier = Modifier.weight(1f)
        )
        Text(
            value,
            style = with(MaterialTheme.typography) { if (total) titleLarge else bodyMedium },
            fontWeight = if (total) FontWeight.Bold else FontWeight.SemiBold,
            color = colors.ink,
            textAlign = TextAlign.End
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UnitFacts(unit: UnitListing, modifier: Modifier = Modifier) {
    val language = appLanguage()
    val specs = unit.specs
    val area = formatNumber(specs.areaM2.roundToLong())
    val beds = formatNumber(specs.bedrooms)
    val baths = formatNumber(specs.bathrooms)
    val floor = specs.floor.get(language)
    val facts = listOfNotNull(
        unit.type.get(language),
        stringResource(R.string.unit_card_area, area),
        if (specs.bedrooms > 0) stringResource(R.string.unit_card_beds, beds) else null,
        if (specs.bathrooms > 0) stringResource(R.string.unit_detail_baths, baths) else null,
        if (floor.isNotBlank()) stringResource(R.string.thanks_floor, floor) else null,
        specs.finishing.get(language),
        unit.delivery.status.get(language)
    ).filter { it.isNotBlank() }
    FlowRow(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        facts.forEach { fact ->
            val colors = DealTheme.colors
            Text(
                fact,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSoft,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.paper)
                    .border(BorderStroke(DealSize.border, colors.line), CircleShape)
                    .padding(horizontal = DealSpacing.md, vertical = DealSpacing.xxs)
            )
        }
    }
}

/** The numbered steps, joined by a thin line; the first step is filled in brand colour. */
@Composable
internal fun ThanksSteps(steps: List<ThanksStepItem>) {
    val colors = DealTheme.colors
    val fee = BUYER_FEE_PERCENT.toString()
    Column {
        steps.forEachIndexed { index, step ->
            val first = index == 0
            val last = index == steps.lastIndex
            Row(
                Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .size(StepIconSize)
                            .clip(CircleShape)
                            .background(if (first) colors.brand else colors.surface)
                            .border(
                                BorderStroke(
                                    DealSize.border,
                                    if (first) colors.brand else colors.line
                                ),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            step.icon,
                            contentDescription = null,
                            tint = if (first) colors.onBrand else colors.ink,
                            modifier = Modifier.size(DealSize.iconMedium)
                        )
                    }
                    if (!last) {
                        Box(
                            Modifier
                                .width(DealSize.border)
                                .weight(1f)
                                .background(colors.lineStrong)
                        )
                    }
                }
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(top = DealSpacing.xs, bottom = if (last) 0.dp else DealSpacing.xl)
                ) {
                    Text(
                        stringResource(step.titleRes),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.ink
                    )
                    Text(
                        if (step.feeInDesc) {
                            stringResource(step.descRes, fee)
                        } else {
                            stringResource(step.descRes)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.muted,
                        modifier = Modifier.padding(top = DealSpacing.xxs)
                    )
                }
            }
        }
    }
}

/** "You might also like": up to three similar units, scrolling sideways. */
@Composable
internal fun ThanksSuggestions(units: List<UnitListing>, onOpenUnit: (String) -> Unit) {
    if (units.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)) {
        Text(
            stringResource(R.string.thanks_suggestions),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = DealTheme.colors.ink,
            modifier = Modifier.padding(horizontal = DealSpacing.pageHorizontal)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = DealSpacing.pageHorizontal),
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)
        ) {
            items(units, key = { it.id }) { unit ->
                UnitCard(
                    unit = unit,
                    onClick = { onOpenUnit(unit.id) },
                    modifier = Modifier.width(SuggestionCardWidth)
                )
            }
        }
    }
}
