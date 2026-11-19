package com.korashigroup.deal.feature.sell.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealTextField
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.Category
import com.korashigroup.deal.core.model.LocalizedText
import com.korashigroup.deal.core.model.Region
import com.korashigroup.deal.core.ui.appLanguage
import java.time.YearMonth

private const val DISABLED_ALPHA = 0.6f

/**
 * Step 2, "The unit" (iOS IMG_1086–1100): area, location and the optional neighbourhood, developer and compound,
 * activity and unit type, then whether the unit is delivered (and if not, when).
 */
@Composable
internal fun UnitStep(state: SellState, onIntent: (SellIntent) -> Unit) {
    val language = appLanguage()
    val unit = state.unit
    val options = state.options
    Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xl)) {
        MenuPicker(
            label = stringResource(R.string.sell_area),
            value = unit.region?.name?.get(language),
            placeholder = stringResource(
                if (options.lookupsFailed) R.string.sell_area_failed else R.string.sell_area_choose
            ),
            items = options.regions,
            itemLabel = { it.name.get(language) },
            onOpen = { onIntent(SellIntent.AreaMenuOpened) },
            onSelect = { onIntent(SellIntent.AreaSelected(it)) }
        )
        MenuPicker(
            label = stringResource(R.string.sell_location),
            value = unit.subArea?.name?.get(language),
            placeholder = stringResource(
                if (unit.region ==
                    null
                ) {
                    R.string.sell_location_area_first
                } else {
                    R.string.sell_location_choose
                }
            ),
            enabled = unit.region != null,
            items = options.subAreas,
            itemLabel = { it.name.get(language) },
            onSelect = { onIntent(SellIntent.LocationSelected(it)) }
        )
        if (unit.developerTyped) {
            TypedNameField(
                label = stringResource(R.string.sell_developer),
                value = unit.developer?.name?.ar.orEmpty(),
                onValueChange = { onIntent(SellIntent.DeveloperTyped(it)) },
                onBackToList = { onIntent(SellIntent.DeveloperListChosen) }
            )
        } else {
            PickerField(
                label = stringResource(R.string.sell_developer),
                value = unit.developer?.name?.get(language),
                placeholder = stringResource(R.string.sell_developer_choose),
                onClick = { onIntent(SellIntent.SheetOpened(SellSheet.Developer)) }
            )
        }
        CompoundField(unit, language, onIntent)
        MenuPicker(
            label = stringResource(R.string.sell_activity),
            value = unit.category?.name?.get(language),
            placeholder = stringResource(R.string.sell_activity_choose),
            items = options.categories,
            itemLabel = { it.name.get(language) },
            onSelect = { onIntent(SellIntent.ActivitySelected(it)) }
        )
        MenuPicker(
            label = stringResource(R.string.sell_unit_type),
            value = unit.type?.get(language),
            placeholder = stringResource(
                if (unit.category == null) {
                    R.string.sell_unit_type_activity_first
                } else {
                    R.string.sell_unit_type_choose
                }
            ),
            enabled = unit.category != null,
            items = unit.category?.types.orEmpty(),
            itemLabel = { it.get(language) },
            onSelect = { onIntent(SellIntent.UnitTypeSelected(it)) }
        )
        MenuPicker(
            label = stringResource(R.string.sell_delivery_label),
            value = unit.deliveryStatus?.let { status ->
                sellDeliveryOptions.firstOrNull { it.ar == status }?.label(language)
            },
            placeholder = stringResource(R.string.sell_delivery_choose),
            items = sellDeliveryOptions,
            itemLabel = { it.label(language) },
            onSelect = { onIntent(SellIntent.DeliverySelected(it)) },
            isError = SellMissing.Delivery in state.missing
        )
    }
}

@Composable
private fun CompoundField(unit: SellUnitAnswers, language: String, onIntent: (SellIntent) -> Unit) {
    if (unit.compoundTyped) {
        TypedNameField(
            label = stringResource(R.string.sell_compound),
            value = unit.compound?.ar.orEmpty(),
            onValueChange = { onIntent(SellIntent.CompoundTyped(it)) },
            onBackToList = { onIntent(SellIntent.CompoundListChosen) }
        )
        return
    }
    PickerField(
        label = stringResource(R.string.sell_compound),
        value = unit.compound?.get(language),
        placeholder = stringResource(
            if (unit.developer == null) {
                R.string.sell_compound_developer_first
            } else {
                R.string.sell_compound_choose
            }
        ),
        enabled = unit.developer != null,
        onClick = { onIntent(SellIntent.SheetOpened(SellSheet.Compound)) }
    )
}

/**
 * The website's free-text mode after "مش موجود؟ اكتب الاسم": the name as on the contract, with an X beside it that
 * goes back to the list.
 */
@Composable
private fun TypedNameField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    onBackToList: () -> Unit
) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xl)
    Column {
        RequiredLabel(label)
        Row(
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DealTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = stringResource(R.string.sell_type_name_placeholder),
                modifier = Modifier.weight(1f)
            )
            Box(
                Modifier
                    .size(DealSize.fieldHeight)
                    .clip(shape)
                    .background(colors.surface)
                    .border(BorderStroke(DealSize.border, colors.line), shape)
                    .clickable(
                        role = Role.Button,
                        onClickLabel = stringResource(R.string.sell_back_to_list),
                        onClick = onBackToList
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    DealIcons.Close,
                    contentDescription = stringResource(R.string.sell_back_to_list),
                    tint = colors.inkSoft,
                    modifier = Modifier.size(DealSize.iconMedium)
                )
            }
        }
    }
}

/** A field-looking button with the label above and a down chevron, like the iOS pickers. */
@Composable
internal fun PickerField(
    label: String,
    value: String?,
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    required: Boolean = true,
    enabled: Boolean = true,
    isError: Boolean = false,
    menu: @Composable () -> Unit = {}
) {
    val colors = DealTheme.colors
    Column(modifier) {
        if (required) {
            RequiredLabel(label)
        } else {
            Text(
                label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.ink,
                modifier = Modifier.padding(bottom = DealSpacing.sm)
            )
        }
        Box {
            Row(
                Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = DealSize.fieldHeight)
                    .alpha(if (enabled) 1f else DISABLED_ALPHA)
                    .clip(MaterialTheme.shapes.medium)
                    .background(colors.field)
                    .border(
                        BorderStroke(
                            DealSize.border,
                            if (isError) colors.danger else colors.fieldBorder
                        ),
                        MaterialTheme.shapes.medium
                    )
                    .clickable(enabled = enabled, role = Role.DropdownList, onClick = onClick)
                    .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
            ) {
                Text(
                    value ?: placeholder,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (value != null) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (value != null) colors.ink else colors.muted,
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
            menu()
        }
    }
}

/** A [PickerField] whose short list drops down under it, as the iOS menus for area, location, activity and type. */
@Composable
internal fun <T> MenuPicker(
    label: String,
    value: String?,
    placeholder: String,
    items: List<T>,
    itemLabel: (T) -> String,
    onSelect: (T) -> Unit,
    enabled: Boolean = true,
    isError: Boolean = false,
    onOpen: () -> Unit = {}
) {
    var expanded by remember { mutableStateOf(false) }
    PickerField(
        label = label,
        value = value,
        placeholder = placeholder,
        enabled = enabled,
        isError = isError,
        onClick = {
            onOpen()
            if (items.isNotEmpty()) expanded = true
        }
    ) {
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = DealTheme.colors.surface
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = {
                        Text(
                            itemLabel(item),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Normal,
                            color = DealTheme.colors.ink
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

/** "Already received / handed over?" with Yes / No cards and the note or date button under them. */
@Composable
private fun DeliveredCard(delivered: Boolean?, date: YearMonth?, onIntent: (SellIntent) -> Unit) {
    val colors = DealTheme.colors
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxl))
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xxl))
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        Column {
            RequiredLabel(stringResource(R.string.sell_delivered_title))
            Text(
                stringResource(R.string.sell_delivered_text),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            ChoiceCard(
                icon = DealIcons.CircleCheck,
                text = stringResource(R.string.sell_delivered_yes),
                selected = delivered == true,
                onClick = { onIntent(SellIntent.DeliveredSelected(true)) },
                modifier = Modifier.weight(1f)
            )
            ChoiceCard(
                icon = DealIcons.Calendar,
                text = stringResource(R.string.sell_delivered_no),
                selected = delivered == false,
                onClick = { onIntent(SellIntent.DeliveredSelected(false)) },
                modifier = Modifier.weight(1f)
            )
        }
        when (delivered) {
            true -> NoteRow(
                icon = DealIcons.CircleCheck,
                text = stringResource(R.string.sell_delivered_note),
                background = colors.successSoft,
                content = colors.success
            )

            false -> NoteRow(
                icon = DealIcons.Calendar,
                text = if (date == null) {
                    stringResource(R.string.sell_delivery_pick)
                } else {
                    stringResource(R.string.sell_delivery_picked, monthYear(date))
                },
                background = colors.accentSoft,
                content = colors.accent,
                onClick = { onIntent(SellIntent.SheetOpened(SellSheet.DeliveryDate)) }
            )

            null -> Unit
        }
    }
}

@Composable
private fun ChoiceCard(
    icon: ImageVector,
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val content = if (selected) colors.onBrand else colors.ink
    Row(
        modifier
            .clip(RoundedCornerShape(DealRadius.xxl))
            .background(if (selected) colors.brand else colors.paper)
            .border(
                BorderStroke(DealSize.border, if (selected) colors.brand else colors.line),
                RoundedCornerShape(DealRadius.xxl)
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(DealSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(DealSize.iconMedium)
        )
        Text(
            text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = content,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun NoteRow(
    icon: ImageVector,
    text: String,
    background: Color,
    content: Color,
    onClick: (() -> Unit)? = null
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xl))
            .background(background)
            .then(
                if (onClick !=
                    null
                ) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(DealSpacing.lg),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(DealSize.iconMedium)
        )
        Text(
            text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (onClick != null) FontWeight.SemiBold else FontWeight.Normal,
            color = content,
            modifier = Modifier.weight(1f)
        )
    }
}

/** "June 2027": month names from resources so both languages keep Latin digits. */
@Composable
internal fun monthYear(date: YearMonth): String = stringResource(
    R.string.sell_date_value,
    stringArrayResource(R.array.sell_months)[date.monthValue - 1],
    date.year.toString()
)

@DealPreviews
@Composable
private fun UnitStepPreview() {
    val cairo = Region(1, LocalizedText("قاهرة", "Cairo"))
    val residential = Category(
        LocalizedText("سكني", "Residential"),
        listOf(LocalizedText("شقة", "Apartment"))
    )
    DealPreviewSurface {
        UnitStep(
            SellState(
                step = SellStep.Unit,
                unit = SellUnitAnswers(
                    region = cairo,
                    category = residential,
                    delivered = false,
                    deliveryDate = YearMonth.of(2027, 6)
                ),
                options = SellOptions(regions = listOf(cairo), categories = listOf(residential))
            ),
            onIntent = {}
        )
    }
}
