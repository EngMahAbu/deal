package com.korashigroup.deal.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration

/** The app language for picking server text: "en" when the UI is English, otherwise "ar" (the default). */
@Composable
@ReadOnlyComposable
fun appLanguage(): String {
    val language = LocalConfiguration.current.locales[0].language
    return if (language == "en") "en" else "ar"
}
