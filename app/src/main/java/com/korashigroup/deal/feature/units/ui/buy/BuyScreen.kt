package com.korashigroup.deal.feature.units.ui.buy

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealSelectField
import com.korashigroup.deal.core.designsystem.component.EmptyState
import com.korashigroup.deal.core.designsystem.component.ErrorState
import com.korashigroup.deal.core.designsystem.component.LoadingIndicator
import com.korashigroup.deal.core.designsystem.component.SelectOption
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.UnitSort
import com.korashigroup.deal.core.ui.CollectEffects
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.ui.messageRes
import com.korashigroup.deal.core.ui.unit.UnitCard
import com.korashigroup.deal.core.util.formatNumber

/** Width of a card in the sideways list; the next card peeks in at the edge, as in the iOS app. */
private val CardWidth = 300.dp

/** Load the next page when the user is this many cards from the end. */
private const val LOAD_MORE_THRESHOLD = 3

internal const val BUY_LIST_TAG = "buy_list"
internal const val BUY_CARDS_TAG = "buy_cards"

@Composable
fun BuyScreen(
    onOpenUnit: (String) -> Unit,
    onOpenSell: () -> Unit,
    onOpenLogin: () -> Unit,
    viewModel: BuyViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is BuyEffect.OpenUnit -> onOpenUnit(effect.unitId)

            BuyEffect.OpenLogin -> onOpenLogin()

            BuyEffect.OpenSell -> onOpenSell()

            is BuyEffect.ShowToast -> Toast.makeText(
                context,
                effect.messageRes,
                Toast.LENGTH_SHORT
            ).show()
        }
    }
    BuyContent(state, viewModel::onIntent)
    state.sheet?.let { sheet -> BuyFilterSheet(sheet, state.options, viewModel::onIntent) }
}

@Composable
fun BuyContent(state: BuyState, onIntent: (BuyIntent) -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    LazyColumn(
        modifier
            .fillMaxSize()
            .background(colors.paper)
            .testTag(BUY_LIST_TAG)
    ) {
        item(key = "header") { Header(onSellClick = { onIntent(BuyIntent.SellClicked) }) }
        item(key = "search") { SearchSection(state, onIntent) }
        item(key = "chips") { BuyQuickChips(state, onIntent) }
        when {
            state.isLoading -> item(key = "loading") {
                LoadingIndicator(Modifier.height(CardWidth))
            }

            state.error != null -> item(key = "error") {
                ErrorState(
                    message = stringResource(state.error.messageRes()),
                    onRetry = { onIntent(BuyIntent.Retry) },
                    modifier = Modifier.height(CardWidth)
                )
            }

            else -> {
                if (state.activeFilters.isNotEmpty()) {
                    item(key = "pills") {
                        ActiveFilterPills(
                            filters = state.activeFilters,
                            onRemove = { onIntent(BuyIntent.RemoveFilter(it)) },
                            onClearAll = { onIntent(BuyIntent.ClearAll) }
                        )
                    }
                }
                item(key = "sort") { SortRow(state, onIntent) }
                if (state.results.isEmpty()) {
                    item(key = "empty") {
                        EmptyState(
                            title = stringResource(R.string.buy_empty_title),
                            subtitle = stringResource(R.string.buy_empty_text),
                            actionLabel = stringResource(R.string.buy_clear_all),
                            onAction = { onIntent(BuyIntent.ClearAll) }
                        )
                    }
                    item(key = "alert") {
                        SearchAlertCard(
                            phone = state.alertPhone,
                            isSubmitting = state.isSubmittingAlert,
                            success = state.alertSuccess,
                            errorMessage = state.alertErrorRes?.let { stringResource(it) },
                            phoneError = state.alertPhoneErrorRes?.let { stringResource(it) },
                            onPhoneChange = { onIntent(BuyIntent.AlertPhoneChanged(it)) },
                            onSubmit = { onIntent(BuyIntent.SubmitAlertClicked) },
                            onReset = { onIntent(BuyIntent.ResetAlert) },
                            modifier = Modifier
                                .padding(horizontal = DealSpacing.lg)
                                .padding(bottom = DealSpacing.xl)
                        )
                    }
                } else {
                    item(key = "cards") { UnitCards(state, onIntent) }
                    item(key = "note") { SavingsNote() }
                }
            }
        }
        // Room for the floating support buttons over the cards.
        item(key = "bottom-space") {
            Spacer(Modifier.height(DealSize.floatingButton + DealSpacing.xxl))
        }
    }
}

@Composable
private fun Header(onSellClick: () -> Unit) {
    val colors = DealTheme.colors
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = DealSpacing.lg)
            .padding(top = DealSpacing.md, bottom = DealSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        Text(
            stringResource(R.string.buy_title),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            color = colors.ink
        )
        Text(
            stringResource(R.string.buy_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkSoft
        )
        Spacer(Modifier.height(DealSpacing.xs))
        Text(
            stringResource(R.string.buy_have_unit),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.brand,
            modifier = Modifier.clickable(role = Role.Button, onClick = onSellClick)
        )
    }
}

@Composable
private fun SearchSection(
    state: BuyState,
    onIntent: (BuyIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val focusManager = LocalFocusManager.current
    var isFocused by remember { mutableStateOf(false) }
    var searchBoxSize by remember { mutableStateOf(IntSize.Zero) }
    val isArabic = appLanguage() == "ar"
    val lang = appLanguage()

    val matchingCompounds = remember(state.options.compounds, state.query, isFocused) {
        if (isFocused) state.options.compoundsMatching(state.query) else emptyList()
    }
    val matchingDevelopers = remember(state.options.developers, state.query, isFocused) {
        if (isFocused) state.options.developersForSearch(state.query) else emptyList()
    }
    val hasSuggestions = matchingCompounds.isNotEmpty() || matchingDevelopers.isNotEmpty()
    val filterCount = state.activeFilters.size

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.xs)
            .onGloballyPositioned { coordinates ->
                searchBoxSize = coordinates.size
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(DealRadius.xl))
                .background(colors.surface)
                .border(
                    BorderStroke(DealSize.border, colors.line),
                    RoundedCornerShape(DealRadius.xl)
                )
                .padding(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Search Input Column
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(
                        start = DealSpacing.md,
                        end = DealSpacing.xs,
                        top = 2.dp,
                        bottom = 2.dp
                    ),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    stringResource(R.string.search_label),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.inkSoft.copy(alpha = 0.7f)
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        DealIcons.Search,
                        contentDescription = null,
                        tint = colors.inkSoft.copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(DealSpacing.sm))
                    Box(modifier = Modifier.weight(1f)) {
                        if (state.query.isEmpty()) {
                            Text(
                                stringResource(R.string.buy_search_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.inkSoft.copy(alpha = 0.7f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = state.query,
                            onValueChange = { onIntent(BuyIntent.QueryChanged(it)) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = colors.ink
                            ),
                            cursorBrush = SolidColor(colors.brand),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = {
                                isFocused = false
                                focusManager.clearFocus()
                            }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { isFocused = it.isFocused }
                        )
                    }
                    if (state.query.isNotEmpty()) {
                        Icon(
                            DealIcons.Close,
                            contentDescription = stringResource(R.string.buy_clear_all),
                            tint = colors.inkSoft,
                            modifier = Modifier
                                .size(16.dp)
                                .clickable(role = Role.Button) {
                                    onIntent(BuyIntent.QueryChanged(""))
                                }
                        )
                    }
                }
            }

            // Filter Button
            Button(
                onClick = {
                    isFocused = false
                    focusManager.clearFocus()
                    onIntent(BuyIntent.FilterClicked)
                },
                shape = RoundedCornerShape(DealRadius.lg),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.brand,
                    contentColor = colors.onBrand
                ),
                contentPadding = PaddingValues(horizontal = DealSpacing.lg, vertical = 0.dp),
                modifier = Modifier.height(44.dp)
            ) {
                Icon(
                    DealIcons.SlidersHorizontal,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(DealSpacing.sm))
                Text(
                    stringResource(R.string.buy_filter),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                if (filterCount > 0) {
                    Spacer(Modifier.width(DealSpacing.sm))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    ) {
                        Text(
                            formatNumber(filterCount),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.brand
                        )
                    }
                }
            }
        }

        // Search Suggestions Popup
        if (isFocused && hasSuggestions && searchBoxSize.width > 0) {
            val density = LocalDensity.current
            val boxWidthDp = with(density) { searchBoxSize.width.toDp() }
            val boxHeightPx = searchBoxSize.height
            val popupOffset = IntOffset(0, boxHeightPx + with(density) { 6.dp.roundToPx() })

            Popup(
                alignment = Alignment.TopStart,
                offset = popupOffset,
                properties = PopupProperties(focusable = false),
                onDismissRequest = { isFocused = false }
            ) {
                Card(
                    shape = RoundedCornerShape(DealRadius.xl),
                    colors = CardDefaults.cardColors(containerColor = colors.surface),
                    border = BorderStroke(DealSize.border, colors.line),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    modifier = Modifier
                        .width(boxWidthDp)
                        .heightIn(max = 300.dp)
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(DealSpacing.sm)
                    ) {
                        if (matchingCompounds.isNotEmpty()) {
                            Text(
                                stringResource(R.string.search_compounds),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.inkSoft.copy(alpha = 0.7f),
                                modifier = Modifier.padding(
                                    horizontal = DealSpacing.md,
                                    vertical = DealSpacing.xs
                                )
                            )
                            matchingCompounds.forEach { compound ->
                                val label = compound.name.get(lang)
                                SuggestionRow(
                                    icon = DealIcons.Landmark,
                                    title = label,
                                    countText = formatUnitsCount(compound.count, isArabic),
                                    onClick = {
                                        onIntent(BuyIntent.QueryChanged(label))
                                        isFocused = false
                                        focusManager.clearFocus()
                                    }
                                )
                            }
                        }

                        if (matchingDevelopers.isNotEmpty()) {
                            if (matchingCompounds.isNotEmpty()) {
                                Spacer(Modifier.height(DealSpacing.xs))
                            }
                            Text(
                                stringResource(R.string.search_developers),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.inkSoft.copy(alpha = 0.7f),
                                modifier = Modifier.padding(
                                    horizontal = DealSpacing.md,
                                    vertical = DealSpacing.xs
                                )
                            )
                            matchingDevelopers.forEach { dev ->
                                val label = dev.name.get(lang)
                                SuggestionRow(
                                    icon = DealIcons.Building,
                                    title = label,
                                    countText = formatUnitsCount(dev.count, isArabic),
                                    onClick = {
                                        onIntent(BuyIntent.QueryChanged(label))
                                        isFocused = false
                                        focusManager.clearFocus()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestionRow(
    icon: ImageVector,
    title: String,
    countText: String,
    onClick: () -> Unit
) {
    val colors = DealTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.md))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = DealSpacing.md, vertical = DealSpacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = colors.inkSoft,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(DealSpacing.md))
        Text(
            title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(DealSpacing.sm))
        Text(
            countText,
            style = MaterialTheme.typography.labelSmall,
            color = colors.inkSoft
        )
    }
}

@Composable
private fun BuyQuickChips(
    state: BuyState,
    onIntent: (BuyIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val isReadyNow = "استلام فوري" in state.filters.delivery
    val isLowMonthly = state.sort == UnitSort.MONTHLY

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.xs),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (state.discountedCount > 0) {
            BuyChip(
                icon = DealIcons.Flame,
                label = stringResource(R.string.home_chip_top_deals),
                count = formatNumber(state.discountedCount),
                selected = state.filters.discounted,
                onClick = { onIntent(BuyIntent.DealsToggled) }
            )
        }
        BuyChip(
            icon = DealIcons.Key,
            label = stringResource(R.string.home_chip_ready_now),
            count = null,
            selected = isReadyNow,
            onClick = { onIntent(BuyIntent.ReadyNowToggled) }
        )
        BuyChip(
            icon = DealIcons.Wallet,
            label = stringResource(R.string.home_chip_low_monthly),
            count = null,
            selected = isLowMonthly,
            onClick = { onIntent(BuyIntent.LowMonthlyToggled) }
        )
    }
}

@Composable
private fun BuyChip(
    icon: ImageVector,
    label: String,
    count: String?,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = DealTheme.colors
    val containerColor = if (selected) colors.accent else colors.surface
    val borderColor = if (selected) colors.accent else colors.line
    val contentColor = if (selected) colors.onBrand else colors.inkSoft

    Row(
        modifier = Modifier
            .height(40.dp)
            .clip(CircleShape)
            .background(containerColor)
            .border(BorderStroke(DealSize.border, borderColor), CircleShape)
            .clickable(role = Role.Checkbox, onClick = onClick)
            .padding(horizontal = DealSpacing.lg),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(DealSpacing.sm))
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = contentColor
        )
        if (count != null) {
            Spacer(Modifier.width(DealSpacing.xs))
            Text(
                count,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.75f)
            )
        }
    }
}

@Composable
private fun SortRow(state: BuyState, onIntent: (BuyIntent) -> Unit) {
    val colors = DealTheme.colors
    val total = state.results.size
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        val count = stringResource(R.string.buy_count, formatNumber(total))
        val showing = if (total > 0) {
            " · " + stringResource(R.string.buy_showing, formatNumber(1), formatNumber(state.shown))
        } else {
            ""
        }
        Text(
            count + showing,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkSoft
        )
        val options = UnitSort.entries
            .filter { it != UnitSort.DEALS || it == state.sort }
            .map { SelectOption(it, stringResource(it.label)) }
        DealSelectField(
            selectedLabel = stringResource(state.sort.label),
            options = options,
            onSelect = { onIntent(BuyIntent.SortPicked(it)) },
            modifier = Modifier.width(SortFieldWidth)
        )
    }
}

private val SortFieldWidth = 150.dp

private val UnitSort.label: Int
    get() = when (this) {
        UnitSort.NEWEST -> R.string.sort_newest
        UnitSort.DEALS -> R.string.sort_deals
        UnitSort.SAVINGS -> R.string.sort_savings
        UnitSort.CASH -> R.string.sort_cash
        UnitSort.MONTHLY -> R.string.sort_monthly
        UnitSort.DELIVERY -> R.string.sort_delivery
        UnitSort.POPULAR -> R.string.sort_popular
        UnitSort.AREA -> R.string.sort_area
    }

@Composable
private fun SavingsNote() {
    Text(
        stringResource(R.string.buy_savings_note),
        style = MaterialTheme.typography.bodySmall,
        color = DealTheme.colors.inkSoft.copy(alpha = 0.75f),
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = DealSpacing.lg)
            .padding(top = DealSpacing.xl, bottom = DealSpacing.md)
    )
}

@Composable
private fun UnitCards(state: BuyState, onIntent: (BuyIntent) -> Unit) {
    val listState = rememberLazyListState()
    // Load the next page as the user nears the last shown card ("they load directly", owner 2026-10-27).
    val nearEnd by remember(state.shown) {
        derivedStateOf {
            val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            last >= state.shown - LOAD_MORE_THRESHOLD
        }
    }
    LaunchedEffect(nearEnd, state.shown, state.results.size) {
        if (nearEnd && state.shown < state.results.size) onIntent(BuyIntent.LoadMore)
    }
    LazyRow(
        state = listState,
        contentPadding = PaddingValues(horizontal = DealSpacing.lg),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md),
        modifier = Modifier.testTag(BUY_CARDS_TAG)
    ) {
        items(state.visibleUnits, key = { it.id }) { unit ->
            UnitCard(
                unit = unit,
                onClick = { onIntent(BuyIntent.UnitClicked(unit.id)) },
                onFavouriteClick = { onIntent(BuyIntent.FavouriteClicked(unit.id)) },
                saved = unit.id in state.savedIds,
                onCompareClick = { onIntent(BuyIntent.CompareClicked(unit.id)) },
                isCompared = unit.id in state.compareIds,
                inBudget = state.budget != null,
                modifier = Modifier.width(CardWidth)
            )
        }
    }
}

@DealPreviews
@Composable
private fun BuyContentPreview() {
    DealPreviewSurface {
        Box(Modifier.height(CardWidth * 3)) {
            BuyContent(BuyState(isLoading = false), onIntent = {})
        }
    }
}

@DealPreviews
@Composable
private fun BuyContentEmptyAlertPreview() {
    DealPreviewSurface {
        Box(Modifier.height(CardWidth * 3)) {
            BuyContent(
                BuyState(
                    isLoading = false,
                    results = emptyList(),
                    query = "ميفيدا",
                    alertPhone = "01012345678"
                ),
                onIntent = {}
            )
        }
    }
}
