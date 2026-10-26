package com.korashigroup.deal.core.designsystem.preview

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme

/** The four combinations every component and screen must preview: Arabic (RTL) and English (LTR), light and dark. */
@Preview(name = "AR light", locale = "ar")
@Preview(
    name = "AR dark",
    locale = "ar",
    uiMode =
        Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL
)
@Preview(name = "EN light", locale = "en")
@Preview(
    name = "EN dark",
    locale = "en",
    uiMode =
        Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL
)
annotation class DealPreviews

/** Wraps preview content in the theme and the paper background. */
@Composable
fun DealPreviewSurface(content: @Composable () -> Unit) {
    DealTheme {
        Box(Modifier.background(DealTheme.colors.paper).padding(DealSpacing.lg)) {
            content()
        }
    }
}
