package com.korashigroup.deal.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealTheme

internal const val BOTTOM_BAR_TAG = "bottom_bar"

/**
 * Bottom bar from doc 02 section 7: surface background, top hairline, brand tint for the selected tab. The tint is
 * the theme primary so it stays readable in dark mode, where raw brand navy disappears on the dark surface.
 */
@Composable
fun DealBottomBar(
    selected: TopLevelDestination?,
    onSelect: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    Column(modifier.testTag(BOTTOM_BAR_TAG)) {
        HorizontalDivider(thickness = DealSize.border, color = colors.line)
        NavigationBar(containerColor = colors.surface) {
            TopLevelDestination.entries.forEach { destination ->
                NavigationBarItem(
                    selected = destination == selected,
                    onClick = { onSelect(destination) },
                    icon = {
                        Icon(
                            destination.icon,
                            contentDescription = null,
                            Modifier.size(DealSize.iconLarge)
                        )
                    },
                    label = {
                        Text(
                            stringResource(destination.label),
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = colors.muted,
                        unselectedTextColor = colors.muted,
                        indicatorColor = Color.Transparent
                    )
                )
            }
        }
    }
}

@DealPreviews
@Composable
private fun DealBottomBarPreview() {
    DealPreviewSurface {
        DealBottomBar(selected = TopLevelDestination.Home, onSelect = {})
    }
}
