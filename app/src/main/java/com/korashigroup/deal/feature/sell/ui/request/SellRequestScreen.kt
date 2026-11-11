package com.korashigroup.deal.feature.sell.ui.request

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealTopBar
import com.korashigroup.deal.core.designsystem.component.ErrorState
import com.korashigroup.deal.core.designsystem.component.LoadingIndicator
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.SellRequestFigures
import com.korashigroup.deal.core.ui.CollectEffects
import com.korashigroup.deal.feature.sell.domain.SellRequestDetail

/**
 * A sent sell request, opened from My account: code, compound and developer, the details
 * still missing, photos, documents, "Where is my request?", "You'll receive", and the details wizard.
 */
@Composable
fun SellRequestScreen(onClose: () -> Unit, viewModel: SellRequestViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current

    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            SellRequestEffect.Close -> onClose()
            is SellRequestEffect.OpenWhatsApp -> uriHandler.openUri(effect.url)
        }
    }

    val currentPhotoCount = state.request?.photos?.size ?: 0
    val maxPickerItems = maxOf(1, 12 - currentPhotoCount)
    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems = maxPickerItems)
    ) { uris ->
        uris.forEach { uri ->
            viewModel.onIntent(SellRequestIntent.PhotoAdded(uri.toString()))
        }
    }

    SellRequestContent(
        state = state,
        onIntent = { intent ->
            if (intent is SellRequestIntent.AddPhotoClicked) {
                photoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            } else {
                viewModel.onIntent(intent)
            }
        }
    )
}

@Composable
fun SellRequestContent(
    state: SellRequestState,
    onIntent: (SellRequestIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val inWizard = state.activeWizardStep != null

    Column(
        modifier
            .fillMaxSize()
            .background(colors.paper)
    ) {
        DealTopBar(
            title = if (inWizard) {
                stringResource(R.string.wizard_title)
            } else {
                stringResource(R.string.request_title)
            },
            onBack = { onIntent(SellRequestIntent.BackClicked) }
        )
        val request = state.request
        when {
            inWizard -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = DealSpacing.pageHorizontal,
                        vertical = DealSpacing.xl
                    )
                ) {
                    item(key = "wizard") {
                        SellRequestWizard(state = state, onIntent = onIntent)
                    }
                    item(key = "bottom-space") { BottomSpace() }
                }
            }

            request != null -> RequestBody(request, onIntent)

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
private fun RequestBody(request: SellRequestDetail, onIntent: (SellRequestIntent) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = DealSpacing.pageHorizontal,
            vertical = DealSpacing.xl
        ),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xl)
    ) {
        item(key = "all-requests-link") {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(DealRadius.md))
                    .clickable { onIntent(SellRequestIntent.BackClicked) }
                    .padding(vertical = DealSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
            ) {
                Icon(
                    DealIcons.ArrowBack,
                    contentDescription = null,
                    tint = DealTheme.colors.muted,
                    modifier = Modifier.size(DealSize.iconSmall)
                )
                Text(
                    stringResource(R.string.request_all_requests),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = DealTheme.colors.muted
                )
            }
        }
        item(key = "header") {
            RequestHeader(
                request = request,
                onAdvisorClick = { onIntent(SellRequestIntent.AdvisorClicked) }
            )
        }
        request.needsInfoReason?.let { reason -> item(key = "needs-info") { NeedsInfoBox(reason) } }
        if (request.canEdit &&
            request.figures.detailsPercent < SellRequestFigures.DETAILS_COMPLETE
        ) {
            item(key = "progress") {
                DetailsProgressCard(
                    figures = request.figures,
                    onOpenStep = { onIntent(SellRequestIntent.OpenStep(it)) },
                    onContinue = { onIntent(SellRequestIntent.ContinueClicked) }
                )
            }
        }
        if (request.canEdit || request.photos.isNotEmpty()) {
            item(key = "photos") {
                PhotosCard(
                    photos = request.photos,
                    canEdit = request.canEdit,
                    onAddPhoto = { onIntent(SellRequestIntent.AddPhotoClicked) },
                    onRemovePhoto = { index -> onIntent(SellRequestIntent.PhotoRemoved(index)) }
                )
            }
        }
        item(key = "tracker") { TrackerCard(request) }
        item(key = "receive") { ReceiveCard(request) }
        item(key = "bottom-space") { BottomSpace() }
    }
}

@Composable
private fun RequestHeader(request: SellRequestDetail, onAdvisorClick: () -> Unit) {
    val colors = DealTheme.colors
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs)
        ) {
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
                color = colors.ink,
                modifier = Modifier.fillMaxWidth()
            )
            if (request.developer.isNotBlank()) {
                Text(
                    request.developer,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.muted
                )
            }
        }
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(DealRadius.xl))
                .background(colors.accent)
                .clickable { onAdvisorClick() }
                .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
        ) {
            Icon(
                DealIcons.MessageCircle,
                contentDescription = null,
                tint = colors.onBrand,
                modifier = Modifier.size(DealSize.iconMedium)
            )
            Text(
                stringResource(R.string.request_talk_to_advisor),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = colors.onBrand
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
