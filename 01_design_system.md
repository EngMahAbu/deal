# 01 — Design System

> **Project**: DEAL (ديل) — Real Estate Resale Platform  
> **Target**: Jetpack Compose Material 3 (Android)  
> **Source**: Tailwind CSS v4.3.3 bundle analysis from `https://aqarnew-1.ai.studio/#`

---

## 1. Colour Palette → `Color.kt`

### 1.1 Brand Colours

| Semantic Token | Hex | ARGB (Compose) | Usage |
|---------------|-----|-----------------|-------|
| `Brand` | `#1E3A5F` | `0xFF1E3A5F` | Primary buttons, links, active chips, focus rings, nav selected |
| `BrandHover` | `#2A4D78` | `0xFF2A4D78` | Pressed/hover state for brand elements |
| `BrandSoft` | `#E8EEF5` | `0xFFE8EEF5` | Brand tint backgrounds, selected chip bg, tag bg |
| `BrandInk` | `#162C47` | `0xFF162C47` | Dark brand text, gradient overlay anchors |

### 1.2 Accent Colours (CTA / Action)

| Semantic Token | Hex | ARGB | Usage |
|---------------|-----|------|-------|
| `Accent` | `#CC4E08` | `0xFFCC4E08` | Primary CTA buttons, offer badges, price highlights |
| `AccentBright` | `#F26A0A` | `0xFFF26A0A` | Vibrant accent, icon fills, gradient end |
| `AccentInk` | `#E05D0A` | `0xFFE05D0A` | Accent pressed/active state |
| `AccentSoft` | `#FDEEE3` | `0xFFFDEEE3` | Accent tint backgrounds (e.g. offer banner bg) |
| `AccentLight` | `#FF8A3D` | `0xFFFF8A3D` | Light accent borders, highlights |

### 1.3 Surface & Background

| Semantic Token | Hex | ARGB | Usage |
|---------------|-----|------|-------|
| `Paper` | `#F7F5EF` | `0xFFF7F5EF` | App scaffold background (warm cream) |
| `Surface` | `#FFFFFF` | `0xFFFFFFFF` | Cards, sheets, dialogs, input bg |
| `Field` | `#FBFAF7` | `0xFFFBFAF7` | Text field background (slightly off-white) |

### 1.4 Text / Ink

| Semantic Token | Hex | ARGB | Usage |
|---------------|-----|------|-------|
| `Ink` | `#121210` | `0xFF121210` | Primary text, headings |
| `InkSoft` | `#3A3935` | `0xFF3A3935` | Secondary text, labels, subtitles |
| `Muted` | `#595852` | `0xFF595852` | Tertiary text, placeholders, captions |

### 1.5 Lines & Borders

| Semantic Token | Hex | ARGB | Usage |
|---------------|-----|------|-------|
| `Line` | `#E7E5DF` | `0xFFE7E5DF` | Dividers, card borders, separators |
| `LineStrong` | `#D6D3CB` | `0xFFD6D3CB` | Emphasized borders, ghost button border |
| `FieldBorder` | `#8F8B82` | `0xFF8F8B82` | Input field default border, chip-off border |

### 1.6 Decorative (Sand / Warm Beige)

| Semantic Token | Hex | ARGB | Usage |
|---------------|-----|------|-------|
| `Sand` | `#E6DCCB` | `0xFFE6DCCB` | Decorative warm borders, section accents |
| `SandSoft` | `#EFE9DD` | `0xFFEFE9DD` | Lighter sand for large surface fills |

### 1.7 Semantic / Status Colours

| Semantic Token | Hex | ARGB | Usage |
|---------------|-----|------|-------|
| `Danger` | `#B42318` | `0xFFB42318` | Errors, destructive actions, rejection badges |
| `DangerSoft` | `#FDECEA` | `0xFFFDECEA` | Error backgrounds, destructive action tint |
| `Success` (Emerald500) | `#10B981` | `0xFF10B981` | Verified badges, success states, delivery ready |
| `SuccessSoft` (Emerald50) | `#ECFDF5` | `0xFFECFDF5` | Success tint background |
| `Warning` (Amber500) | `#F59E0B` | `0xFFF59E0B` | Pending states, caution badges |
| `WarningSoft` (Amber50) | `#FFFBEB` | `0xFFFFFBEB` | Warning tint background |
| `Info` (Blue600) | `#2563EB` | `0xFF2563EB` | Info badges, external links |
| `InfoSoft` (Blue100) | `#DBEAFE` | `0xFFDBEAFE` | Info tint background |

### 1.8 Dark Mode Palette

| Semantic Token | Hex (Dark) | Usage |
|---------------|------------|-------|
| `PaperDark` | `#0F172A` | Scaffold background |
| `SurfaceDark` | `#1E1E1E` | Cards, sheets |
| `SurfaceElevatedDark` | `#282A30` | Elevated cards, popovers |
| `FieldDark` | `#1F2127` | Input backgrounds |
| `LineDark` | `#2D2E32` | Borders, dividers |
| `LineStrongDark` | `#3A3B40` | Emphasized borders |
| `InkDark` | `#E0E2E6` | Primary text on dark |
| `InkSoftDark` | `#C0C4CC` | Secondary text on dark |
| `MutedDark` | `#8E8E93` | Muted text on dark |

### 1.9 Material 3 Mapping

```kotlin
// Color.kt
package com.deal.ui.theme

import androidx.compose.ui.graphics.Color

// ── Brand ──
val Brand          = Color(0xFF1E3A5F)
val BrandHover     = Color(0xFF2A4D78)
val BrandSoft      = Color(0xFFE8EEF5)
val BrandInk       = Color(0xFF162C47)

// ── Accent ──
val Accent         = Color(0xFFCC4E08)
val AccentBright   = Color(0xFFF26A0A)
val AccentInk      = Color(0xFFE05D0A)
val AccentSoft     = Color(0xFFFDEEE3)
val AccentLight    = Color(0xFFFF8A3D)

// ── Surface ──
val Paper          = Color(0xFFF7F5EF)
val Surface        = Color(0xFFFFFFFF)
val Field          = Color(0xFFFBFAF7)

// ── Ink / Text ──
val Ink            = Color(0xFF121210)
val InkSoft        = Color(0xFF3A3935)
val Muted          = Color(0xFF595852)

// ── Lines ──
val Line           = Color(0xFFE7E5DF)
val LineStrong     = Color(0xFFD6D3CB)
val FieldBorder    = Color(0xFF8F8B82)

// ── Sand ──
val Sand           = Color(0xFFE6DCCB)
val SandSoft       = Color(0xFFEFE9DD)

// ── Semantic ──
val Danger         = Color(0xFFB42318)
val DangerSoft     = Color(0xFFFDECEA)
val Success        = Color(0xFF10B981)
val SuccessSoft    = Color(0xFFECFDF5)
val Warning        = Color(0xFFF59E0B)
val WarningSoft    = Color(0xFFFFFBEB)
val Info           = Color(0xFF2563EB)
val InfoSoft       = Color(0xFFDBEAFE)

// ── Dark Mode ──
val PaperDark           = Color(0xFF0F172A)
val SurfaceDark         = Color(0xFF1E1E1E)
val SurfaceElevatedDark = Color(0xFF282A30)
val FieldDark           = Color(0xFF1F2127)
val LineDark            = Color(0xFF2D2E32)
val LineStrongDark      = Color(0xFF3A3B40)
val InkDark             = Color(0xFFE0E2E6)
val InkSoftDark         = Color(0xFFC0C4CC)
val MutedDark           = Color(0xFF8E8E93)
```

### 1.10 Material 3 `ColorScheme` Mapping

```kotlin
// Theme.kt — light scheme mapping
private val LightColorScheme = lightColorScheme(
    primary            = Brand,           // #1E3A5F
    onPrimary          = Color.White,
    primaryContainer   = BrandSoft,       // #E8EEF5
    onPrimaryContainer = BrandInk,        // #162C47
    secondary          = Accent,          // #CC4E08
    onSecondary        = Color.White,
    secondaryContainer = AccentSoft,      // #FDEEE3
    onSecondaryContainer = AccentInk,     // #E05D0A
    tertiary           = Sand,            // #E6DCCB
    onTertiary         = Ink,
    tertiaryContainer  = SandSoft,        // #EFE9DD
    background         = Paper,           // #F7F5EF
    onBackground       = Ink,             // #121210
    surface            = Surface,         // #FFFFFF
    onSurface          = Ink,
    surfaceVariant     = Field,           // #FBFAF7
    onSurfaceVariant   = InkSoft,         // #3A3935
    outline            = FieldBorder,     // #8F8B82
    outlineVariant     = Line,            // #E7E5DF
    error              = Danger,          // #B42318
    onError            = Color.White,
    errorContainer     = DangerSoft,      // #FDECEA
    onErrorContainer   = Danger,
)
```

---

## 2. Typography → `Type.kt`

### 2.1 Font Families

| Role | Font | Android Resource | Notes |
|------|------|-----------------|-------|
| **Primary (Sans)** | IBM Plex Sans Arabic | `R.font.ibm_plex_sans_arabic_*` | Arabic-first, used for all body text. Weight 500 is the body default. |
| **Display** | IBM Plex Sans Arabic | Same family | Used for `h1`, `h2` with `letter-spacing: -0.01em` |
| **Latin Fallback** | Plus Jakarta Sans | `R.font.plus_jakarta_sans_*` | For English/Latin strings |

> [!IMPORTANT]
> Body text defaults to weight **500 (Medium)**, not 400. This is intentional for Arabic readability at small sizes.

### 2.2 Type Scale

| M3 Style | Size | Line Height | Weight | Letter Spacing | Mapping |
|----------|------|-------------|--------|----------------|---------|
| `displayLarge` | 72px (4.5rem) | 1.0 | 800 (ExtraBold) | -0.025em | Hero display |
| `displayMedium` | 60px (3.75rem) | 1.0 | 800 | -0.025em | Large display |
| `displaySmall` | 48px (3rem) | 1.0 | 700 (Bold) | -0.025em | Display |
| `headlineLarge` | 36px (2.25rem) | 1.11 | 700 | -0.025em | Hero subheading |
| `headlineMedium` | 30px (1.875rem) | 1.2 | 700 | -0.025em | Page headings |
| `headlineSmall` | 24px (1.5rem) | 1.33 | 700 | -0.01em | Card titles |
| `titleLarge` | 20px (1.25rem) | 1.4 | 600 (SemiBold) | 0 | Section headings |
| `titleMedium` | 18px (1.125rem) | 1.56 | 600 | 0 | Large body title |
| `titleSmall` | 16px (1rem) | 1.5 | 600 | 0 | List item title |
| `bodyLarge` | 16px (1rem) | 1.65 | 500 (Medium) | 0 | Primary body |
| `bodyMedium` | 15px (0.9375rem) | 1.55 | 500 | 0 | Secondary body, labels |
| `bodySmall` | 13px (0.8125rem) | 1.45 | 500 | 0 | Captions, fine print |
| `labelLarge` | 17px | 1.0 | 700 | 0 | Button text |
| `labelMedium` | 15px (0.9375rem) | 1.55 | 500 | 0 | Chip text, input |
| `labelSmall` | 11px | 1.45 | 500 | 0.025em | Badges, tiny labels |

### 2.3 Arabic / RTL Font Rules

1. **IBM Plex Sans Arabic** is loaded with weights 300–800 from Google Fonts
2. Arabic numerals: use `fontFeatureSettings = "tnum"` for tabular (`.num` class maps to `tabular-nums`)
3. Line heights are **generous** (1.45–1.65) to accommodate Arabic diacritics
4. Letter spacing is **tight** for headings (`-0.025em`), **normal** for body, **wide** for uppercased labels
5. All text alignment uses **logical** properties: `TextAlign.Start` / `TextAlign.End` (never Left/Right)

```kotlin
// Type.kt
package com.deal.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val IbmPlexSansArabic = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_light,    FontWeight.Light),    // 300
    Font(R.font.ibm_plex_sans_arabic_regular,   FontWeight.Normal),   // 400
    Font(R.font.ibm_plex_sans_arabic_medium,    FontWeight.Medium),   // 500
    Font(R.font.ibm_plex_sans_arabic_semibold,  FontWeight.SemiBold), // 600
    Font(R.font.ibm_plex_sans_arabic_bold,      FontWeight.Bold),     // 700
    Font(R.font.ibm_plex_sans_arabic_extrabold, FontWeight.ExtraBold),// 800
)

val DealTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = IbmPlexSansArabic,
        fontWeight = FontWeight.ExtraBold,
        fontSize   = 72.sp,
        lineHeight = 72.sp,
        letterSpacing = (-0.025).em,
    ),
    headlineLarge = TextStyle(
        fontFamily = IbmPlexSansArabic,
        fontWeight = FontWeight.Bold,
        fontSize   = 36.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.025).em,
    ),
    headlineMedium = TextStyle(
        fontFamily = IbmPlexSansArabic,
        fontWeight = FontWeight.Bold,
        fontSize   = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.025).em,
    ),
    headlineSmall = TextStyle(
        fontFamily = IbmPlexSansArabic,
        fontWeight = FontWeight.Bold,
        fontSize   = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.01).em,
    ),
    titleLarge = TextStyle(
        fontFamily = IbmPlexSansArabic,
        fontWeight = FontWeight.SemiBold,
        fontSize   = 20.sp,
        lineHeight = 28.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = IbmPlexSansArabic,
        fontWeight = FontWeight.SemiBold,
        fontSize   = 18.sp,
        lineHeight = 28.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = IbmPlexSansArabic,
        fontWeight = FontWeight.SemiBold,
        fontSize   = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = IbmPlexSansArabic,
        fontWeight = FontWeight.Medium,   // 500 — Arabic default
        fontSize   = 16.sp,
        lineHeight = 26.4.sp,            // 1.65 ratio
    ),
    bodyMedium = TextStyle(
        fontFamily = IbmPlexSansArabic,
        fontWeight = FontWeight.Medium,
        fontSize   = 15.sp,
        lineHeight = 23.25.sp,           // 1.55 ratio
    ),
    bodySmall = TextStyle(
        fontFamily = IbmPlexSansArabic,
        fontWeight = FontWeight.Medium,
        fontSize   = 13.sp,
        lineHeight = 18.85.sp,           // 1.45 ratio
    ),
    labelLarge = TextStyle(
        fontFamily = IbmPlexSansArabic,
        fontWeight = FontWeight.Bold,
        fontSize   = 17.sp,
        lineHeight = 17.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = IbmPlexSansArabic,
        fontWeight = FontWeight.Medium,
        fontSize   = 15.sp,
        lineHeight = 23.25.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = IbmPlexSansArabic,
        fontWeight = FontWeight.Medium,
        fontSize   = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.025.em,
    ),
)
```

---

## 3. Spacing System

**Base unit**: `4dp` (0.25rem × 16)

```kotlin
// Spacing.kt
object DealSpacing {
    val xxxs  =  2.dp   // 0.5 × base
    val xxs   =  4.dp   // 1 × base
    val xs    =  6.dp   // 1.5 × base
    val sm    =  8.dp   // 2 × base
    val md    = 12.dp   // 3 × base
    val lg    = 16.dp   // 4 × base — standard card padding
    val xl    = 20.dp   // 5 × base
    val xxl   = 24.dp   // 6 × base
    val xxxl  = 32.dp   // 8 × base
    val huge  = 40.dp   // 10 × base
    val giant = 48.dp   // 12 × base
}
```

### Page Container Rules

| Breakpoint | Horizontal Padding | Max Width |
|-----------|-------------------|-----------|
| Mobile (< 640dp) | 16dp | Full width |
| Tablet (≥ 640dp) | 24dp | Full width |
| Desktop (≥ 1024dp) | 40dp | 1312dp (82rem) |

---

## 4. Corner Radii

```kotlin
// Shape.kt
object DealRadius {
    val sm    =  4.dp   // --radius-sm    — small elements, table cells
    val md    =  6.dp   // --radius-md    — minor rounding
    val lg    =  8.dp   // --radius-lg    — secondary buttons
    val xl    = 12.dp   // --radius-xl    — primary buttons, inputs, fields
    val xxl   = 16.dp   // --radius-2xl   — large cards, radius-card
    val xxxl  = 24.dp   // --radius-3xl   — bottom sheets
    val card  = 16.dp   // --radius-card  — standard card
    val pill  = 999.dp  // rounded-full   — chips, badges, avatars
}
```

```kotlin
// Shape.kt — Material 3 shapes
val DealShapes = Shapes(
    extraSmall = RoundedCornerShape(DealRadius.sm),   //  4dp
    small      = RoundedCornerShape(DealRadius.md),   //  6dp
    medium     = RoundedCornerShape(DealRadius.xl),   // 12dp — buttons, inputs
    large      = RoundedCornerShape(DealRadius.card), // 16dp — cards
    extraLarge = RoundedCornerShape(DealRadius.xxxl), // 24dp — sheets
)
```

---

## 5. Elevation / Shadows

| Level | Name | CSS | Android Equivalent | Usage |
|-------|------|-----|--------------------|-------|
| 0 | `shadow-soft` | `0 1px 2px rgba(18,18,16, 0.04)` | `tonalElevation = 0.dp`, custom | Default card at rest |
| 1 | `shadow-xs` | `0 1px 2px 0 rgba(0,0,0, 0.05)` | `elevation = 1.dp` | Subtle lift |
| 2 | `shadow-sm` | `0 1px 3px, 0 1px 2px -1px` | `elevation = 2.dp` | Standard cards |
| 3 | `shadow-md` | `0 4px 6px -1px, 0 2px 4px -2px` | `elevation = 4.dp` | Raised cards, FABs |
| 4 | `shadow-lg` | `0 10px 15px -3px, 0 4px 6px -4px` | `elevation = 8.dp` | Dropdowns, popovers |
| 5 | `shadow-xl` | `0 20px 25px -5px, 0 8px 10px -6px` | `elevation = 12.dp` | Dialogs, modals |
| 6 | `shadow-2xl` | `0 25px 50px -12px` | `elevation = 16.dp` | Full-page overlay |
| — | `shadow-lift` | `0 2px 4px, 0 20px 40px -20px` | Custom | Hero cards, floating CTAs |

---

## 6. Dark / Light Mode Rules

### Switching Logic

| Token | Light Value | Dark Value |
|-------|------------|------------|
| `background` | `Paper` (#F7F5EF) | `PaperDark` (#0F172A) |
| `surface` | `Surface` (#FFFFFF) | `SurfaceDark` (#1E1E1E) |
| `surfaceVariant` | `Field` (#FBFAF7) | `FieldDark` (#1F2127) |
| `onBackground` | `Ink` (#121210) | `InkDark` (#E0E2E6) |
| `onSurface` | `Ink` (#121210) | `InkDark` (#E0E2E6) |
| `onSurfaceVariant` | `InkSoft` (#3A3935) | `InkSoftDark` (#C0C4CC) |
| `outline` | `FieldBorder` (#8F8B82) | `LineStrongDark` (#3A3B40) |
| `outlineVariant` | `Line` (#E7E5DF) | `LineDark` (#2D2E32) |
| `primary` | `Brand` (#1E3A5F) | `BrandSoft` (#E8EEF5) |
| `onPrimary` | White | `BrandInk` (#162C47) |
| `secondary` | `Accent` (#CC4E08) | `AccentLight` (#FF8A3D) |

> [!NOTE]
> Brand and accent colours do NOT invert — they keep their identity. Only surfaces, text, and borders adapt. The warm cream `Paper` background switches to a cool dark navy `PaperDark`.

### Implementation

```kotlin
@Composable
fun DealTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    
    CompositionLocalProvider(
        LocalDealColors provides if (darkTheme) dealDarkColors() else dealLightColors(),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography  = DealTypography,
            shapes      = DealShapes,
            content     = content,
        )
    }
}
```

---

## 7. Animation & Motion

| Property | Value | Usage |
|----------|-------|-------|
| Default duration | `150ms` | All standard transitions |
| Default easing | `cubic-bezier(0.4, 0, 0.2, 1)` (Material standard) | General transitions |
| Exit easing | `cubic-bezier(0, 0, 0.2, 1)` | Elements leaving |
| Button hover scale | `1.04` | Button hover feedback |
| Button press scale | `0.98` | Button press feedback |
| Reduced motion | Scales disabled | Accessibility |

```kotlin
// Motion.kt
object DealMotion {
    val DefaultDuration = 150
    val DefaultEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
    val ExitEasing = CubicBezierEasing(0f, 0f, 0.2f, 1f)
    val ButtonPressScale = 0.98f
}
```

---

## 8. Breakpoints (Adaptive Layout)

| Name | Width | Window Size Class |
|------|-------|--------------------|
| Compact | < 640dp | `WindowWidthSizeClass.Compact` |
| Medium | 640–1023dp | `WindowWidthSizeClass.Medium` |
| Expanded | ≥ 1024dp | `WindowWidthSizeClass.Expanded` |

---

## 9. Iconography

| Aspect | Value |
|--------|-------|
| Style | Outlined / Lucide-style (inline SVG) |
| Default size | 20dp (`w-5 h-5`) |
| Small size | 16dp (`w-4 h-4`) |
| Large size | 24dp (`w-6 h-6`) |
| Stroke width | 2.2px |
| Colour | Inherits from parent (`fill: currentColor`) |
