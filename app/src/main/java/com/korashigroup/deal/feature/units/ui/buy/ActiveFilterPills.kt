package com.korashigroup.deal.feature.units.ui.buy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.Budget
import com.korashigroup.deal.core.model.DELIVERY_READY_NOW
import com.korashigroup.deal.core.model.UnitView
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.ui.compactAmount
import com.korashigroup.deal.core.util.formatNumber
import com.korashigroup.deal.feature.units.domain.ActiveFilter
import kotlin.math.roundToLong

/** "Clear all" followed by one pill per active filter; tapping a pill removes that filter (iOS app). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ActiveFilterPills(
    filters: List<ActiveFilter>,
    onRemove: (ActiveFilter) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (filters.isEmpty()) return
    val colors = DealTheme.colors
    FlowRow(
        modifier.padding(horizontal = DealSpacing.lg, vertical = DealSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.sm),
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        filters.forEach { filter ->
            val label = filter.label()
            val removeLabel = stringResource(R.string.buy_remove_filter, label)
            Row(
                Modifier
                    .clip(CircleShape)
                    .background(colors.brandSoft)
                    .border(BorderStroke(DealSize.border, colors.line), CircleShape)
                    .clickable(role = Role.Button, onClickLabel = removeLabel) { onRemove(filter) }
                    .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.brandInk
                )
                Icon(
                    DealIcons.Close,
                    contentDescription = removeLabel,
                    tint = colors.inkSoft,
                    modifier = Modifier.size(DealSize.iconSmall)
                )
            }
        }
        Text(
            stringResource(R.string.buy_clear_all),
            style = MaterialTheme.typography.titleSmall,
            color = colors.inkSoft,
            modifier = Modifier
                .clickable(role = Role.Button, onClick = onClearAll)
                .padding(vertical = DealSpacing.sm)
        )
    }
}

@Composable
internal fun ActiveFilter.label(): String {
    val language = appLanguage()
    return when (this) {
        is ActiveFilter.Region -> name.get(language)

        is ActiveFilter.SubArea -> name.get(language)

        is ActiveFilter.SubAreaName -> name

        is ActiveFilter.District -> stringResource(R.string.pill_district, formatNumber(id))

        is ActiveFilter.Category -> name.get(language)

        is ActiveFilter.Type -> name.get(language)

        is ActiveFilter.Developer -> name

        is ActiveFilter.Bedrooms ->
            stringResource(R.string.pill_bedrooms, if (count >= 5) "5+" else formatNumber(count))

        is ActiveFilter.Area -> range(
            min?.roundToLong()?.let(::formatNumber),
            max?.roundToLong()?.let(::formatNumber),
            R.string.pill_area_range,
            R.string.pill_area_min,
            R.string.pill_area_max
        )

        is ActiveFilter.Price -> range(
            min?.let { compactAmount(it) },
            max?.let { compactAmount(it) },
            R.string.pill_price_range,
            R.string.pill_price_min,
            R.string.pill_price_max
        )

        is ActiveFilter.Delivery -> if (language == "en") {
            when {
                key == DELIVERY_READY_NOW -> stringResource(R.string.filters_delivery_ready)
                key.endsWith("+") -> stringResource(R.string.filters_delivery_later)
                else -> key.filter(Char::isDigit).ifEmpty { name.get(language) }
            }
        } else {
            name.get(language)
        }

        is ActiveFilter.Finishing -> name.get(language)

        is ActiveFilter.Frequency -> frequencyChoiceLabel(name)

        is ActiveFilter.View -> UnitView.fromKey(name)?.let { viewLabel(it) } ?: name

        ActiveFilter.Discounted -> stringResource(R.string.pill_discounted)

        ActiveFilter.Negotiable -> stringResource(R.string.unit_card_negotiable)

        ActiveFilter.Swappable -> stringResource(R.string.pill_swap)

        ActiveFilter.NoTransferFee -> stringResource(R.string.pill_no_fee)

        ActiveFilter.NoPenalties -> stringResource(R.string.pill_no_penalties)

        is ActiveFilter.MaxMonthly -> stringResource(
            R.string.pill_max_monthly,
            compactAmount(amount)
        )

        is ActiveFilter.InBudget ->
            stringResource(
                R.string.pill_budget,
                compactAmount(budget.cash),
                compactAmount(budget.monthly)
            )
    }
}

@Composable
private fun range(min: String?, max: String?, both: Int, minOnly: Int, maxOnly: Int): String =
    when {
        min != null && max != null -> stringResource(both, min, max)
        min != null -> stringResource(minOnly, min)
        else -> stringResource(maxOnly, max.orEmpty())
    }

@DealPreviews
@Composable
private fun ActiveFilterPillsPreview() {
    DealPreviewSurface {
        ActiveFilterPills(
            filters = listOf(
                ActiveFilter.Negotiable,
                ActiveFilter.InBudget(Budget.Default),
                ActiveFilter.Bedrooms(3)
            ),
            onRemove = {},
            onClearAll = {}
        )
    }
}
