package com.korashigroup.deal.feature.units.ui.buy

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealSelectField
import com.korashigroup.deal.core.designsystem.component.DealTextField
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
        item(key = "search") { SearchCard(state, onIntent) }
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
                item(key = "sort") { SortRow(state, onIntent) }
                if (state.activeFilters.isNotEmpty()) {
                    item(key = "pills") {
                        ActiveFilterPills(
                            filters = state.activeFilters,
                            onRemove = { onIntent(BuyIntent.RemoveFilter(it)) },
                            onClearAll = { onIntent(BuyIntent.ClearAll) }
                        )
                    }
                }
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
                    item(key = "note") { SavingsNote() }
                    item(key = "cards") { UnitCards(state, onIntent) }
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
        Modifier.fillMaxWidth().padding(horizontal = DealSpacing.lg, vertical = DealSpacing.md),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        // Page title under the app header, as on every tab in the iOS app.
        Text(
            stringResource(R.string.tab_buy),
            style = MaterialTheme.typography.titleLarge,
            color = colors.ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            stringResource(R.string.buy_title),
            style = MaterialTheme.typography.headlineLarge,
            color = colors.ink
        )
        Text(
            stringResource(R.string.buy_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.inkSoft
        )
        Text(
            stringResource(R.string.buy_have_unit),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.brand,
            modifier = Modifier.clickable(role = Role.Button, onClick = onSellClick)
        )
    }
}

@Composable
private fun SearchCard(state: BuyState, onIntent: (BuyIntent) -> Unit) {
    val colors = DealTheme.colors
    val filterCount = state.activeFilters.size
    Column(
        Modifier
            .fillMaxWidth()
            .padding(DealSpacing.lg)
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xxxl))
            .padding(DealSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            DealTextField(
                value = state.query,
                onValueChange = { onIntent(BuyIntent.QueryChanged(it)) },
                placeholder = stringResource(R.string.buy_search_hint),
                leadingIcon = DealIcons.Search,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = { onIntent(BuyIntent.FilterClicked) },
                shape = RoundedCornerShape(DealRadius.xxl),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.brand,
                    contentColor = colors.onBrand
                ),
                contentPadding = PaddingValues(horizontal = DealSpacing.lg),
                modifier = Modifier.height(DealSize.fieldHeight)
            ) {
                Icon(
                    DealIcons.SlidersHorizontal,
                    contentDescription = null,
                    modifier = Modifier.size(DealSize.iconMedium)
                )
                Text(
                    stringResource(R.string.buy_filter),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = DealSpacing.sm)
                )
                if (filterCount > 0) {
                    Text(
                        formatNumber(filterCount),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.brand,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .size(DealSize.iconLarge)
                            .clip(CircleShape)
                            .background(colors.surface)
                    )
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            ToggleChip(
                text = "${stringResource(
                    R.string.buy_deals
                )}  ${formatNumber(state.discountedCount)}",
                icon = DealIcons.Flame,
                selected = state.filters.discounted,
                selectedColor = colors.accent,
                softColor = colors.accentSoft,
                onClick = { onIntent(BuyIntent.DealsToggled) }
            )
            ToggleChip(
                text = stringResource(R.string.unit_card_negotiable),
                icon = DealIcons.TrendingDown,
                selected = state.filters.negotiable,
                selectedColor = colors.success,
                softColor = colors.successSoft,
                onClick = { onIntent(BuyIntent.NegotiableToggled) }
            )
        }
    }
}

/** A quick filter chip: soft tint with a coloured border when off, filled with that colour when on (iOS app). */
@Composable
private fun ToggleChip(
    text: String,
    icon: ImageVector,
    selected: Boolean,
    selectedColor: Color,
    softColor: Color,
    onClick: () -> Unit
) {
    val colors = DealTheme.colors
    val content = if (selected) colors.onBrand else selectedColor
    Row(
        Modifier
            .clip(CircleShape)
            .background(if (selected) selectedColor else softColor)
            .border(BorderStroke(DealSize.border, selectedColor), CircleShape)
            .clickable(role = Role.Checkbox, onClick = onClick)
            .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        Text(
            text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = content
        )
        Icon(
            icon,
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(DealSize.iconMedium)
        )
    }
}

@Composable
private fun SortRow(state: BuyState, onIntent: (BuyIntent) -> Unit) {
    val colors = DealTheme.colors
    val total = state.results.size
    Row(
        Modifier.fillMaxWidth().padding(horizontal = DealSpacing.lg),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        // The iOS menu has no "biggest discount"; it only appears while Home's Top deals chip set it.
        val options = UnitSort.entries
            .filter { it != UnitSort.DEALS || it == state.sort }
            .map { SelectOption(it, stringResource(it.label)) }
        DealSelectField(
            selectedLabel = stringResource(state.sort.label),
            options = options,
            onSelect = { onIntent(BuyIntent.SortPicked(it)) },
            modifier = Modifier.width(SortFieldWidth)
        )
        Spacer(Modifier.weight(1f))
        val count = stringResource(R.string.buy_count, formatNumber(total))
        val showing = if (total > 0) {
            " · " + stringResource(R.string.buy_showing, formatNumber(1), formatNumber(state.shown))
        } else {
            ""
        }
        Text(count + showing, style = MaterialTheme.typography.bodyLarge, color = colors.ink)
    }
}

private val SortFieldWidth = 140.dp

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
        style = MaterialTheme.typography.bodyMedium,
        color = DealTheme.colors.inkSoft,
        modifier = Modifier.padding(horizontal = DealSpacing.lg, vertical = DealSpacing.md)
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
