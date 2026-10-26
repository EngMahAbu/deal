package com.korashigroup.deal.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

private val LightColorScheme = lightColorScheme(
    primary = Brand,
    onPrimary = SurfaceWhite,
    primaryContainer = BrandSoft,
    onPrimaryContainer = BrandInk,
    secondary = Accent,
    onSecondary = SurfaceWhite,
    secondaryContainer = AccentSoft,
    onSecondaryContainer = AccentInk,
    tertiary = Sand,
    onTertiary = Ink,
    tertiaryContainer = SandSoft,
    background = Paper,
    onBackground = Ink,
    surface = SurfaceWhite,
    onSurface = Ink,
    surfaceVariant = Field,
    onSurfaceVariant = InkSoft,
    outline = FieldBorder,
    outlineVariant = Line,
    error = Danger,
    onError = SurfaceWhite,
    errorContainer = DangerSoft,
    onErrorContainer = Danger
)

private val DarkColorScheme = darkColorScheme(
    primary = BrandSoft,
    onPrimary = BrandInk,
    primaryContainer = BrandHover,
    onPrimaryContainer = BrandSoft,
    secondary = AccentLight,
    onSecondary = Ink,
    secondaryContainer = AccentInk,
    onSecondaryContainer = SurfaceWhite,
    tertiary = Sand,
    onTertiary = Ink,
    tertiaryContainer = SandSoft,
    background = PaperDark,
    onBackground = InkDark,
    surface = SurfaceDark,
    onSurface = InkDark,
    surfaceVariant = FieldDark,
    onSurfaceVariant = InkSoftDark,
    outline = LineStrongDark,
    outlineVariant = LineDark,
    error = Danger,
    onError = SurfaceWhite,
    errorContainer = DangerSoft,
    onErrorContainer = Danger
)

/** DEAL theme. Dynamic colour is off on purpose: the brand palette must look the same on every device. */
@Composable
fun DealTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalDealColors provides if (darkTheme) DarkDealColors else LightDealColors
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = DealTypography,
            shapes = DealShapes,
            content = content
        )
    }
}

/** Access to DEAL tokens that Material has no slot for, e.g. `DealTheme.colors.successSoft`. */
object DealTheme {
    val colors: DealColors
        @Composable
        @ReadOnlyComposable
        get() = LocalDealColors.current
}
