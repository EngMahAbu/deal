package com.korashigroup.deal.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme

/** Pill filter chip from doc 02 section 2: outlined when off, brand-filled when on. */
@Composable
fun DealFilterChip(
    label: String,
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    count: Int? = null
) {
    val colors = DealTheme.colors
    Surface(
        onClick = { onSelectedChange(!selected) },
        modifier = modifier
            .defaultMinSize(minHeight = DealSize.chipHeight)
            .semantics {
                this.selected = selected
                role = Role.Checkbox
            },
        shape = RoundedCornerShape(DealRadius.pill),
        color = if (selected) colors.brand else colors.surface,
        contentColor = if (selected) colors.onBrand else colors.ink,
        border = BorderStroke(DealSize.border, if (selected) colors.brand else colors.fieldBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = DealSize.chipHorizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                Icon(
                    leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(DealSize.iconSmall)
                )
            }
            Text(text = label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
            if (count != null) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) colors.onBrand else colors.muted
                )
            }
        }
    }
}

@DealPreviews
@Composable
private fun DealFilterChipPreview() {
    DealPreviewSurface {
        Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
            DealFilterChip(label = "شقة", selected = true, onSelectedChange = {})
            DealFilterChip(label = "Villa", selected = false, onSelectedChange = {}, count = 12)
        }
    }
}
