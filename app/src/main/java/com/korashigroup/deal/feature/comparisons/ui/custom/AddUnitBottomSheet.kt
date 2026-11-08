package com.korashigroup.deal.feature.comparisons.ui.custom

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealTextField
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.model.cashRequired
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.util.formatNumber

private val THUMBNAIL_SIZE = 64.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddUnitBottomSheet(
    state: CompareState,
    onIntent: (CompareIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { onIntent(CompareIntent.DismissAddSheet) },
        sheetState = sheetState,
        containerColor = colors.paper,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DealSpacing.pageHorizontal)
                .padding(bottom = DealSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            Text(
                stringResource(R.string.compare_add_unit_slot),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
            DealTextField(
                value = state.searchQuery,
                onValueChange = { onIntent(CompareIntent.SearchQueryChanged(it)) },
                placeholder = stringResource(R.string.compare_search_placeholder),
                leadingIcon = DealIcons.Search,
                modifier = Modifier.fillMaxWidth()
            )

            val available = state.availableUnits
            if (available.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = DealSpacing.xxxl),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        stringResource(R.string.compare_search_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.muted,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    contentPadding = PaddingValues(vertical = DealSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
                ) {
                    items(available, key = { it.id }) { unit ->
                        AddUnitRow(
                            unit = unit,
                            onClick = { onIntent(CompareIntent.AddUnit(unit.id)) }
                        )
                        HorizontalDivider(color = colors.line)
                    }
                }
            }
        }
    }
}

@Composable
private fun AddUnitRow(unit: UnitListing, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val language = appLanguage()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.lg))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = DealSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        AsyncImage(
            model = unit.images.firstOrNull(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(THUMBNAIL_SIZE)
                .clip(RoundedCornerShape(DealRadius.md))
                .background(colors.brandSoft)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs)
        ) {
            Text(
                unit.compound.get(language),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val displayCode = unit.verification.code?.takeIf { it.isNotBlank() } ?: unit.publicCode
            Text(
                "${unit.developer.get(language)} · $displayCode",
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                stringResource(R.string.comparisons_money, formatNumber(unit.cashRequired)),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.brand
            )
        }
        OutlinedButton(
            onClick = onClick,
            shape = CircleShape
        ) {
            Icon(
                DealIcons.PlusCircle,
                contentDescription = stringResource(R.string.compare_add_unit),
                modifier = Modifier.size(DealSize.iconMedium)
            )
            Spacer(Modifier.width(DealSpacing.xs))
            Text(stringResource(R.string.compare_add_unit))
        }
    }
}
