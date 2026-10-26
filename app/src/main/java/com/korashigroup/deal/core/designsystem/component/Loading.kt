package com.korashigroup.deal.core.designsystem.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme

private const val SKELETON_MIN_ALPHA = 0.4f
private const val SKELETON_PULSE_MS = 1000

/** Pulsing placeholder block (doc 02 section 12.2). Size it with [modifier]. */
@Composable
fun LoadingSkeleton(modifier: Modifier = Modifier, shape: Shape = MaterialTheme.shapes.medium) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by transition.animateFloat(
        initialValue = SKELETON_MIN_ALPHA,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(SKELETON_PULSE_MS, easing = LinearEasing),
            RepeatMode.Reverse
        ),
        label = "skeletonAlpha"
    )
    Box(
        modifier
            .graphicsLayer { this.alpha = alpha }
            .background(DealTheme.colors.line, shape)
    )
}

/** Centred brand spinner for a full-page load. */
@Composable
fun LoadingIndicator(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.loading)
    Box(
        modifier.fillMaxSize().semantics {
            contentDescription = description
        },
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(DealSize.spinner),
            color = DealTheme.colors.brand,
            strokeWidth = DealSize.spinnerStroke
        )
    }
}

@DealPreviews
@Composable
private fun LoadingSkeletonPreview() {
    DealPreviewSurface {
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
            LoadingSkeleton(
                Modifier.fillMaxWidth().height(DealSpacing.giant * 3),
                MaterialTheme.shapes.large
            )
            LoadingSkeleton(Modifier.fillMaxWidth().height(DealSpacing.lg))
            LoadingSkeleton(Modifier.fillMaxWidth(0.6f).height(DealSpacing.lg))
        }
    }
}
