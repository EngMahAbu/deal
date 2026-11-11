package com.korashigroup.deal.feature.units.ui.buy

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealFilterChip
import com.korashigroup.deal.core.designsystem.component.DealTextField
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.Budget
import com.korashigroup.deal.core.model.Category
import com.korashigroup.deal.core.model.DeliveryChoices
import com.korashigroup.deal.core.model.LocalizedText
import com.korashigroup.deal.core.model.Region
import com.korashigroup.deal.core.model.SubArea
import com.korashigroup.deal.core.model.UnitFilters
import com.korashigroup.deal.core.model.UnitView
import com.korashigroup.deal.core.ui.BudgetSlider
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.util.formatNumber
import kotlin.math.roundToLong

internal const val FILTER_SHEET_TAG = "filter_sheet"

/**
 * Buy's filter sheet, laid out as the website's filter panel: one list of folding sections, each title showing how
 * many of its choices are on, Clear all in the header and "Show N units" at the bottom.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuyFilterSheet(sheet: FilterSheet, options: FilterOptions, onIntent: (BuyIntent) -> Unit) {
    ModalBottomSheet(
        onDismissRequest = { onIntent(BuyIntent.SheetDismissed) },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DealTheme.colors.surface,
        dragHandle = null
    ) {
        FilterSheetContent(sheet, options, onIntent)
    }
}

@Composable
fun FilterSheetContent(
    sheet: FilterSheet,
    options: FilterOptions,
    onIntent: (BuyIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val filters = sheet.filters
    Column(modifier.fillMaxWidth().testTag(FILTER_SHEET_TAG)) {
        SheetHeader(
            hasFilters = sheet.hasFilters,
            onClear = { onIntent(BuyIntent.SheetCleared) },
            onClose = { onIntent(BuyIntent.SheetDismissed) }
        )
        HorizontalDivider(color = DealTheme.colors.line)
        Column(
            Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = DealSpacing.xxl)
        ) {
            BudgetSection(sheet, onIntent)
            ChipSection(
                title = stringResource(R.string.filters_area),
                items = options.regions,
                label = { it.name.get(appLanguage()) },
                isSelected = { it.id in filters.regionIds },
                onToggle = { onIntent(BuyIntent.SheetRegionToggled(it.id)) },
                initiallyOpen = true
            )
            val locations = options.locationsFor(filters.regionIds)
            if (locations.isNotEmpty()) {
                LocationSection(sheet, locations, options.subAreaCounts, onIntent)
            }
            ChipSection(
                title = stringResource(R.string.filters_category),
                items = options.categories,
                label = { it.name.get(appLanguage()) },
                isSelected = { it.name.ar in filters.categories },
                onToggle = { onIntent(BuyIntent.SheetCategoryToggled(it.name.ar)) },
                initiallyOpen = true
            )
            ChipSection(
                title = stringResource(R.string.filters_type),
                items = options.typesFor(filters.categories),
                label = { it.get(appLanguage()) },
                isSelected = { it.ar in filters.types },
                onToggle = { onIntent(BuyIntent.SheetTypeToggled(it.ar)) },
                initiallyOpen = filters.categories.isNotEmpty()
            )
            DeveloperSection(sheet, options, onIntent)
            BedroomsSection(filters.bedrooms, onIntent)
            SizeSection(filters, onIntent)
            ChipSection(
                title = stringResource(R.string.filters_delivery),
                items = DeliveryChoices,
                label = { deliveryChoiceLabel(it) },
                isSelected = { it in filters.delivery },
                onToggle = { onIntent(BuyIntent.SheetDeliveryToggled(it)) }
            )
            ChipSection(
                title = stringResource(R.string.filters_view),
                items = UnitView.entries,
                label = { viewLabel(it) },
                isSelected = { it.key in filters.views },
                onToggle = { onIntent(BuyIntent.SheetViewToggled(it.key)) }
            )
            ChipSection(
                title = stringResource(R.string.filters_finishing),
                items = options.finishings,
                label = { it.get(appLanguage()) },
                isSelected = { it.ar in filters.finishing },
                onToggle = { onIntent(BuyIntent.SheetFinishingToggled(it.ar)) }
            )
            ChipSection(
                title = stringResource(R.string.filters_frequency),
                items = options.frequencies,
                label = { frequencyChoiceLabel(it) },
                isSelected = { it in filters.frequency },
                onToggle = { onIntent(BuyIntent.SheetFrequencyToggled(it)) }
            )
            ExtrasSection(filters, onIntent)
        }
        HorizontalDivider(color = DealTheme.colors.line)
        SheetFooter(matchCount = sheet.matchCount, onApply = { onIntent(BuyIntent.SheetApplied) })
    }
}

@Composable
private fun SheetHeader(hasFilters: Boolean, onClear: () -> Unit, onClose: () -> Unit) {
    val colors = DealTheme.colors
    Row(
        Modifier.fillMaxWidth().padding(horizontal = DealSpacing.xxl, vertical = DealSpacing.lg),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        Text(
            stringResource(R.string.filters_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = colors.ink,
            modifier = Modifier.weight(1f)
        )
        if (hasFilters) {
            TextButton(onClick = onClear) {
                Text(
                    stringResource(R.string.buy_clear_all),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.brand
                )
            }
        }
        Box(
            Modifier
                .size(DealSize.headerButton)
                .clip(CircleShape)
                .background(colors.sandSoft)
                .clickable(role = Role.Button, onClick = onClose),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                DealIcons.Close,
                contentDescription = stringResource(R.string.filters_close),
                tint = colors.ink,
                modifier = Modifier.size(DealSize.iconLarge)
            )
        }
    }
}

/**
 * A website section: a bold title with a count of the choices that are on, and a chevron that folds it. It opens
 * at first when [initiallyOpen] or when something in it is on; a line separates it from the next section.
 */
@Composable
private fun FilterSection(
    title: String,
    activeCount: Int,
    initiallyOpen: Boolean = false,
    content: @Composable () -> Unit
) {
    val colors = DealTheme.colors
    var open by rememberSaveable(title) { mutableStateOf(initiallyOpen || activeCount > 0) }
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = { open = !open })
                .padding(vertical = DealSpacing.xl),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
            if (activeCount > 0) CountBadge(activeCount)
            Box(Modifier.weight(1f))
            Icon(
                if (open) DealIcons.ChevronUp else DealIcons.ChevronDown,
                contentDescription = null,
                tint = colors.muted,
                modifier = Modifier.size(DealSize.iconMedium)
            )
        }
        if (open) {
            Box(Modifier.padding(bottom = DealSpacing.xl)) { content() }
        }
        HorizontalDivider(color = colors.line)
    }
}

@Composable
private fun CountBadge(count: Int) {
    val colors = DealTheme.colors
    Box(
        Modifier
            .defaultMinSize(minWidth = DealSize.iconMedium, minHeight = DealSize.iconMedium)
            .clip(CircleShape)
            .background(colors.brand)
            .padding(horizontal = DealSpacing.xs),
        contentAlignment = Alignment.Center
    ) {
        Text(
            formatNumber(count),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = colors.onBrand
        )
    }
}

@Composable
private fun BudgetSection(sheet: FilterSheet, onIntent: (BuyIntent) -> Unit) {
    val colors = DealTheme.colors
    FilterSection(
        stringResource(R.string.filters_budget),
        activeCount = if (sheet.budgetOn) 1 else 0,
        initiallyOpen = true
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xl)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(DealRadius.xl))
                    .background(colors.sandSoft)
                    .padding(horizontal = DealSpacing.xl, vertical = DealSpacing.md),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.filters_budget_toggle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.inkSoft,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = sheet.budgetOn,
                    onCheckedChange = { onIntent(BuyIntent.SheetBudgetToggled(it)) },
                    colors = dealSwitchColors()
                )
            }
            // Off, the sliders stay visible but greyed out, and keep their values for when it is switched on.
            BudgetSlider(
                icon = DealIcons.Wallet,
                label = stringResource(R.string.filters_cash),
                value = sheet.budget.cash,
                range = Budget.CashRange,
                step = Budget.CASH_STEP,
                onChange = { onIntent(BuyIntent.SheetCashChanged(it)) },
                enabled = sheet.budgetOn
            )
            BudgetSlider(
                icon = DealIcons.CalendarClock,
                label = stringResource(R.string.filters_monthly),
                value = sheet.budget.monthly,
                range = Budget.MonthlyRange,
                step = Budget.MONTHLY_STEP,
                onChange = { onIntent(BuyIntent.SheetMonthlyChanged(it)) },
                enabled = sheet.budgetOn
            )
        }
    }
}

/** Chips that toggle; a section's count is how many of [items] are picked. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> ChipSection(
    title: String,
    items: List<T>,
    label: @Composable (T) -> String,
    isSelected: (T) -> Boolean,
    onToggle: (T) -> Unit,
    initiallyOpen: Boolean = false
) {
    FilterSection(title, activeCount = items.count(isSelected), initiallyOpen = initiallyOpen) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
        ) {
            items.forEach { item ->
                DealFilterChip(
                    label = label(item),
                    selected = isSelected(item),
                    onSelectedChange = { onToggle(item) }
                )
            }
        }
    }
}

/**
 * The website's Location: sub-areas of the picked regions with their unit counts, most first. Past ten it adds a
 * search field and shows the first ten (plus any picked) until "Show all".
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LocationSection(
    sheet: FilterSheet,
    locations: List<SubArea>,
    counts: Map<Int, Int>,
    onIntent: (BuyIntent) -> Unit
) {
    val colors = DealTheme.colors
    val picked = sheet.filters.subAreaIds
    var showAll by rememberSaveable { mutableStateOf(false) }
    val query = sheet.locationQuery.trim()
    FilterSection(
        stringResource(R.string.filters_location),
        activeCount = locations.count { it.id in picked },
        initiallyOpen = true
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            if (locations.size > LOCATIONS_SHOWN) {
                DealTextField(
                    value = sheet.locationQuery,
                    onValueChange = { onIntent(BuyIntent.SheetLocationQueryChanged(it)) },
                    placeholder = stringResource(R.string.filters_search_short),
                    leadingIcon = DealIcons.Search,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            val matching = if (query.isEmpty()) {
                locations
            } else {
                locations.filter {
                    it.name.ar.contains(query, ignoreCase = true) ||
                        it.name.en.contains(query, ignoreCase = true)
                }
            }
            val shown = if (query.isNotEmpty() || showAll) {
                matching
            } else {
                matching.filterIndexed { index, it -> index < LOCATIONS_SHOWN || it.id in picked }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
            ) {
                shown.forEach { subArea ->
                    DealFilterChip(
                        label = subArea.name.get(appLanguage()),
                        selected = subArea.id in picked,
                        onSelectedChange = { onIntent(BuyIntent.SheetSubAreaToggled(subArea.id)) },
                        count = counts[subArea.id]?.takeIf { it > 0 }
                    )
                }
            }
            when {
                query.isNotEmpty() && matching.isEmpty() -> Text(
                    stringResource(R.string.filters_no_matches),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted
                )

                query.isEmpty() && matching.size > shown.size -> Text(
                    stringResource(R.string.filters_show_all, formatNumber(matching.size)),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.brand,
                    modifier = Modifier.clickable(role = Role.Button) { showAll = true }
                )
            }
        }
    }
}

/** The website's Developer list: tick rows with unit counts, several at a time, searchable past six. */
@Composable
private fun DeveloperSection(
    sheet: FilterSheet,
    options: FilterOptions,
    onIntent: (BuyIntent) -> Unit
) {
    val colors = DealTheme.colors
    val picked = sheet.filters.developers
    FilterSection(stringResource(R.string.filters_developer), activeCount = picked.size) {
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            if (options.developers.size > DEVELOPERS_BEFORE_SEARCH) {
                DealTextField(
                    value = sheet.developerQuery,
                    onValueChange = { onIntent(BuyIntent.SheetDeveloperQueryChanged(it)) },
                    placeholder = stringResource(R.string.filters_developer_search),
                    leadingIcon = DealIcons.Search,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            val matching = options.developersMatching(sheet.developerQuery)
            if (matching.isEmpty() && sheet.developerQuery.isNotBlank()) {
                Text(
                    stringResource(R.string.filters_developer_not_found),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted
                )
            } else {
                // The list scrolls inside the sheet past a few rows, as on the website.
                Column(
                    Modifier.heightIn(
                        max = DeveloperListMaxHeight
                    ).verticalScroll(rememberScrollState())
                ) {
                    matching.forEach { developer ->
                        DeveloperRow(
                            option = developer,
                            selected = developer.name.ar in picked,
                            onClick = {
                                onIntent(BuyIntent.SheetDeveloperToggled(developer.name.ar))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DeveloperRow(option: DeveloperOption, selected: Boolean, onClick: () -> Unit) {
    val colors = DealTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xl))
            .clickable(role = Role.Checkbox, onClick = onClick)
            .padding(horizontal = DealSpacing.xs, vertical = DealSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Box(
            Modifier
                .size(DealSize.iconMedium)
                .clip(CircleShape)
                .background(if (selected) colors.brand else colors.surface)
                .border(
                    BorderStroke(
                        DealSize.border * 2,
                        if (selected) colors.brand else colors.lineStrong
                    ),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(
                    DealIcons.Check,
                    contentDescription = null,
                    tint = colors.onBrand,
                    modifier = Modifier.size(DealSize.iconSmall)
                )
            }
        }
        Text(
            option.name.get(appLanguage()),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.ink,
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )
        Text(
            formatNumber(option.count),
            style = MaterialTheme.typography.labelSmall,
            color = colors.muted
        )
    }
}

/** "Any", 1 to 4 and "5+" as equal boxes in one row, as on the website. */
@Composable
private fun BedroomsSection(bedrooms: Int?, onIntent: (BuyIntent) -> Unit) {
    val colors = DealTheme.colors
    FilterSection(
        stringResource(R.string.filters_bedrooms),
        activeCount = if (bedrooms !=
            null
        ) {
            1
        } else {
            0
        }
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)) {
            BedroomChoices.forEach { count ->
                val selected = bedrooms == count
                Surface(
                    onClick = { onIntent(BuyIntent.SheetBedroomsPicked(count)) },
                    shape = RoundedCornerShape(DealRadius.xl),
                    color = if (selected) colors.brand else colors.surface,
                    contentColor = if (selected) colors.onBrand else colors.inkSoft,
                    border = BorderStroke(
                        DealSize.border,
                        if (selected) colors.brand else colors.line
                    ),
                    modifier = Modifier.weight(1f).height(DealSize.chipHeight)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            when (count) {
                                null -> stringResource(R.string.filters_any)
                                BEDROOMS_OR_MORE -> "$BEDROOMS_OR_MORE+"
                                else -> formatNumber(count)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SizeSection(filters: UnitFilters, onIntent: (BuyIntent) -> Unit) {
    FilterSection(
        stringResource(R.string.filters_size),
        activeCount = if (filters.areaMin != null || filters.areaMax != null) 1 else 0
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
            SizeField(
                R.string.filters_size_from,
                filters.areaMin,
                { onIntent(BuyIntent.SheetAreaMinChanged(it)) },
                Modifier.weight(1f)
            )
            SizeField(
                R.string.filters_size_to,
                filters.areaMax,
                { onIntent(BuyIntent.SheetAreaMaxChanged(it)) },
                Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SizeField(
    @StringRes label: Int,
    value: Double?,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)) {
        Text(
            stringResource(label),
            style = MaterialTheme.typography.labelSmall,
            color = DealTheme.colors.muted
        )
        DealTextField(
            value = value.asSizeText(),
            onValueChange = onChange,
            placeholder = "—",
            keyboardType = KeyboardType.Number,
            ltrInput = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// Plain digits while typing; grouping commas would move the cursor.
private fun Double?.asSizeText(): String = this?.roundToLong()?.toString().orEmpty()

@Composable
private fun ExtrasSection(filters: UnitFilters, onIntent: (BuyIntent) -> Unit) {
    val extras = listOf(
        Triple(FilterExtra.DISCOUNTED, R.string.filters_extra_discounted, filters.discounted),
        Triple(FilterExtra.SWAPPABLE, R.string.filters_extra_swappable, filters.swappable),
        Triple(FilterExtra.NO_TRANSFER_FEE, R.string.filters_extra_no_fee, filters.noTransferFee),
        Triple(FilterExtra.NO_PENALTIES, R.string.filters_extra_no_penalties, filters.noPenalties)
    )
    FilterSection(
        stringResource(R.string.filters_extras),
        activeCount = extras.count {
            it.third
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)) {
            extras.forEach { (extra, label, checked) ->
                ExtraRow(label, checked) { onIntent(BuyIntent.SheetExtraToggled(extra)) }
            }
        }
    }
}

@Composable
private fun ExtraRow(@StringRes label: Int, checked: Boolean, onToggle: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        Text(
            stringResource(label),
            style = MaterialTheme.typography.bodyMedium,
            color = DealTheme.colors.ink,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = { onToggle() }, colors = dealSwitchColors())
    }
}

@Composable
private fun dealSwitchColors() = with(DealTheme.colors) {
    SwitchDefaults.colors(
        checkedTrackColor = brand,
        uncheckedTrackColor = line,
        uncheckedThumbColor = surface,
        uncheckedBorderColor = line
    )
}

@Composable
private fun SheetFooter(matchCount: Int, onApply: () -> Unit) {
    val colors = DealTheme.colors
    Button(
        onClick = onApply,
        shape = RoundedCornerShape(DealRadius.xl),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.brand,
            contentColor = colors.onBrand
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = DealSpacing.xl, vertical = DealSpacing.lg)
            .height(DealSize.buttonHeight)
    ) {
        Text(
            stringResource(R.string.filters_show, formatNumber(matchCount)),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

private const val BEDROOMS_OR_MORE = 5

/** "Any", 1 to 4, and "5+", as on the website. */
private val BedroomChoices: List<Int?> = listOf(null, 1, 2, 3, 4, BEDROOMS_OR_MORE)

// The website's thresholds: a search field past ten locations or six developers.
private const val LOCATIONS_SHOWN = 10
private const val DEVELOPERS_BEFORE_SEARCH = 6

// The website caps the developer list at 240px (Tailwind max-h-60) and scrolls the rest.
private val DeveloperListMaxHeight = 240.dp

@DealPreviews
@Composable
private fun FilterSheetPreview() {
    DealPreviewSurface {
        FilterSheetContent(
            sheet = FilterSheet(
                filters = UnitFilters(regionIds = listOf(1), subAreaIds = listOf(4), bedrooms = 3),
                budgetOn = false,
                budget = Budget.Default,
                matchCount = 18
            ),
            options = FilterOptions(
                regions = listOf(
                    Region(1, LocalizedText("القاهرة", "Cairo")),
                    Region(2, LocalizedText("الجيزة", "Giza"))
                ),
                categories = listOf(
                    Category(
                        LocalizedText("سكني", "Residential"),
                        listOf(LocalizedText("شقة", "Apartment"))
                    )
                ),
                developers = listOf(DeveloperOption(LocalizedText("سوديك (SODIC)", "SODIC"), 8)),
                subAreasByRegion = mapOf(
                    1 to listOf(
                        SubArea(1, LocalizedText("القاهرة الجديدة", "New Cairo"), 34),
                        SubArea(
                            4,
                            LocalizedText("العاصمة الإدارية الجديدة", "New Administrative Capital"),
                            16
                        )
                    )
                ),
                subAreaCounts = mapOf(1 to 21, 4 to 14)
            ),
            onIntent = {}
        )
    }
}
