package com.korashigroup.deal.feature.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme

/** Navy pill with the three Home tabs; the selected one is an orange pill (iOS app). */
@Composable
fun HomeTabs(selected: HomeTab, onSelect: (HomeTab) -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.brandInk)
            .padding(DealSpacing.xs)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.xxs)
    ) {
        HomeTab.entries.forEach { tab ->
            TabItem(
                text = stringResource(tab.label),
                icon = tab.icon,
                selected = tab == selected,
                onClick = { onSelect(tab) },
                modifier = Modifier.weight(tab.widthWeight)
            )
        }
    }
}

// Relative widths: wider labels get more room, so "Swap my unit" is not cut while "Buy" stays compact.
private val HomeTab.widthWeight: Float
    get() = when (this) {
        HomeTab.Buy -> 0.6f
        HomeTab.Sell -> 1.12f
        HomeTab.Swap -> 1.2f
    }

private val HomeTab.label: Int
    get() = when (this) {
        HomeTab.Buy -> R.string.home_tab_buy
        HomeTab.Sell -> R.string.home_tab_sell
        HomeTab.Swap -> R.string.home_tab_swap
    }

private val HomeTab.icon: ImageVector
    @Composable get() = when (this) {
        HomeTab.Buy -> DealIcons.Search
        HomeTab.Sell -> DealIcons.Tag
        HomeTab.Swap -> DealIcons.Repeat
    }

@Composable
private fun TabItem(
    text: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier
) {
    val colors = DealTheme.colors
    Row(
        modifier
            .clip(CircleShape)
            .background(if (selected) colors.accent else Color.Transparent)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = DealSpacing.xxs, vertical = DealSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.xxs, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = colors.onBrand,
            modifier = Modifier.size(DealSize.iconSmall)
        )
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            color = colors.onBrand,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@DealPreviews
@Composable
private fun HomeTabsPreview() {
    DealPreviewSurface { HomeTabs(selected = HomeTab.Buy, onSelect = {}) }
}
