package com.korashigroup.deal.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme

/**
 * Floating button rendered at the bottom centre when units are in the compare tray.
 * Tapping opens the interactive unit comparison screen.
 */
@Composable
fun FloatingComparePill(count: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(DealRadius.pill),
        color = colors.brand,
        contentColor = colors.onBrand,
        border = BorderStroke(DealSize.border, colors.surface),
        shadowElevation = DealSize.floatingElevation,
        modifier = modifier.height(DealSize.floatingButton)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = DealSpacing.xl, vertical = DealSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
        ) {
            Icon(
                DealIcons.ArrowLeftRight,
                contentDescription = null,
                modifier = Modifier.size(DealSize.iconMedium)
            )
            Text(
                stringResource(R.string.compare_floating_pill, count),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onBrand
            )
        }
    }
}

@DealPreviews
@Composable
private fun FloatingComparePillPreview() {
    DealPreviewSurface {
        FloatingComparePill(count = 2, onClick = {})
    }
}
