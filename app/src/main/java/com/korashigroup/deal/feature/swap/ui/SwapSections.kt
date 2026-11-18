package com.korashigroup.deal.feature.swap.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealButton
import com.korashigroup.deal.core.designsystem.component.DealTextField
import com.korashigroup.deal.core.designsystem.component.ErrorState
import com.korashigroup.deal.core.designsystem.component.LoadingIndicator
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.Region
import com.korashigroup.deal.core.ui.AmountTransformation
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.ui.compactAmount
import com.korashigroup.deal.core.ui.messageRes
import com.korashigroup.deal.core.ui.unit.UnitCard
import com.korashigroup.deal.core.ui.unit.previewUnit
import com.korashigroup.deal.core.util.formatNumber
import com.korashigroup.deal.feature.swap.domain.MyUnit
import com.korashigroup.deal.feature.swap.domain.SwapMatch
import com.korashigroup.deal.feature.swap.domain.SwapTypeFilter
import com.korashigroup.deal.feature.swap.domain.filtersByMonthly
import kotlin.math.abs

/** Width of a card in the sideways list, as on Home; the next card peeks in at the edge. */
private val SwapCardWidth = 300.dp

private val LoadingHeight = 240.dp

// Cards in the page column keep the page margins; cards in the unit list do not.
private val PageCard = Modifier.padding(horizontal = DealSpacing.pageHorizontal)

// The website's placeholders for the four amounts.
private const val EXAMPLE_PAID = 1_500_000L
private const val EXAMPLE_MONTHLY = 55_000L
private const val EXAMPLE_PRICE = 4_000_000L
private const val EXAMPLE_ARREARS = 80_000L

/** "Only here" pill, big title and the explanation. */
@Composable
internal fun SwapIntro() {
    val colors = DealTheme.colors
    Column(
        Modifier.padding(horizontal = DealSpacing.pageHorizontal),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        Row(
            Modifier
                .clip(RoundedCornerShape(DealRadius.pill))
                .background(colors.brandSoft)
                .padding(horizontal = DealSize.chipHorizontalPadding, vertical = DealSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
        ) {
            Icon(
                DealIcons.Repeat,
                contentDescription = null,
                tint = colors.ink,
                modifier = Modifier.size(DealSize.iconSmall)
            )
            Text(
                stringResource(R.string.swap_badge),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
        }
        Text(
            stringResource(R.string.swap_title),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            color = colors.ink
        )
        Text(
            stringResource(R.string.swap_subtitle),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Normal,
            color = colors.inkSoft
        )
    }
}

/** Three swap steps matching the website: vertical cards with navy number circle, bold title and muted text. */
@Composable
internal fun SwapSteps() {
    Column(
        Modifier.padding(horizontal = DealSpacing.pageHorizontal),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        SwapStepCard(
            number = 1,
            title = stringResource(R.string.swap_step1_title),
            text = stringResource(R.string.swap_step1_text)
        )
        SwapStepCard(
            number = 2,
            title = stringResource(R.string.swap_step2_title),
            text = stringResource(R.string.swap_step2_text)
        )
        SwapStepCard(
            number = 3,
            title = stringResource(R.string.swap_step3_title),
            text = stringResource(R.string.swap_step3_text)
        )
    }
}

@Composable
private fun SwapStepCard(number: Int, title: String, text: String, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.card)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
            .padding(DealSpacing.lg),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(colors.brand),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.onBrand,
                textAlign = TextAlign.Center
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted
            )
        }
    }
}

/** Combined "Your unit" and "What do you want instead?" form card matching the website. */
@Composable
internal fun SwapFormCard(state: SwapState, onIntent: (SwapIntent) -> Unit) {
    val colors = DealTheme.colors
    val language = appLanguage()
    val mine = state.mine
    val wish = state.wish
    val anyAreaText = stringResource(R.string.swap_any_area)
    val anyHomeText = stringResource(R.string.swap_any_home)
    val anyTypeText = stringResource(R.string.swap_any_type)

    WhiteCard(PageCard, padding = DealSpacing.xl, spacing = DealSpacing.lg) {
        // Section: Your unit
        CardTitle(stringResource(R.string.swap_your_unit))
        AmountField(
            label = stringResource(R.string.swap_paid),
            value = mine.paid,
            example = EXAMPLE_PAID,
            hint = stringResource(R.string.swap_paid_hint),
            onChange = { onIntent(SwapIntent.PaidChanged(it)) }
        )
        AmountField(
            label = stringResource(R.string.swap_monthly),
            value = mine.monthly,
            example = EXAMPLE_MONTHLY,
            hint = stringResource(R.string.swap_monthly_hint),
            onChange = { onIntent(SwapIntent.MonthlyChanged(it)) }
        )
        AmountField(
            label = stringResource(R.string.swap_price),
            value = mine.price,
            example = EXAMPLE_PRICE,
            hint = stringResource(R.string.swap_price_hint),
            onChange = { onIntent(SwapIntent.PriceChanged(it)) }
        )
        ToggleCard(
            title = stringResource(R.string.swap_arrears_title),
            text = stringResource(R.string.swap_arrears_text),
            on = mine.hasArrears,
            onToggle = { onIntent(SwapIntent.ArrearsToggled(it)) },
            soft = colors.dangerSoft,
            strong = colors.danger
        ) {
            AmountField(
                label = stringResource(R.string.swap_arrears_amount),
                value = mine.arrears,
                example = EXAMPLE_ARREARS,
                onChange = { onIntent(SwapIntent.ArrearsChanged(it)) }
            )
        }

        HorizontalDivider(
            color = colors.line,
            modifier = Modifier.padding(vertical = DealSpacing.xs)
        )

        // Section: What do you want instead?
        CardTitle(stringResource(R.string.swap_want_title))
        ToggleCard(
            title = stringResource(R.string.swap_lower_monthly),
            text = stringResource(
                if (mine.monthly > 0) {
                    R.string.swap_lower_monthly_sorted
                } else {
                    R.string.swap_lower_monthly_enter
                }
            ),
            on = wish.lowerMonthly,
            onToggle = { onIntent(SwapIntent.LowerMonthlyToggled(it)) },
            soft = colors.brandSoft,
            strong = colors.brand
        )
        SwapPicker(
            label = stringResource(R.string.swap_area_label),
            value = state.regions.firstOrNull { it.id == wish.regionId }?.let {
                if (language == "ar") it.name.ar else it.name.en
            } ?: anyAreaText,
            items = listOf<Region?>(null) + state.regions,
            itemLabel = { region ->
                if (region == null) {
                    anyAreaText
                } else if (language == "ar") {
                    region.name.ar
                } else {
                    region.name.en
                }
            },
            onSelect = { region ->
                onIntent(SwapIntent.RegionPicked(region?.id))
            }
        )
        val typeOptions: List<SwapTypeFilter> = listOf(
            SwapTypeFilter.AnyHome,
            SwapTypeFilter.AnyType
        ) + state.types.map { SwapTypeFilter.Type(it.ar) }
        SwapPicker(
            label = stringResource(R.string.swap_type_label),
            value = when (val t = wish.type) {
                SwapTypeFilter.AnyHome -> anyHomeText

                SwapTypeFilter.AnyType -> anyTypeText

                is SwapTypeFilter.Type -> {
                    state.types.firstOrNull { it.ar == t.ar }?.let {
                        if (language == "ar") it.ar else it.en
                    } ?: t.ar
                }
            },
            items = typeOptions,
            itemLabel = { filter ->
                when (filter) {
                    SwapTypeFilter.AnyHome -> anyHomeText

                    SwapTypeFilter.AnyType -> anyTypeText

                    is SwapTypeFilter.Type -> {
                        state.types.firstOrNull { it.ar == filter.ar }?.let {
                            if (language == "ar") it.ar else it.en
                        } ?: filter.ar
                    }
                }
            },
            onSelect = { filter ->
                onIntent(SwapIntent.TypePicked(filter))
            }
        )
    }
}

/** The count line and the matching units sideways, or loading, error or "nothing matches". */
@Composable
internal fun SwapUnits(state: SwapState, onIntent: (SwapIntent) -> Unit) {
    val error = state.error
    when {
        error != null -> ErrorState(
            message = stringResource(error.messageRes()),
            onRetry = { onIntent(SwapIntent.Retry) },
            modifier = Modifier.height(LoadingHeight)
        )

        state.isLoading -> LoadingIndicator(Modifier.height(LoadingHeight))

        else -> Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)) {
            CountLine(state)
            if (state.matches.isEmpty()) {
                NothingMatches(onWhatsApp = { onIntent(SwapIntent.WhatsAppClicked) })
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = DealSpacing.pageHorizontal),
                    horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
                ) {
                    items(state.matches, key = { it.unit.id }) { match ->
                        SwapUnit(
                            match = match,
                            saved = match.unit.id in state.savedIds,
                            isCompared = match.unit.id in state.compareIds,
                            onIntent = onIntent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CountLine(state: SwapState) {
    val colors = DealTheme.colors
    val lower = stringResource(R.string.swap_units_lower)
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = colors.ink)) {
                append(formatNumber(state.matches.size))
            }
            append(" ")
            append(stringResource(R.string.swap_units_label))
            if (state.wish.filtersByMonthly(state.mine)) {
                withStyle(SpanStyle(color = colors.muted)) { append(" · $lower") }
            }
        },
        style = MaterialTheme.typography.bodyLarge,
        color = colors.inkSoft,
        modifier = Modifier.padding(horizontal = DealSpacing.pageHorizontal)
    )
}

/** The unit card and, under it, what the owner wants and what the swap means for the user. */
@Composable
private fun SwapUnit(
    match: SwapMatch,
    saved: Boolean,
    isCompared: Boolean,
    onIntent: (SwapIntent) -> Unit
) {
    val unit = match.unit
    Column(
        Modifier.width(SwapCardWidth),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        UnitCard(
            unit = unit,
            onClick = { onIntent(SwapIntent.UnitClicked(unit.id)) },
            onFavouriteClick = { onIntent(SwapIntent.FavouriteClicked(unit.id)) },
            saved = saved,
            onCompareClick = { onIntent(SwapIntent.CompareClicked(unit.id)) },
            isCompared = isCompared,
            // As on the website's swap cards: no seller-discount chip, and the price shown is what was paid.
            showDiscount = false
        )
        SwapFacts(
            wants = unit.terms.swapTarget.get(appLanguage()),
            match = match,
            onRequest = { onIntent(SwapIntent.RequestClicked(unit.id)) }
        )
    }
}

@Composable
private fun SwapFacts(wants: String, match: SwapMatch, onRequest: () -> Unit) {
    val colors = DealTheme.colors
    val label = stringResource(R.string.swap_owner_wants)
    WhiteCard(padding = DealSpacing.lg, spacing = DealSpacing.sm) {
        if (wants.isNotBlank()) {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(label) }
                    append(" ")
                    append(wants)
                },
                style = MaterialTheme.typography.bodyLarge,
                color = colors.ink
            )
        }
        match.difference?.let { difference ->
            FactLine(
                icon = DealIcons.ArrowLeftRight,
                text = when {
                    difference > 0 -> stringResource(
                        R.string.swap_you_pay,
                        compactAmount(difference)
                    )

                    difference < 0 -> stringResource(
                        R.string.swap_you_get,
                        compactAmount(-difference)
                    )

                    else -> stringResource(R.string.swap_even)
                },
                color = colors.ink
            )
        }
        match.monthlyChange?.let { change ->
            // As on the website: anything not lower counts as a rise.
            val drops = change < 0
            FactLine(
                icon = DealIcons.TrendingDown,
                text = stringResource(
                    if (drops) R.string.swap_monthly_drops else R.string.swap_monthly_rises,
                    compactAmount(abs(change))
                ),
                color = if (drops) colors.ink else colors.danger,
                flipIcon = !drops
            )
        }
        DealButton(
            text = stringResource(R.string.swap_request),
            onClick = onRequest,
            leadingIcon = DealIcons.ArrowLeftRight,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun FactLine(icon: ImageVector, text: String, color: Color, flipIcon: Boolean = false) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier
                .size(DealSize.iconSmall)
                .graphicsLayer { if (flipIcon) scaleY = -1f }
        )
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun NothingMatches(onWhatsApp: () -> Unit) {
    val colors = DealTheme.colors
    WhiteCard(PageCard, padding = DealSpacing.xxl) {
        Text(
            stringResource(R.string.swap_empty_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            stringResource(R.string.swap_empty_text),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        DealButton(
            text = stringResource(R.string.swap_whatsapp),
            onClick = onWhatsApp,
            leadingIcon = DealIcons.MessageCircle,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun CardTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = DealTheme.colors.ink
    )
}

/** An EGP amount: digits only, shown with commas, the currency at the end and the website's example while empty. */
@Composable
private fun AmountField(
    label: String,
    value: Long,
    example: Long,
    onChange: (String) -> Unit,
    hint: String? = null
) {
    val colors = DealTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
        Text(
            label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.ink
        )
        DealTextField(
            value = if (value > 0) value.toString() else "",
            onValueChange = onChange,
            placeholder = stringResource(R.string.sell_example, formatNumber(example)),
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done,
            suffix = stringResource(R.string.currency_egp),
            visualTransformation = AmountTransformation
        )
        if (hint != null) {
            Text(hint, style = MaterialTheme.typography.bodyMedium, color = colors.muted)
        }
    }
}

/** A bordered card with a title, a line of help and a switch; on, it tints and shows [content] under the text. */
@Composable
private fun ToggleCard(
    title: String,
    text: String,
    on: Boolean,
    onToggle: (Boolean) -> Unit,
    soft: Color,
    strong: Color,
    content: (@Composable () -> Unit)? = null
) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.card)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (on) soft else colors.surface)
            .border(
                BorderStroke(
                    DealSize.border,
                    if (on) strong.copy(alpha = 0.2f) else colors.line
                ),
                shape
            )
            .padding(DealSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        Row(
            Modifier.toggleable(value = on, role = Role.Switch, onValueChange = onToggle),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.ink
                )
                Text(
                    text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Switch(
                checked = on,
                onCheckedChange = null,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = colors.onBrand,
                    checkedTrackColor = strong,
                    checkedBorderColor = strong,
                    uncheckedThumbColor = colors.onBrand,
                    uncheckedTrackColor = colors.fieldBorder,
                    uncheckedBorderColor = colors.fieldBorder
                )
            )
        }
        if (on && content != null) content()
    }
}

@Composable
private fun <T> SwapPicker(
    label: String,
    value: String,
    items: List<T>,
    itemLabel: @Composable (T) -> String,
    onSelect: (T) -> Unit
) {
    val colors = DealTheme.colors
    var expanded by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
        Text(
            label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.ink
        )
        Box {
            Row(
                Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = DealSize.fieldHeight)
                    .clip(MaterialTheme.shapes.medium)
                    .background(colors.field)
                    .border(
                        BorderStroke(DealSize.border, colors.fieldBorder),
                        MaterialTheme.shapes.medium
                    )
                    .clickable(role = Role.DropdownList) { expanded = true }
                    .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
            ) {
                Text(
                    value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Normal,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    DealIcons.ChevronDown,
                    contentDescription = null,
                    tint = colors.inkSoft,
                    modifier = Modifier.size(DealSize.iconMedium)
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = colors.surface,
                modifier = Modifier.heightIn(max = 280.dp)
            ) {
                items.forEach { item ->
                    val text = itemLabel(item)
                    DropdownMenuItem(
                        text = {
                            Text(
                                text,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = if (text ==
                                    value
                                ) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Normal
                                },
                                color = if (text == value) colors.brand else colors.ink
                            )
                        },
                        onClick = {
                            expanded = false
                            onSelect(item)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun WhiteCard(
    modifier: Modifier = Modifier,
    padding: Dp = DealSpacing.xl,
    spacing: Dp = DealSpacing.lg,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xxxl)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
            .padding(padding),
        verticalArrangement = Arrangement.spacedBy(spacing),
        content = content
    )
}

@DealPreviews
@Composable
private fun SwapFactsPreview() {
    DealPreviewSurface {
        Box(Modifier.width(SwapCardWidth)) {
            SwapFacts(
                "شقة في التجمع 150-200 متر",
                SwapMatch(
                    previewUnit,
                    250_000,
                    -12_000
                ),
                onRequest = {
                }
            )
        }
    }
}
