package com.korashigroup.deal.core.designsystem.icon

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.korashigroup.deal.R

/** Outlined, Lucide-style icons matching the website. Directional icons are auto-mirrored in RTL. */
object DealIcons {
    val ArrowBack: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_arrow_back)
    val AlertTriangle: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_alert_triangle)
    val Inbox: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_inbox)
}
