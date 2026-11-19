package com.korashigroup.deal.feature.comparisons.ui.custom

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealTextField
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.model.cashRequired
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.ui.compactAmount
import com.korashigroup.deal.core.ui.unit.previewUnit
import com.korashigroup.deal.core.util.formatNumber
import kotlin.math.roundToLong

private val ThumbnailSize = 64.dp
private val CloseButtonSize = 36.dp
private val SmallButtonHeight = 32.dp

/** The website's picker takes at most 85% of the screen height (`max-h-[85vh]`). */
private const val MAX_HEIGHT_FRACTION = 0.85f

/** The website's 11px code and region labels and its 10px "Cash now" caption. */
private val TinyText = 11.sp
private val CaptionText = 10.sp

/**
 * "Select unit to add to comparison", as the website's picker dialog (its JS `P5`): title, subtitle and a round
 * close button; search and region chips on a paper band; one card per unit with its code, region, compound, facts,
 * cash now and Add; and a footer with the count and Close.
 */
@Composable
internal fun AddUnitBottomSheet(
    state: CompareState,
    onIntent: (CompareIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val dismiss = { onIntent(CompareIntent.DismissAddSheet) }
    Dialog(
        onDismissRequest = dismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        AddUnitPicker(
            state = state,
            onIntent = onIntent,
            onClose = dismiss,
            modifier = modifier
                .padding(DealSpacing.lg)
                .fillMaxHeight(MAX_HEIGHT_FRACTION)
        )
    }
}

@Composable
private fun AddUnitPicker(
    state: CompareState,
    onIntent: (CompareIntent) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.card)
    val available = state.availableUnits
    Column(
        modifier
            .fillMaxWidth()
            .shadow(elevation = 24.dp, shape = shape)
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
    ) {
        PickerHeader(replacing = state.replacingId != null, onClose = onClose)
        HorizontalDivider(color = colors.line)
        PickerFilters(state, onIntent)
        HorizontalDivider(color = colors.line)
        if (available.isEmpty()) {
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = DealSpacing.giant),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    stringResource(R.string.compare_search_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.muted,
                    textAlign = TextAlign.Center
                )
                Text(
                    stringResource(R.string.compare_search_empty_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = DealSpacing.xxs)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(DealSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
            ) {
                items(available, key = { it.id }) { unit ->
                    PickerUnitCard(
                        unit = unit,
                        replacing = state.replacingId != null,
                        onAdd = { onIntent(CompareIntent.AddUnit(unit.id)) }
                    )
                }
            }
        }
        HorizontalDivider(color = colors.line)
        PickerFooter(count = available.size, onClose = onClose)
    }
}

@Composable
private fun PickerHeader(replacing: Boolean, onClose: () -> Unit) {
    val colors = DealTheme.colors
    Row(
        Modifier.padding(DealSpacing.xl),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(
                    if (replacing) R.string.compare_replace_title else R.string.compare_add_title
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
            Text(
                stringResource(R.string.compare_add_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSoft,
                modifier = Modifier.padding(top = DealSpacing.xxs)
            )
        }
        Box(
            Modifier
                .size(CloseButtonSize)
                .clip(CircleShape)
                .background(colors.paper)
                .clickable(role = Role.Button, onClick = onClose),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                DealIcons.Close,
                contentDescription = stringResource(R.string.action_close),
                tint = colors.inkSoft,
                modifier = Modifier.size(DealSize.iconMedium)
            )
        }
    }
}

/** Search, then the region chips: "All regions" and one per region, the picked one in navy. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PickerFilters(state: CompareState, onIntent: (CompareIntent) -> Unit) {
    val colors = DealTheme.colors
    val language = appLanguage()
    Column(
        Modifier
            .fillMaxWidth()
            .background(colors.paper.copy(alpha = 0.6f))
            .padding(DealSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        DealTextField(
            value = state.searchQuery,
            onValueChange = { onIntent(CompareIntent.SearchQueryChanged(it)) },
            placeholder = stringResource(R.string.compare_search_placeholder),
            leadingIcon = DealIcons.Search,
            modifier = Modifier.fillMaxWidth()
        )
        FlowRow(
            modifier = Modifier
                .heightIn(max = 80.dp)
                .verticalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
        ) {
            RegionChip(
                label = stringResource(R.string.compare_all_regions),
                selected = state.selectedRegion == null,
                onClick = { onIntent(CompareIntent.RegionSelected(null)) }
            )
            state.regions.forEach { region ->
                RegionChip(
                    label = region.get(language),
                    selected = state.selectedRegion == region.ar,
                    onClick = { onIntent(CompareIntent.RegionSelected(region.ar)) }
                )
            }
        }
    }
}

@Composable
private fun RegionChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.lg)
    Text(
        label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = if (selected) colors.onBrand else colors.ink,
        modifier = Modifier
            .clip(shape)
            .background(if (selected) colors.brand else colors.surface)
            .then(
                if (selected) {
                    Modifier
                } else {
                    Modifier.border(
                        BorderStroke(DealSize.border, colors.line),
                        shape
                    )
                }
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = DealSpacing.md, vertical = DealSpacing.xxs)
    )
}

/** Photo; code and region pill; compound; area · type · developer; then cash now and Add on the end side. */
@Composable
private fun PickerUnitCard(unit: UnitListing, replacing: Boolean, onAdd: () -> Unit) {
    val colors = DealTheme.colors
    val language = appLanguage()
    val shape = RoundedCornerShape(DealRadius.xxl)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
            .padding(DealSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        AsyncImage(
            model = unit.images.firstOrNull(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(ThumbnailSize)
                .clip(RoundedCornerShape(DealRadius.xl))
                .border(
                    BorderStroke(DealSize.border, colors.line),
                    RoundedCornerShape(DealRadius.xl)
                )
                .background(colors.paper)
        )
        Column(Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
            ) {
                val code = unit.verification.code?.takeIf { it.isNotBlank() } ?: unit.publicCode
                Text(
                    code,
                    fontSize = TinyText,
                    fontWeight = FontWeight.Bold,
                    color = colors.muted,
                    maxLines = 1
                )
                val region = unit.place.region.get(language)
                if (region.isNotBlank()) {
                    Text(
                        region,
                        fontSize = TinyText,
                        fontWeight = FontWeight.Bold,
                        color = colors.brand,
                        maxLines = 1,
                        modifier = Modifier
                            .clip(RoundedCornerShape(DealRadius.md))
                            .background(colors.brandSoft)
                            .padding(horizontal = DealSpacing.sm, vertical = 2.dp)
                    )
                }
            }
            Text(
                unit.compound.get(language),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )
            Text(
                listOf(
                    stringResource(
                        R.string.unit_card_area,
                        formatNumber(unit.specs.areaM2.roundToLong())
                    ),
                    unit.type.get(language),
                    unit.developer.get(language)
                ).filter { it.isNotBlank() }.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSoft,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
        ) {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    stringResource(R.string.comparisons_money, compactAmount(unit.cashRequired)),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.brand,
                    maxLines = 1
                )
                Text(
                    stringResource(R.string.compare_cash_now_short),
                    fontSize = CaptionText,
                    color = colors.muted
                )
            }
            SmallButton(
                text = stringResource(
                    if (replacing) R.string.compare_replace_short else R.string.compare_add_short
                ),
                onClick = onAdd,
                container = colors.brand,
                icon = DealIcons.Plus
            )
        }
    }
}

@Composable
private fun PickerFooter(count: Int, onClose: () -> Unit) {
    val colors = DealTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .background(colors.paper)
            .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            stringResource(R.string.compare_available_count, formatNumber(count)),
            style = MaterialTheme.typography.bodySmall,
            color = colors.muted
        )
        SmallButton(
            text = stringResource(R.string.action_close),
            onClick = onClose,
            container = colors.accent
        )
    }
}

/** The website's small `btn-primary` / `btn-ghost` (`min-h-8 px-3 text-xs`): 32dp tall, 12dp corners, white text. */
@Composable
private fun SmallButton(
    text: String,
    onClick: () -> Unit,
    container: Color,
    icon: ImageVector? = null
) {
    val colors = DealTheme.colors
    Row(
        Modifier
            .heightIn(min = SmallButtonHeight)
            .clip(RoundedCornerShape(DealRadius.xl))
            .background(container)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = DealSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.xxs)
    ) {
        icon?.let {
            Icon(
                it,
                contentDescription = null,
                tint = colors.onBrand,
                modifier = Modifier.size(DealSize.iconSmall)
            )
        }
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = colors.onBrand
        )
    }
}

@DealPreviews
@Composable
private fun AddUnitPickerPreview() {
    DealPreviewSurface {
        AddUnitPicker(
            state = CompareState(
                isLoading = false,
                allUnits = listOf(previewUnit, previewUnit.copy(id = "2"))
            ),
            onIntent = {},
            onClose = {}
        )
    }
}
