package com.korashigroup.deal.feature.home.ui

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealSelectField
import com.korashigroup.deal.core.designsystem.component.DealTextField
import com.korashigroup.deal.core.designsystem.component.ErrorState
import com.korashigroup.deal.core.designsystem.component.LoadingIndicator
import com.korashigroup.deal.core.designsystem.component.SelectOption
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.Budget
import com.korashigroup.deal.core.ui.BudgetSlider
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.ui.compactAmount
import com.korashigroup.deal.core.ui.messageRes
import com.korashigroup.deal.core.ui.unit.UnitCard
import com.korashigroup.deal.core.util.formatNumber
import com.korashigroup.deal.feature.home.domain.FilterChoices
import com.korashigroup.deal.feature.home.domain.RegionDeals

// Sizes from the iOS screenshots, used only in this file.
private val RegionPhotoSize = 120.dp
private val OfferCardWidth = 300.dp

/** Region photos the website uses, by the region's Arabic name (its JS `Yw`). Others show a plain tile. */
private val regionPhotos = mapOf(
    "قاهرة" to "1572252009286-268acec5ca0a",
    "جيزة" to "1600520611035-84157ad4084d",
    "إسكندرية" to "1633624646814-3a61ed3e2847",
    "دلتا" to "1500382017468-9049fed747ef",
    "الصعيد" to "1738829235767-83963c09647c",
    "مدن القناة" to "1635851801927-44c4d1c555af",
    "الساحل الشمالي" to "1507525428034-b723cf961d3e",
    "العين السخنة" to "1519046904884-53103b34b206",
    "البحر الأحمر" to "1722264219947-725d4e20ef23",
    "جنوب سيناء" to "1661270288617-f3168c7a18be"
).mapValues { (_, id) ->
    "https://images.unsplash.com/photo-$id?auto=format&fit=crop&w=320&h=320&q=70"
}

/** White card under the hero: text search, area, activity, cash and monthly sliders, Search, quick chips, promise strip. */
@Composable
internal fun QuickSearchCard(
    state: BuyHomeState,
    onIntent: (HomeIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val language = appLanguage()
    val search = state.quickSearch
    Column(
        modifier
            .fillMaxWidth()
            .padding(DealSpacing.lg)
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xxxl))
    ) {
        Column(
            Modifier.padding(DealSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            DealTextField(
                value = search.query,
                onValueChange = { onIntent(HomeIntent.QueryChanged(it)) },
                placeholder = stringResource(R.string.home_search_placeholder),
                leadingIcon = DealIcons.Search
            )
            QuickSearchSelects(state, onIntent)
            // The website's two sliders, starting at the default budget; only a moved one limits the search.
            BudgetSlider(
                icon = DealIcons.Wallet,
                label = stringResource(R.string.home_budget_cash),
                value = search.cash ?: Budget.Default.cash,
                range = Budget.CashRange,
                step = Budget.CASH_STEP,
                onChange = { onIntent(HomeIntent.QuickCashChanged(it)) }
            )
            BudgetSlider(
                icon = DealIcons.CalendarClock,
                label = stringResource(R.string.home_budget_monthly),
                value = search.monthly ?: Budget.Default.monthly,
                range = Budget.MonthlyRange,
                step = Budget.MONTHLY_STEP,
                onChange = { onIntent(HomeIntent.QuickMonthlyChanged(it)) }
            )
            Button(
                onClick = { onIntent(HomeIntent.SearchClicked) },
                shape = RoundedCornerShape(DealRadius.xxl),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.brand,
                    contentColor = colors.onBrand
                ),
                modifier = Modifier.fillMaxWidth().height(DealSize.buttonHeight)
            ) {
                Icon(
                    DealIcons.Search,
                    contentDescription = null,
                    modifier = Modifier.size(DealSize.iconMedium)
                )
                Text(
                    stringResource(R.string.home_search),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = DealSpacing.sm)
                )
            }
            Text(
                stringResource(R.string.home_quick),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.ink
            )
            QuickChips(onIntent)
        }
        PromiseStrip()
    }
}

/**
 * The website's two-column grid of dropdowns: area, its sub-areas (once an area is picked), activity, and the
 * activity's unit types (once an activity is picked), flowing two per row.
 */
@Composable
private fun QuickSearchSelects(state: BuyHomeState, onIntent: (HomeIntent) -> Unit) {
    val language = appLanguage()
    val search = state.quickSearch
    val region = state.regions.firstOrNull { it.id == search.regionId }
    val allAreas = stringResource(R.string.home_all_areas)
    val regionSelect: @Composable (Modifier) -> Unit = { modifier ->
        DealSelectField(
            selectedLabel = region?.name?.get(language) ?: allAreas,
            options = listOf(SelectOption<Int?>(null, allAreas)) +
                state.regions.map { SelectOption<Int?>(it.id, it.name.get(language)) },
            onSelect = { onIntent(HomeIntent.QuickRegionPicked(it)) },
            modifier = modifier
        )
    }
    val allActivities = stringResource(R.string.home_all_activities)
    val categorySelect: @Composable (Modifier) -> Unit = { modifier ->
        DealSelectField(
            selectedLabel =
                state.categories.firstOrNull { it.name.ar == search.category }?.name?.get(language)
                    ?: allActivities,
            options = listOf(SelectOption<String?>(null, allActivities)) +
                state.categories.map { SelectOption<String?>(it.name.ar, it.name.get(language)) },
            onSelect = { onIntent(HomeIntent.QuickCategoryPicked(it)) },
            modifier = modifier
        )
    }
    val allSubAreas =
        stringResource(R.string.home_all_sub_areas, region?.name?.get(language).orEmpty())
    val subAreaSelect: (@Composable (Modifier) -> Unit)? = if (region == null) {
        null
    } else {
        { modifier ->
            DealSelectField(
                selectedLabel =
                    state.quickSubAreas.firstOrNull { it.id == search.subAreaId }
                        ?.name?.get(language) ?: allSubAreas,
                options = listOf(SelectOption<Int?>(null, allSubAreas)) +
                    state.quickSubAreas.map { area ->
                        SelectOption<Int?>(area.id, area.name.get(language))
                    },
                onSelect = { onIntent(HomeIntent.QuickSubAreaPicked(it)) },
                modifier = modifier
            )
        }
    }
    // Shown once an activity is picked, with that activity's types from the lookups, as on the website.
    val category = state.categories.firstOrNull { it.name.ar == search.category }
    // The website lowercases the English name: "All residential types".
    val categoryName = category?.name?.get(language).orEmpty()
        .let { if (language == "en") it.lowercase() else it }
    val allTypes = stringResource(R.string.home_all_types_of, categoryName)
    val typeSelect: (@Composable (Modifier) -> Unit)? = if (category == null) {
        null
    } else {
        { modifier ->
            DealSelectField(
                selectedLabel = category.types.firstOrNull { it.ar == search.type }
                    ?.get(language) ?: allTypes,
                options = listOf(SelectOption<String?>(null, allTypes)) +
                    category.types.map { SelectOption<String?>(it.ar, it.get(language)) },
                onSelect = { onIntent(HomeIntent.QuickTypePicked(it)) },
                modifier = modifier
            )
        }
    }
    listOfNotNull(regionSelect, subAreaSelect, categorySelect, typeSelect)
        .chunked(2)
        .forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
                row.forEach { select -> select(Modifier.weight(1f)) }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickChips(onIntent: (HomeIntent) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        QuickChipButton(stringResource(R.string.home_chip_top_deals), DealIcons.Flame) {
            onIntent(HomeIntent.QuickChipClicked(QuickChip.TopDeals))
        }
        QuickChipButton(stringResource(R.string.home_chip_ready_now), DealIcons.Key) {
            onIntent(HomeIntent.QuickChipClicked(QuickChip.ReadyNow))
        }
        QuickChipButton(stringResource(R.string.home_chip_low_monthly), DealIcons.Wallet) {
            onIntent(HomeIntent.QuickChipClicked(QuickChip.LowMonthly))
        }
    }
}

@Composable
private fun QuickChipButton(text: String, icon: ImageVector, onClick: () -> Unit) {
    val colors = DealTheme.colors
    Row(
        Modifier
            .clip(CircleShape)
            .background(colors.accent)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = DealSpacing.xl, vertical = DealSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = colors.onBrand,
            modifier = Modifier.size(DealSize.iconMedium)
        )
        Text(text, style = MaterialTheme.typography.titleSmall, color = colors.onBrand)
    }
}

/** "Zero seller fee · Zero overprice · Bank cheque at the developer" along the bottom of the search card. */
@Composable
private fun PromiseStrip() {
    val colors = DealTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(colors.sandSoft)
            .padding(vertical = DealSpacing.lg)
    ) {
        listOf(
            R.string.home_stat_zero to R.string.home_stat_seller_fee,
            R.string.home_stat_zero to R.string.home_stat_overprice,
            R.string.home_stat_bank_cheque to R.string.home_stat_at_developer
        ).forEachIndexed { index, (title, text) ->
            if (index > 0) VerticalDivider(color = colors.line)
            Column(
                Modifier.weight(1f).padding(horizontal = DealSpacing.xs),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    stringResource(title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.brandInk,
                    textAlign = TextAlign.Center
                )
                Text(
                    stringResource(text),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSoft,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/** "Where are the deals now?": a row of region photos with their unit count, lowest cash and biggest discount. */
@Composable
internal fun RegionsSection(
    regions: List<RegionDeals>,
    onRegionClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    Column(modifier.fillMaxWidth().padding(vertical = DealSpacing.lg)) {
        SectionTitle(
            stringResource(R.string.home_regions_title),
            stringResource(R.string.home_regions_subtitle),
            Modifier.padding(horizontal = DealSpacing.lg)
        )
        LazyRow(
            contentPadding = PaddingValues(DealSpacing.lg),
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.xl)
        ) {
            items(regions, key = {
                it.region.id
            }) { deals -> RegionItem(deals, onClick = { onRegionClick(deals.region.id) }) }
        }
        if (regions.isEmpty()) Box(Modifier.height(RegionPhotoSize).background(colors.paper))
    }
}

@Composable
private fun RegionItem(deals: RegionDeals, onClick: () -> Unit) {
    val colors = DealTheme.colors
    val language = appLanguage()
    Column(
        Modifier
            .width(RegionPhotoSize + DealSpacing.xxl)
            .clickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier = Modifier.alpha(if (deals.count > 0) 1f else 0.8f)
        ) {
            AsyncImage(
                model = regionPhotos[deals.region.name.ar],
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .padding(bottom = DealSpacing.md)
                    .size(RegionPhotoSize)
                    .clip(CircleShape)
                    .background(colors.sand)
            )
            if (deals.count > 0) {
                Text(
                    pluralStringResource(
                        R.plurals.home_region_units,
                        deals.count,
                        formatNumber(deals.count)
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBrand,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.brand)
                        .padding(horizontal = DealSpacing.md, vertical = DealSpacing.xxs)
                )
            }
        }
        Text(
            deals.region.name.get(language),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.ink,
            textAlign = TextAlign.Center
        )
        if (deals.count > 0) {
            Text(
                buildAnnotatedString {
                    append(stringResource(R.string.home_region_cash_from_prefix))
                    append(" ")
                    withStyle(SpanStyle(color = colors.brand, fontWeight = FontWeight.Bold)) {
                        append(compactAmount(deals.minCash))
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted,
                textAlign = TextAlign.Center
            )
            if (deals.maxDiscount > 0) {
                Text(
                    buildAnnotatedString {
                        append(stringResource(R.string.home_region_up_to_prefix))
                        append(" ")
                        withStyle(SpanStyle(color = colors.accent, fontWeight = FontWeight.Bold)) {
                            append(compactAmount(deals.maxDiscount))
                        }
                        val suffix = stringResource(R.string.home_region_up_to_suffix)
                        if (suffix.isNotEmpty()) {
                            append(" ")
                            append(suffix)
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Text(
                stringResource(R.string.home_region_soon),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted,
                textAlign = TextAlign.Center
            )
        }
    }
}

/** "Pick your monthly, at old prices": cash and monthly sliders, how many units fit, and Show units. */
@Composable
internal fun BudgetSection(
    state: BuyHomeState,
    onIntent: (HomeIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    Column(
        modifier
            .fillMaxWidth()
            .padding(DealSpacing.lg)
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xxxl))
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        Text(
            stringResource(R.string.home_budget_kicker),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.ink
        )
        Text(
            stringResource(R.string.home_budget_title),
            style = MaterialTheme.typography.headlineMedium,
            color = colors.brandInk
        )
        BudgetSlider(
            icon = DealIcons.Wallet,
            label = stringResource(R.string.home_budget_cash),
            value = state.budget.cash,
            range = Budget.CashRange,
            step = Budget.CASH_STEP,
            onChange = { onIntent(HomeIntent.CashChanged(it)) }
        )
        BudgetSlider(
            icon = DealIcons.CalendarClock,
            label = stringResource(R.string.home_budget_monthly),
            value = state.budget.monthly,
            range = Budget.MonthlyRange,
            step = Budget.MONTHLY_STEP,
            onChange = { onIntent(HomeIntent.MonthlyChanged(it)) }
        )
        if (state.budgetMatches > 0) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
            ) {
                Text(
                    formatNumber(state.budgetMatches),
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.ink
                )
                Text(
                    stringResource(R.string.home_budget_matches),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.ink
                )
            }
        } else if (!state.isLoading) {
            Text(
                stringResource(R.string.home_budget_none),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.inkSoft
            )
        }
        Button(
            onClick = { onIntent(HomeIntent.ShowBudgetUnitsClicked) },
            shape = RoundedCornerShape(DealRadius.xxl),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.brand,
                contentColor = colors.onBrand
            ),
            modifier = Modifier.fillMaxWidth().height(DealSize.buttonHeight)
        ) {
            Text(
                stringResource(R.string.home_budget_show),
                style = MaterialTheme.typography.titleMedium
            )
            Icon(
                DealIcons.ArrowForward,
                contentDescription = null,
                modifier = Modifier.padding(start = DealSpacing.sm).size(DealSize.iconMedium)
            )
        }
    }
}

/** "Offers you shouldn't miss": discount chip and See all link, four cascading dropdowns and a row of unit cards. */
@Composable
internal fun OffersSection(
    state: BuyHomeState,
    savedIds: Set<String>,
    compareIds: Set<String> = emptySet(),
    onIntent: (HomeIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val filter = state.offersFilter
    val offers = state.offers
    Column(
        modifier.fillMaxWidth().padding(vertical = DealSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Column(
            Modifier.padding(horizontal = DealSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            SectionTitle(
                stringResource(R.string.home_offers_title),
                stringResource(R.string.home_offers_subtitle)
            )
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    Modifier
                        .clip(CircleShape)
                        .background(colors.accentSoft)
                        .border(BorderStroke(DealSize.border, colors.accentLight), CircleShape)
                        .clickable(role = Role.Button) { onIntent(HomeIntent.DiscountedClicked) }
                        .padding(horizontal = DealSpacing.xl, vertical = DealSpacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
                ) {
                    Icon(
                        DealIcons.Flame,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(DealSize.iconMedium)
                    )
                    Text(
                        stringResource(
                            R.string.home_offers_discounted,
                            formatNumber(state.discountedCount)
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.accent
                    )
                }
                SeeAllLink(onClick = { onIntent(HomeIntent.SeeAllUnitsClicked) })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
                FilterSelect(
                    label = stringResource(R.string.home_filter_area),
                    allLabel = stringResource(
                        R.string.home_filter_all_areas,
                        formatNumber(offers.regions.allCount)
                    ),
                    choices = offers.regions,
                    selected = filter.region,
                    onSelect = { onIntent(HomeIntent.OffersRegionPicked(it)) },
                    modifier = Modifier.weight(1f)
                )
                FilterSelect(
                    label = stringResource(R.string.home_filter_location),
                    allLabel = stringResource(
                        R.string.home_filter_all,
                        formatNumber(offers.subAreas.allCount)
                    ),
                    choices = offers.subAreas,
                    selected = filter.subArea,
                    onSelect = { onIntent(HomeIntent.OffersSubAreaPicked(it)) },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
                FilterSelect(
                    label = stringResource(R.string.home_filter_activity),
                    allLabel = stringResource(
                        R.string.home_filter_all_activities,
                        formatNumber(offers.categories.allCount)
                    ),
                    choices = offers.categories,
                    selected = filter.category,
                    onSelect = { onIntent(HomeIntent.OffersCategoryPicked(it)) },
                    modifier = Modifier.weight(1f)
                )
                FilterSelect(
                    label = stringResource(R.string.home_filter_type),
                    allLabel = stringResource(
                        R.string.home_filter_all_types,
                        formatNumber(offers.types.allCount)
                    ),
                    choices = offers.types,
                    selected = filter.type,
                    onSelect = { onIntent(HomeIntent.OffersTypePicked(it)) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = DealSpacing.lg),
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            items(offers.units, key = { it.id }) { unit ->
                UnitCard(
                    unit = unit,
                    onClick = { onIntent(HomeIntent.UnitClicked(unit.id)) },
                    onFavouriteClick = { onIntent(HomeIntent.FavouriteClicked(unit.id)) },
                    saved = unit.id in savedIds,
                    onCompareClick = { onIntent(HomeIntent.CompareClicked(unit.id)) },
                    isCompared = unit.id in compareIds,
                    inBudget = unit.id in state.inBudgetIds,
                    modifier = Modifier.width(OfferCardWidth)
                )
            }
        }
    }
}

/** The website's plain "See all ←" link beside the discount chip. */
@Composable
private fun SeeAllLink(onClick: () -> Unit) {
    val colors = DealTheme.colors
    Row(
        Modifier
            .clip(RoundedCornerShape(DealRadius.sm))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = DealSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        Text(
            stringResource(R.string.home_offers_see_all),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = colors.brand
        )
        Icon(
            DealIcons.ArrowForward,
            contentDescription = null,
            tint = colors.brand,
            modifier = Modifier.size(DealSize.iconMedium)
        )
    }
}

@Composable
private fun FilterSelect(
    label: String,
    allLabel: String,
    choices: FilterChoices,
    selected: String?,
    onSelect: (String?) -> Unit,
    modifier: Modifier
) {
    val language = appLanguage()
    val options = listOf(SelectOption<String?>(null, allLabel)) + choices.options.map { option ->
        val name = option.label.get(language)
        SelectOption<String?>(
            value = option.key,
            label = if (option.count > 0) {
                stringResource(R.string.home_filter_option, name, formatNumber(option.count))
            } else {
                stringResource(R.string.home_filter_option_unavailable, name)
            },
            enabled = option.count > 0
        )
    }
    DealSelectField(
        selectedLabel = options.firstOrNull { it.value == selected }?.label ?: allLabel,
        options = options,
        onSelect = onSelect,
        label = label,
        modifier = modifier
    )
}

@Composable
private fun SectionTitle(title: String, subtitle: String, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Column(modifier, verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
        Text(title, style = MaterialTheme.typography.headlineLarge, color = colors.brandInk)
        Text(subtitle, style = MaterialTheme.typography.bodyLarge, color = colors.inkSoft)
    }
}

/** Shown in place of the data sections while units load or after a failure. */
@Composable
internal fun BuyDataPlaceholder(state: BuyHomeState, onRetry: () -> Unit) {
    Box(Modifier.fillMaxWidth().height(RegionPhotoSize * 2)) {
        val error = state.error
        if (error != null) {
            ErrorState(
                message = stringResource(error.messageRes()),
                onRetry = onRetry
            )
        } else {
            LoadingIndicator()
        }
    }
}
