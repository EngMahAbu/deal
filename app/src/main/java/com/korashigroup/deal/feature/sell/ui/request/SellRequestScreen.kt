package com.korashigroup.deal.feature.sell.ui.request

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealTopBar
import com.korashigroup.deal.core.designsystem.component.ErrorState
import com.korashigroup.deal.core.designsystem.component.LoadingIndicator
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.SellRequestFigures
import com.korashigroup.deal.core.ui.CollectEffects
import com.korashigroup.deal.feature.sell.domain.SellRequestDetail

/**
 * A sent sell request (iOS IMG_1127–1131), opened from My account: code, compound and developer, the details
 * still missing, photos, documents, "Where is my request?" and "You'll receive".
 */
@Composable
fun SellRequestScreen(onClose: () -> Unit, viewModel: SellRequestViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            SellRequestEffect.Close -> onClose()
        }
    }
    SellRequestContent(state, viewModel::onIntent)
}

@Composable
fun SellRequestContent(
    state: SellRequestState,
    onIntent: (SellRequestIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    Column(
        modifier
            .fillMaxSize()
            .background(colors.paper)
    ) {
        DealTopBar(
            title = stringResource(R.string.request_title),
            onBack = { onIntent(SellRequestIntent.BackClicked) }
        )
        val request = state.request
        when {
            request != null -> RequestBody(request)

            state.loading -> LoadingIndicator(Modifier.fillMaxSize())

            else -> ErrorState(
                message = stringResource(state.error ?: R.string.error_unknown),
                onRetry = { onIntent(SellRequestIntent.Retry) },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun RequestBody(request: SellRequestDetail) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = DealSpacing.pageHorizontal,
            vertical = DealSpacing.xl
        ),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xl)
    ) {
        item(key = "header") { RequestHeader(request) }
        request.needsInfoReason?.let { reason -> item(key = "needs-info") { NeedsInfoBox(reason) } }
        if (request.canEdit &&
            request.figures.detailsPercent < SellRequestFigures.DETAILS_COMPLETE
        ) {
            item(key = "progress") { DetailsProgressCard(request.figures) }
        }
        if (request.photos.isNotEmpty()) item(key = "photos") { PhotosCard(request.photos) }
        if (request.documents.isNotEmpty()) {
            item(key = "documents") {
                DocumentsCard(request.documents)
            }
        }
        item(key = "tracker") { TrackerCard(request) }
        item(key = "receive") { ReceiveCard(request) }
        item(key = "bottom-space") { BottomSpace() }
    }
}

@Composable
private fun RequestHeader(request: SellRequestDetail) {
    val colors = DealTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs)) {
        Text(
            request.code,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.muted
        )
        Text(
            request.compound,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = colors.ink
        )
        if (request.developer.isNotBlank()) {
            Text(
                request.developer,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.muted
            )
        }
    }
}

@DealPreviews
@Composable
private fun SellRequestContentPreview() {
    DealPreviewSurface {
        SellRequestContent(
            SellRequestState(
                loading = false,
                request = previewRequest()
            ),
            onIntent = {
            }
        )
    }
}
