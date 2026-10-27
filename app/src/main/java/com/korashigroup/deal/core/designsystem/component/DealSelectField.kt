package com.korashigroup.deal.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme

/** One entry of a [DealSelectField]; a disabled one is shown but cannot be picked. */
data class SelectOption<T>(val value: T, val label: String, val enabled: Boolean = true)

/**
 * A select box like the website's `<select>`: shows [selectedLabel] with up/down chevrons and opens a menu of
 * [options]. An optional [label] sits above it.
 */
@Composable
fun <T> DealSelectField(
    selectedLabel: String,
    options: List<SelectOption<T>>,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null
) {
    val colors = DealTheme.colors
    var expanded by remember { mutableStateOf(false) }
    Column(modifier) {
        if (label != null) {
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSoft,
                modifier = Modifier.padding(bottom = DealSpacing.xs)
            )
        }
        Box {
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = DealSize.fieldHeight)
                    .clip(RoundedCornerShape(DealRadius.xl))
                    .background(colors.field)
                    .border(
                        BorderStroke(DealSize.border, colors.fieldBorder),
                        RoundedCornerShape(DealRadius.xl)
                    )
                    .clickable(role = Role.DropdownList) { expanded = true }
                    .padding(horizontal = DealSpacing.lg),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    selectedLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    DealIcons.ChevronsUpDown,
                    contentDescription = null,
                    tint = colors.ink,
                    modifier = Modifier.size(DealSize.iconSmall)
                )
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.label) },
                        enabled = option.enabled,
                        onClick = {
                            expanded = false
                            onSelect(option.value)
                        }
                    )
                }
            }
        }
    }
}

@DealPreviews
@Composable
private fun DealSelectFieldPreview() {
    DealPreviewSurface {
        DealSelectField(
            selectedLabel = "كل المناطق (17)",
            label = "المنطقة",
            options = listOf(SelectOption(null, "كل المناطق (17)"), SelectOption(1, "قاهرة (12)")),
            onSelect = {}
        )
    }
}
