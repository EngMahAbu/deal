package com.korashigroup.deal.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.korashigroup.deal.R

// IBM Plex Sans Arabic (doc 01 section 2.1, SIL OFL, licence in assets/licenses). It also covers Latin, so English
// uses it too. The family stops at Bold (700): ExtraBold display styles render as Bold.
internal val DealFontFamily: FontFamily = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_light, FontWeight.Light),
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold)
)

private fun style(size: Float, lineHeight: Float, weight: FontWeight, letterSpacingEm: Float = 0f) =
    TextStyle(
        fontFamily = DealFontFamily,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        letterSpacing = letterSpacingEm.em
    )

/** Type scale from doc 01 section 2.2. Body text is Medium (500) on purpose, for Arabic readability. */
internal val DealTypography = Typography(
    displayLarge = style(72f, 72f, FontWeight.ExtraBold, -0.025f),
    displayMedium = style(60f, 60f, FontWeight.ExtraBold, -0.025f),
    displaySmall = style(48f, 48f, FontWeight.Bold, -0.025f),
    headlineLarge = style(36f, 40f, FontWeight.Bold, -0.025f),
    headlineMedium = style(30f, 36f, FontWeight.Bold, -0.025f),
    headlineSmall = style(24f, 32f, FontWeight.Bold, -0.01f),
    titleLarge = style(20f, 28f, FontWeight.SemiBold),
    titleMedium = style(18f, 28f, FontWeight.SemiBold),
    titleSmall = style(16f, 24f, FontWeight.SemiBold),
    bodyLarge = style(16f, 26.4f, FontWeight.Medium),
    bodyMedium = style(15f, 23.25f, FontWeight.Medium),
    bodySmall = style(13f, 18.85f, FontWeight.Medium),
    labelLarge = style(17f, 17f, FontWeight.Bold),
    labelMedium = style(15f, 23.25f, FontWeight.Medium),
    labelSmall = style(11f, 16f, FontWeight.Medium, 0.025f)
)

/** Tabular digits so prices and counters line up (doc 01 section 2.3). */
const val TABULAR_NUMBERS = "tnum"
