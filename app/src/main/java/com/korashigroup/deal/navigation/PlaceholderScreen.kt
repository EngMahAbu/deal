package com.korashigroup.deal.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealButton
import com.korashigroup.deal.core.designsystem.component.DealButtonVariant
import com.korashigroup.deal.core.designsystem.component.DealTopBar
import com.korashigroup.deal.core.designsystem.component.EmptyState
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme

/** A link from a placeholder to another screen, so every route can be reached before the real screens exist. */
data class PlaceholderLink(@StringRes val label: Int, val route: Any)

/** Stand-in for screens later milestones build. Removed screen by screen as features land. */
@Composable
fun PlaceholderScreen(
    @StringRes title: Int,
    onNavigate: (Any) -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    links: List<PlaceholderLink> = emptyList()
) {
    Column(
        modifier
            .fillMaxSize()
            .background(DealTheme.colors.paper)
    ) {
        DealTopBar(title = stringResource(title), onBack = onBack)
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = DealSpacing.pageHorizontal),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            EmptyState(
                title = stringResource(title),
                subtitle = stringResource(R.string.placeholder_subtitle)
            )
            links.forEach { link ->
                DealButton(
                    text = stringResource(link.label),
                    onClick = { onNavigate(link.route) },
                    variant = DealButtonVariant.Ghost,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@DealPreviews
@Composable
private fun PlaceholderScreenPreview() {
    DealPreviewSurface {
        PlaceholderScreen(
            title = R.string.screen_unit_detail,
            onNavigate = {},
            onBack = {},
            links = listOf(PlaceholderLink(R.string.screen_offer_detail, OfferDetailRoute("1")))
        )
    }
}
