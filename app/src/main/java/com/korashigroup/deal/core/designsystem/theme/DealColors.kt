package com.korashigroup.deal.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Semantic tokens that Material's ColorScheme has no slot for (soft tints, status colours, sand, lines). */
@Immutable
data class DealColors(
    val brand: Color,
    val brandHover: Color,
    val brandSoft: Color,
    val brandInk: Color,
    val accent: Color,
    val accentBright: Color,
    val accentInk: Color,
    val accentSoft: Color,
    val accentLight: Color,
    val paper: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val field: Color,
    val ink: Color,
    val inkSoft: Color,
    val muted: Color,
    val line: Color,
    val lineStrong: Color,
    val fieldBorder: Color,
    val sand: Color,
    val sandSoft: Color,
    val danger: Color,
    val dangerSoft: Color,
    val success: Color,
    val successSoft: Color,
    val warning: Color,
    val warningSoft: Color,
    val info: Color,
    val infoSoft: Color,
    val onBrand: Color
)

// Brand, accent and status colours keep their identity in dark mode; only surfaces, text and lines adapt (doc 01 section 6).
internal val LightDealColors = DealColors(
    brand = Brand,
    brandHover = BrandHover,
    brandSoft = BrandSoft,
    brandInk = BrandInk,
    accent = Accent,
    accentBright = AccentBright,
    accentInk = AccentInk,
    accentSoft = AccentSoft,
    accentLight = AccentLight,
    paper = Paper,
    surface = SurfaceWhite,
    surfaceElevated = SurfaceWhite,
    field = Field,
    ink = Ink,
    inkSoft = InkSoft,
    muted = Muted,
    line = Line,
    lineStrong = LineStrong,
    fieldBorder = FieldBorder,
    sand = Sand,
    sandSoft = SandSoft,
    danger = Danger,
    dangerSoft = DangerSoft,
    success = Success,
    successSoft = SuccessSoft,
    warning = Warning,
    warningSoft = WarningSoft,
    info = Info,
    infoSoft = InfoSoft,
    onBrand = SurfaceWhite
)

internal val DarkDealColors = LightDealColors.copy(
    paper = PaperDark,
    surface = SurfaceDark,
    surfaceElevated = SurfaceElevatedDark,
    field = FieldDark,
    ink = InkDark,
    inkSoft = InkSoftDark,
    muted = MutedDark,
    line = LineDark,
    lineStrong = LineStrongDark,
    fieldBorder = LineStrongDark
)

internal val LocalDealColors = staticCompositionLocalOf { LightDealColors }
