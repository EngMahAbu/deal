package com.korashigroup.deal.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme

/** A numbered step from the iOS app: icon in a sand circle with an orange number, a bold title and a muted line. */
@Composable
fun StepCard(
    number: Int,
    icon: ImageVector,
    title: String,
    text: String,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    Column(
        modifier
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.sandSoft)
            .border(BorderStroke(DealSize.border, colors.sand), RoundedCornerShape(DealRadius.xxxl))
            .padding(DealSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        Box {
            Icon(
                icon,
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier
                    .padding(DealSpacing.xs)
                    .clip(CircleShape)
                    .background(colors.sand)
                    .padding(DealSpacing.md)
                    .size(48.dp)
            )
            Text(
                number.toString(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = colors.onBrand,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(DealSize.spinner)
                    .clip(CircleShape)
                    .background(colors.accent)
            )
        }
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.ink,
            textAlign = TextAlign.Center
        )
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.muted,
            textAlign = TextAlign.Center
        )
    }
}

@DealPreviews
@Composable
private fun StepCardPreview() {
    DealPreviewSurface {
        StepCard(
            number = 1,
            icon = DealIcons.FileText,
            title = "قولنا وحدتك وعاوز إيه",
            text = "اللي دفعته وقسطك، والمنطقة والنوع"
        )
    }
}
