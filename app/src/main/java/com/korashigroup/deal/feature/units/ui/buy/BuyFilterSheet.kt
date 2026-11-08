package com.korashigroup.deal.feature.units.ui.buy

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
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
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
import com.korashigroup.deal.core.model.LocalizedText
import com.korashigroup.deal.core.model.Region
import com.korashigroup.deal.core.model.UnitFilters
import com.korashigroup.deal.core.ui.BudgetSlider
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.util.formatNumber

internal const val FILTER_SHEET_TAG = "filter_sheet"

/** Buy's filter sheet (iOS app): sections that fold, and a fixed footer with Clear all and "Show N units". */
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
    Column(modifier.fillMaxWidth().testTag(FILTER_SHEET_TAG)) {
        SheetHeader(onClose = { onIntent(BuyIntent.SheetDismissed) })
        HorizontalDivider(color = DealTheme.colors.line)
        Column(
            Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = DealSpacing.xxl)
        ) {
            BudgetSection(sheet, onIntent)
            SectionDivider()
            ChipSection(
                title = stringResource(R.string.filters_area),
                items = options.regions,
                label = { it.name.get(appLanguage()) },
                isSelected = { it.id in sheet.filters.regionIds },
                onToggle = { onIntent(BuyIntent.SheetRegionToggled(it.id)) }
            )
            SectionDivider()
            // Sub-area names exist in Arabic only (lookups), so the iOS app shows them in Arabic in both languages.
            ChipSection(
                title = stringResource(R.string.filters_location),
                items = options.subAreas,
                label = { it },
                isSelected = { it in sheet.filters.subAreas },
                onToggle = { onIntent(BuyIntent.SheetSubAreaToggled(it)) }
            )
            SectionDivider()
            ChipSection(
                title = stringResource(R.string.filters_category),
                items = options.categories,
                label = { it.name.get(appLanguage()) },
                isSelected = { it.name.ar in sheet.filters.categories },
                onToggle = { onIntent(BuyIntent.SheetCategoryToggled(it.name.ar)) }
            )
            SectionDivider()
            ChipSection(
                title = stringResource(R.string.filters_type),
                items = options.typesFor(sheet.filters.categories),
                label = { it.get(appLanguage()) },
                isSelected = { it.ar in sheet.filters.types },
                onToggle = { onIntent(BuyIntent.SheetTypeToggled(it.ar)) },
                initiallyExpanded = false
            )
            SectionDivider()
            MoreFilters(sheet, options, onIntent)
        }
        HorizontalDivider(color = DealTheme.colors.line)
        SheetFooter(
            matchCount = sheet.matchCount,
            onClear = { onIntent(BuyIntent.SheetCleared) },
            onApply = { onIntent(BuyIntent.SheetApplied) }
        )
    }
}

@Composable
private fun SheetHeader(onClose: () -> Unit) {
    val colors = DealTheme.colors
    Row(
        Modifier.fillMaxWidth().padding(horizontal = DealSpacing.xxl, vertical = DealSpacing.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            stringResource(R.string.filters_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = colors.ink,
            modifier = Modifier.weight(1f)
        )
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

@Composable
private fun SectionDivider() = HorizontalDivider(color = DealTheme.colors.line)

/** A section title with a chevron; tapping it folds the section, as in the iOS sheet. */
@Composable
private fun FoldingSection(
    title: String,
    initiallyExpanded: Boolean = true,
    leadingIcon: ImageVector? = null,
    titleColor: Color = DealTheme.colors.ink,
    content: @Composable () -> Unit
) {
    var expanded by rememberSaveable(title) { mutableStateOf(initiallyExpanded) }
    Column(Modifier.fillMaxWidth()) {
        SectionTitle(title, expanded, leadingIcon, titleColor, onClick = { expanded = !expanded })
        if (expanded) {
            Box(Modifier.padding(bottom = DealSpacing.xxl)) { content() }
        }
    }
}

@Composable
private fun SectionTitle(
    title: String,
    expanded: Boolean,
    leadingIcon: ImageVector?,
    color: Color,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = DealSpacing.xl),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        if (leadingIcon != null) {
            Icon(
                leadingIcon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(DealSize.iconLarge)
            )
        }
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = color,
            modifier = Modifier.weight(1f)
        )
        Icon(
            if (expanded) DealIcons.ChevronUp else DealIcons.ChevronDown,
            contentDescription = null,
            tint = DealTheme.colors.inkSoft,
            modifier = Modifier.size(DealSize.iconLarge)
        )
    }
}

@Composable
private fun BudgetSection(sheet: FilterSheet, onIntent: (BuyIntent) -> Unit) {
    val colors = DealTheme.colors
    FoldingSection(stringResource(R.string.filters_budget)) {
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xl)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(DealRadius.xxl))
                    .background(colors.sandSoft)
                    .padding(horizontal = DealSpacing.xl, vertical = DealSpacing.md),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.filters_budget_toggle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.ink,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = sheet.budgetOn,
                    onCheckedChange = { onIntent(BuyIntent.SheetBudgetToggled(it)) },
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = colors.brand,
                        uncheckedTrackColor = colors.line,
                        uncheckedThumbColor = colors.surface,
                        uncheckedBorderColor = colors.line
                    )
                )
            }
            // Off, the sliders stay visible but greyed out, and keep their values for when it is switched on.
            BudgetSlider(
                icon = DealIcons.ClipboardList,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> ChipSection(
    title: String,
    items: List<T>,
    label: @Composable (T) -> String,
    isSelected: (T) -> Boolean,
    onToggle: (T) -> Unit,
    initiallyExpanded: Boolean = true
) {
    FoldingSection(title, initiallyExpanded) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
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

/** "More filters" folds open to "Fewer filters" and the Developer list (the only extra filter in the iOS app). */
@Composable
private fun MoreFilters(sheet: FilterSheet, options: FilterOptions, onIntent: (BuyIntent) -> Unit) {
    val colors = DealTheme.colors
    val hasActiveDeveloper =
        sheet.filters.developers.isNotEmpty() || sheet.developerQuery.isNotBlank()
    var expanded by rememberSaveable(hasActiveDeveloper) { mutableStateOf(hasActiveDeveloper) }
    SectionTitle(
        title = stringResource(if (expanded) R.string.filters_fewer else R.string.filters_more),
        expanded = expanded,
        leadingIcon = DealIcons.SlidersHorizontal,
        color = colors.brand,
        onClick = { expanded = !expanded }
    )
    if (expanded) {
        SectionDivider()
        FoldingSection(stringResource(R.string.filters_developer), initiallyExpanded = true) {
            Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)) {
                DealTextField(
                    value = sheet.developerQuery,
                    onValueChange = { onIntent(BuyIntent.SheetDeveloperQueryChanged(it)) },
                    placeholder = stringResource(R.string.filters_developer_search),
                    leadingIcon = DealIcons.Search,
                    modifier = Modifier.fillMaxWidth()
                )
                val matching = options.developersMatching(sheet.developerQuery)
                if (matching.isEmpty() && sheet.developerQuery.isNotBlank()) {
                    Text(
                        stringResource(R.string.filters_developer_not_found),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSoft,
                        modifier = Modifier.padding(vertical = DealSpacing.sm)
                    )
                } else {
                    matching.forEach { developer ->
                        DeveloperRow(
                            name = developer,
                            selected = developer in sheet.filters.developers,
                            onClick = { onIntent(BuyIntent.SheetDeveloperToggled(developer)) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DeveloperRow(name: String, selected: Boolean, onClick: () -> Unit) {
    val colors = DealTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(vertical = DealSpacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
            colors = RadioButtonDefaults.colors(
                selectedColor = colors.brand,
                unselectedColor = colors.lineStrong
            )
        )
        Text(name, style = MaterialTheme.typography.bodyLarge, color = colors.ink)
    }
}

@Composable
private fun SheetFooter(matchCount: Int, onClear: () -> Unit, onApply: () -> Unit) {
    val colors = DealTheme.colors
    Row(
        Modifier.fillMaxWidth().padding(horizontal = DealSpacing.xl, vertical = DealSpacing.lg),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        TextButton(onClick = onClear) {
            Text(
                stringResource(R.string.buy_clear_all),
                style = MaterialTheme.typography.titleMedium,
                color = colors.brand
            )
        }
        Button(
            onClick = onApply,
            shape = RoundedCornerShape(DealRadius.xl),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.brand,
                contentColor = colors.onBrand
            ),
            modifier = Modifier.weight(1f).height(DealSize.buttonHeight)
        ) {
            Text(
                stringResource(R.string.filters_show, formatNumber(matchCount)),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@DealPreviews
@Composable
private fun FilterSheetPreview() {
    DealPreviewSurface {
        FilterSheetContent(
            sheet = FilterSheet(
                filters = UnitFilters(regionIds = listOf(1), types = listOf("شقة")),
                budgetOn = false,
                budget = Budget.Default,
                matchCount = 18
            ),
            options = FilterOptions(
                regions = listOf(
                    Region(1, LocalizedText("القاهرة", "Cairo")),
                    Region(2, LocalizedText("الجيزة", "Giza"))
                ),
                subAreas = listOf("الشيخ زايد", "القاهرة الجديدة"),
                categories = listOf(
                    Category(
                        LocalizedText("سكني", "Residential"),
                        listOf(LocalizedText("شقة", "Apartment"))
                    )
                ),
                developers = listOf("سوديك (SODIC)")
            ),
            onIntent = {}
        )
    }
}
