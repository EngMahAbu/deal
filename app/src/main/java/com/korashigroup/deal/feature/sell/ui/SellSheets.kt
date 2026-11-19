package com.korashigroup.deal.feature.sell.ui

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealButton
import com.korashigroup.deal.core.designsystem.component.DealButtonVariant
import com.korashigroup.deal.core.designsystem.component.DealTextField
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.feature.sell.domain.sellDevelopers
import java.time.Year
import java.time.YearMonth

// Years offered for handover: this year and the next six, as on iOS (2026–2032).
private const val DELIVERY_YEARS = 7
private const val MONTH_COLUMNS = 3
private const val QUARTER_MONTHS = 3
private const val NO_SELECTION = 0

/** The sheet the unit step has open, if any. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SellSheetHost(state: SellState, onIntent: (SellIntent) -> Unit) {
    val sheet = state.sheet ?: return
    val language = appLanguage()
    val dismiss = { onIntent(SellIntent.SheetDismissed) }
    ModalBottomSheet(
        onDismissRequest = dismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DealTheme.colors.surface,
        dragHandle = null
    ) {
        when (sheet) {
            SellSheet.Neighbourhood -> SearchListSheet(
                title = stringResource(R.string.sell_neighbourhood_choose),
                items = state.options.districts,
                label = { it.name.get(language) },
                // The other language too, so a street can be found by either name.
                searchText = { "${it.name.ar} ${it.name.en}" },
                onSelect = { onIntent(SellIntent.NeighbourhoodSelected(it)) },
                onClose = dismiss,
                leadingRow = stringResource(R.string.sell_neighbourhood_none) to {
                    onIntent(SellIntent.NeighbourhoodSelected(null))
                }
            )

            SellSheet.Developer -> SearchListSheet(
                title = stringResource(R.string.sell_developer_choose),
                items = state.options.developers.ifEmpty { sellDevelopers },
                label = { it.name.get(language) },
                searchText = { "${it.name.ar} ${it.name.en} ${it.matches.joinToString(" ")}" },
                onSelect = { onIntent(SellIntent.DeveloperSelected(it)) },
                onClose = dismiss,
                onTypeName = { onIntent(SellIntent.DeveloperTypingChosen) }
            )

            SellSheet.Compound -> SearchListSheet(
                title = stringResource(R.string.sell_compound_choose),
                items = state.options.compounds.ifEmpty {
                    state.unit.developer?.compounds.orEmpty()
                },
                label = { it.get(language) },
                searchText = { "${it.ar} ${it.en}" },
                onSelect = { onIntent(SellIntent.CompoundSelected(it)) },
                onClose = dismiss,
                onTypeName = { onIntent(SellIntent.CompoundTypingChosen) }
            )

            SellSheet.DeliveryDate -> DeliveryDateSheet(
                initial = state.unit.deliveryDate,
                onConfirm = { onIntent(SellIntent.DeliveryDateConfirmed(it)) },
                onCancel = dismiss
            )
        }
    }
}

/** iOS list sheet: Close and a title, a search field, then one row per item with hairlines between. */
@Composable
private fun <T> SearchListSheet(
    title: String,
    items: List<T>,
    label: (T) -> String,
    searchText: (T) -> String,
    onSelect: (T) -> Unit,
    onClose: () -> Unit,
    leadingRow: Pair<String, () -> Unit>? = null,
    /** Shows the website's orange "مش موجود؟ اكتب الاسم" button at the end of the list. */
    onTypeName: (() -> Unit)? = null
) {
    val colors = DealTheme.colors
    var query by rememberSaveable { mutableStateOf("") }
    val needle = query.trim().lowercase()
    val shown = if (needle.isEmpty()) {
        items
    } else {
        items.filter {
            needle in searchText(it).lowercase()
        }
    }
    Column(Modifier.fillMaxWidth()) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(colors.paper)
                .padding(DealSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
        ) {
            SheetTitleRow(title, onClose)
            DealTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = stringResource(R.string.sell_search),
                leadingIcon = DealIcons.Search
            )
        }
        LazyColumn {
            if (leadingRow != null && needle.isEmpty()) {
                item(key = "leading") {
                    SheetRow(leadingRow.first, colors.muted, leadingRow.second)
                }
            }
            items(shown) { item -> SheetRow(label(item), colors.ink) { onSelect(item) } }
            if (shown.isEmpty() && onTypeName == null) {
                item(key = "empty") {
                    SheetRow(stringResource(R.string.sell_no_matches), colors.muted, null)
                }
            }
            if (onTypeName != null) {
                item(key = "type-name") { TypeNameButton(onTypeName) }
            }
        }
    }
}

/** The website's solid orange "+ مش موجود؟ اكتب الاسم" button closing the developer and compound lists. */
@Composable
private fun TypeNameButton(onClick: () -> Unit) {
    val colors = DealTheme.colors
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(DealRadius.xl),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.accent,
            contentColor = colors.onBrand
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(DealSpacing.lg)
            .height(DealSize.fieldHeight)
    ) {
        Icon(
            DealIcons.Plus,
            contentDescription = null,
            modifier = Modifier.size(DealSize.iconMedium)
        )
        Text(
            stringResource(R.string.sell_type_name),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = DealSpacing.sm)
        )
    }
}

@Composable
private fun SheetTitleRow(title: String, onClose: () -> Unit) {
    val colors = DealTheme.colors
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        TextButton(onClick = onClose, modifier = Modifier.align(Alignment.CenterStart)) {
            Text(
                stringResource(R.string.action_close),
                style = MaterialTheme.typography.titleMedium,
                color = colors.brand
            )
        }
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = DealSpacing.giant + DealSpacing.xxl)
        )
    }
}

@Composable
private fun SheetRow(text: String, color: Color, onClick: (() -> Unit)?) {
    Column(
        Modifier
            .fillMaxWidth()
            .then(
                if (onClick !=
                    null
                ) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            )
    ) {
        Text(
            text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Normal,
            color = color,
            modifier = Modifier.padding(horizontal = DealSpacing.lg, vertical = DealSpacing.lg)
        )
        HorizontalDivider(
            color = DealTheme.colors.line,
            modifier = Modifier.padding(start = DealSpacing.lg)
        )
    }
}

/**
 * "Expected Delivery Date" (iOS IMG_1098–1099): year chips, a month grid, quarter shortcuts, the chosen date and
 * Cancel / Confirm Date. The choice stays in the sheet until confirmed.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DeliveryDateSheet(
    initial: YearMonth?,
    onConfirm: (YearMonth) -> Unit,
    onCancel: () -> Unit
) {
    val colors = DealTheme.colors
    val firstYear = Year.now().value
    var year by rememberSaveable { mutableIntStateOf(initial?.year ?: NO_SELECTION) }
    var month by rememberSaveable { mutableIntStateOf(initial?.monthValue ?: NO_SELECTION) }
    val months = stringArrayResource(R.array.sell_months)
    val shortMonths = stringArrayResource(R.array.sell_months_short)
    val picked = if (year != NO_SELECTION &&
        month != NO_SELECTION
    ) {
        YearMonth.of(year, month)
    } else {
        null
    }
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(DealSpacing.xxl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xxl)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)) {
            Icon(
                DealIcons.Calendar,
                contentDescription = null,
                tint = colors.brand,
                modifier = Modifier
                    .clip(RoundedCornerShape(DealRadius.xl))
                    .background(colors.brandSoft)
                    .padding(DealSpacing.md)
            )
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.sell_date_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.ink
                )
                Text(
                    stringResource(R.string.sell_date_text),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted
                )
            }
        }
        SectionLabel(stringResource(R.string.sell_date_year))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            (firstYear until firstYear + DELIVERY_YEARS).forEach { y ->
                DateChip(
                    top = null,
                    text = y.toString(),
                    selected = y == year,
                    shape = RoundedCornerShape(DealRadius.pill),
                    onClick = { year = y }
                )
            }
        }
        SectionLabel(stringResource(R.string.sell_date_month))
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            (1..months.size).chunked(MONTH_COLUMNS).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
                    row.forEach { m ->
                        DateChip(
                            top = m.toString(),
                            text = months[m - 1],
                            selected = m == month,
                            shape = RoundedCornerShape(DealRadius.xl),
                            onClick = { month = m },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
        Text(
            stringResource(R.string.sell_date_quarters),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.muted
        )
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            (1..4).chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
                    row.forEach { q ->
                        val lastMonth = q * QUARTER_MONTHS
                        QuarterChip(
                            text = stringResource(
                                R.string.sell_date_quarter,
                                q.toString(),
                                shortMonths[lastMonth - 1]
                            ),
                            selected = month == lastMonth,
                            onClick = { month = lastMonth },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
        SelectedDateBox(picked)
        Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            DealButton(
                text = stringResource(R.string.action_cancel),
                onClick = onCancel,
                variant = DealButtonVariant.Ghost,
                modifier = Modifier.weight(1f)
            )
            DealButton(
                text = stringResource(R.string.sell_date_confirm),
                onClick = { picked?.let(onConfirm) },
                enabled = picked != null,
                leadingIcon = DealIcons.Check,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = DealTheme.colors.ink
    )
}

@Composable
private fun DateChip(
    top: String?,
    text: String,
    selected: Boolean,
    shape: RoundedCornerShape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    Column(
        modifier
            .clip(shape)
            .background(
                if (selected) {
                    colors.brand
                } else if (top ==
                    null
                ) {
                    colors.surface
                } else {
                    colors.paper
                }
            )
            .border(
                BorderStroke(DealSize.border, if (selected) colors.brand else colors.line),
                shape
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = DealSpacing.xl, vertical = DealSpacing.md),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (top != null) {
            Text(
                top,
                style = MaterialTheme.typography.bodyMedium,
                color = if (selected) colors.onBrand else colors.muted
            )
        }
        Text(
            text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            color = if (selected) colors.onBrand else colors.ink
        )
    }
}

@Composable
private fun QuarterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.SemiBold,
        color = if (selected) colors.brand else colors.muted,
        textAlign = TextAlign.Center,
        modifier = modifier
            .clip(RoundedCornerShape(DealRadius.lg))
            .background(if (selected) colors.brandSoft else colors.paper)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.lg))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = DealSpacing.md)
    )
}

@Composable
private fun SelectedDateBox(picked: YearMonth?) {
    val colors = DealTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxl))
            .background(colors.brandSoft)
            .padding(DealSpacing.xl),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(R.string.sell_date_selected),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted
            )
            Text(
                if (picked == null) stringResource(R.string.sell_date_none) else monthYear(picked),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
        }
        if (picked != null) {
            Text(
                stringResource(R.string.sell_date_handover, picked.year.toString()),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.brand,
                modifier = Modifier
                    .clip(RoundedCornerShape(DealRadius.pill))
                    .background(colors.surface)
                    .border(
                        BorderStroke(DealSize.border, colors.line),
                        RoundedCornerShape(DealRadius.pill)
                    )
                    .padding(horizontal = DealSpacing.md, vertical = DealSpacing.xs)
            )
        }
    }
}

@DealPreviews
@Composable
private fun DeliveryDateSheetPreview() {
    DealPreviewSurface { DeliveryDateSheet(YearMonth.of(2027, 6), onConfirm = {}, onCancel = {}) }
}
