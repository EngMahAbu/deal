# 02 — UI Components Catalog

> **Project**: DEAL (ديل) — Real Estate Resale Platform  
> **Target**: Jetpack Compose — stateless `@Composable` functions  
> **Source**: Tailwind CSS classes & JS bundle from `https://aqarnew-1.ai.studio/#`

---

## 1. Buttons

### 1.1 Button Variants

| Variant | Class | Background | Text | Border | Hover |
|---------|-------|-----------|------|--------|-------|
| **Primary** | `.btn-primary` | `Brand` (#1E3A5F) | White | None | `BrandHover` (#2A4D78) |
| **Accent** | `.btn-accent` | `Accent` (#CC4E08) | White | None | `AccentInk` (#E05D0A) |
| **Ghost** | `.btn-ghost` | `Surface` (#FFF) | `Ink` (#121210) | 1px `LineStrong` | Border → `InkSoft` |
| **Base** | `.btn` | Transparent | Inherited | None | — |

### 1.2 Button Specs (All variants share)

```
Height:         56dp  (14 × 4dp spacing)
Border Radius:  12dp  (--radius-xl)
Padding H:      32dp  (8 × 4dp)
Gap (icon+text): 10dp  (2.5 × 4dp)
Font Size:      17sp
Font Weight:    Bold (700)
```

### 1.3 Button States

| State | Effect |
|-------|--------|
| **Default** | Base appearance |
| **Pressed** | `scale(0.98)` — 150ms ease |
| **Hovered** | `scale(1.04)` — 150ms ease (desktop) |
| **Disabled** | `opacity: 0.5`, `cursor: not-allowed`, no scale |
| **Loading** | Show spinner, disable interaction |

### 1.4 Compose Signature

```kotlin
@Composable
fun DealButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Primary,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
)

enum class ButtonVariant { Primary, Accent, Ghost }
```

---

## 2. Chips / Filter Tags

### 2.1 Chip Variants

| Variant | Class | Background | Border | Text |
|---------|-------|-----------|--------|------|
| **Off** (unselected) | `.chip-off` | `Surface` | 1px `FieldBorder` | `Ink` |
| **On** (selected) | `.chip-on` | `Brand` | 1px `Brand` | White |

### 2.2 Chip Specs

```
Height:         44dp mobile / 40dp desktop
Border Radius:  Full pill (999dp)
Padding H:      14dp (3.5 × 4dp)
Gap:            6dp  (1.5 × 4dp)
Font Size:      15sp (--text-sm)
Font Weight:    Medium (500)
White-space:    nowrap
```

### 2.3 Chip States

| State | Effect |
|-------|--------|
| Default (Off) | `FieldBorder` border |
| Hover (Off) | Border → `Brand` |
| Selected (On) | `Brand` fill, white text |

### 2.4 Compose Signature

```kotlin
@Composable
fun DealFilterChip(
    label: String,
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    count: Int? = null,        // optional count badge
)
```

---

## 3. Cards

### 3.1 Base Card

```
Border Radius:  16dp (--radius-card)
Border:         1px solid Line (#E7E5DF)
Background:     Surface (#FFFFFF)
Shadow:         shadow-soft → 0 1px 2px rgba(18,18,16, 0.04)
```

### 3.2 Property / Unit Card

The main listing card showing a resale unit.

```
┌─────────────────────────────┐
│  ┌───────────────────────┐  │
│  │      IMAGE            │  │  ← 16:10 or 4:3 aspect ratio
│  │  ┌─────┐    ┌──────┐  │  │  ← Overlaid badges
│  │  │ HOT │    │ SWAP │  │  │
│  │  └─────┘    └──────┘  │  │
│  │            ♡ (fav)    │  │  ← Favourite button top-end
│  └───────────────────────┘  │
│  Compound Name              │  ← titleSmall, bold
│  Region • Developer         │  ← bodySmall, muted
│  ────────────────────────── │
│  💰 1,200,000 ج.م  (cash)  │  ← headlineSmall, accent-ink
│  📅 15,000 / شهري          │  ← bodyMedium, ink-soft
│  🛏 3 غرف  •  📐 150 م²    │  ← bodySmall, muted
│  ┌────────┐                 │
│  │ تفاصيل │                 │  ← Small ghost button or link
│  └────────┘                 │
└─────────────────────────────┘
```

### 3.3 Compose Signature

```kotlin
@Composable
fun UnitCard(
    unit: UnitUiModel,
    onFavoriteToggle: (String) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isFavorite: Boolean = false,
)

data class UnitUiModel(
    val id: String,
    val imageUrls: List<String>,
    val compound: String,
    val region: String,
    val developer: String,
    val cashPrice: Long,
    val monthlyInstallment: Long?,
    val installmentFrequency: String?,
    val bedrooms: Int?,
    val areaM2: Int?,
    val deliveryStatus: DeliveryStatus,
    val badges: List<UnitBadge>,
)
```

---

## 4. Input Fields

### 4.1 Text Field Specs

```
Height:         52dp (13 × 4dp)
Border Radius:  12dp (--radius-xl)
Border:         1px solid FieldBorder (#8F8B82)
Background:     Field (#FBFAF7)
Padding H:      16dp
Font Size:      15sp
Text Colour:    Ink (#121210)
Placeholder:    Ink @ 40% opacity
```

### 4.2 Field States

| State | Border | Background | Ring |
|-------|--------|------------|------|
| **Default** | `FieldBorder` (#8F8B82) | `Field` (#FBFAF7) | None |
| **Hover** | `Brand` @ 60% | `Field` | None |
| **Focused** | `Brand` (#1E3A5F) | `Surface` (#FFF) | 4px `Brand` @ 15% |
| **Error** | `Danger` (#B42318) | `Field` | 4px `Danger` @ 15% |
| **Disabled** | `Line` @ 50% | `Line` @ 20% | None |

### 4.3 Compose Signature

```kotlin
@Composable
fun DealTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    isError: Boolean = false,
    errorMessage: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
)
```

---

## 5. Labels

```
Font Size:      15sp (--text-sm)
Font Weight:    Medium (500)
Colour:         InkSoft (#3A3935)
Margin Bottom:  8dp
Display:        Block
```

---

## 6. Badges / Status Indicators

### 6.1 Badge Types

| Badge | Background | Text | Border | Usage |
|-------|-----------|------|--------|-------|
| **Verified** | `SuccessSoft` | `Success` (emerald) | 1px emerald @ 30% | Verified unit |
| **Hot / Featured** | `AccentSoft` | `Accent` | 1px accent @ 30% | Featured listing |
| **Swap Available** | `InfoSoft` (blue-100) | `Info` (blue-700) | 1px blue @ 30% | Open to swap |
| **Pending** | `WarningSoft` (amber-50) | `Warning` (amber-700) | 1px amber @ 30% | Under review |
| **Rejected** | `DangerSoft` | `Danger` | 1px danger @ 30% | Rejected offer |
| **Ready** | `SuccessSoft` | `Success` | — | Delivery ready |
| **New** | `Brand` | White | — | New listing |
| **Discount** | `AccentBright` gradient | White | — | Price reduced |

### 6.2 Badge Specs

```
Height:         22–28dp
Border Radius:  Full pill (999dp)
Padding H:      8–12dp
Font Size:      11–13sp
Font Weight:    Medium (500) or SemiBold (600)
```

### 6.3 Compose Signature

```kotlin
@Composable
fun DealBadge(
    text: String,
    type: BadgeType,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
)

enum class BadgeType {
    Verified, Hot, Swap, Pending, Rejected, Ready, New, Discount
}
```

---

## 7. Bottom Navigation Bar

### 7.1 Items (inferred from routes & functionality)

| Item | Icon | Label (AR) | Label (EN) | Route |
|------|------|-----------|-----------|-------|
| **Home** | House | الرئيسية | Home | `#home/` |
| **Search** | Search | بحث | Search | `#search` |
| **Sell** | PlusCircle | بيع | Sell | `#sell` |
| **Offers** | MessageSquare | العروض | Offers | `#offers/` |
| **Profile** | User | حسابي | Profile | `#profile` |

### 7.2 Bottom Bar Specs

```
Height:         ~64dp + safe area inset
Background:     Surface (#FFF) / SurfaceDark in dark mode
Border Top:     1px Line (#E7E5DF)
Blur:           backdrop-blur (8px) — frosted glass effect
Padding Bottom: env(safe-area-inset-bottom)
```

### 7.3 Nav Item States

| State | Icon Colour | Label Colour | Indicator |
|-------|------------|-------------|-----------|
| **Inactive** | `Muted` (#595852) | `Muted` | None |
| **Active** | `Brand` (#1E3A5F) | `Brand` | Filled icon variant |

---

## 8. Top App Bar

### 8.1 Specs

```
Height:         ~64dp
Background:     Paper/90 (#F7F5EF @ 90%) — with backdrop-blur
                or Surface/90 (#FFF @ 90%)
Position:       Sticky top, z-index: 50
```

### 8.2 Variants

| Variant | Content |
|---------|---------|
| **Home** | Logo + notification bell + language toggle |
| **Detail** | Back arrow (→ in RTL) + share button + favourite |
| **Form** | Back arrow + page title + step indicator |

---

## 9. Image Carousel / Gallery

### 9.1 Specs

```
Aspect Ratio:   16:10 or 4:3
Border Radius:  16dp (top corners on detail page, all on card)
Scroll:         Horizontal snap (snap-x snap-mandatory)
Indicators:     Dot pagination (4–5px dots)
Active Dot:     Brand or Accent, larger
Inactive Dot:   White @ 50% or Line
```

### 9.2 Compose Signature

```kotlin
@Composable
fun ImageCarousel(
    images: List<String>,
    modifier: Modifier = Modifier,
    aspectRatio: Float = 16f / 10f,
    showIndicators: Boolean = true,
    onImageClick: ((Int) -> Unit)? = null,
)
```

---

## 10. Dialogs / Modals

### 10.1 Bottom Sheet

```
Border Radius:  28dp (top corners only)
Background:     Surface (#FFFFFF)
Max Height:     85vh–92vh
Scrim:          Ink @ 40–60% (#121210 @ alpha)
Handle:         centered bar, 40×4dp, Line colour, rounded
Padding:        24dp horizontal, 16dp vertical
```

### 10.2 Center Dialog

```
Border Radius:  24dp
Background:     Surface
Max Width:      min(90%, 400dp)
Shadow:         shadow-2xl
Padding:        24dp
```

### 10.3 Compose Signature

```kotlin
@Composable
fun DealBottomSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
)

@Composable
fun DealDialog(
    visible: Boolean,
    onDismiss: () -> Unit,
    title: String,
    content: @Composable () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
)
```

---

## 11. Price Display

### 11.1 Cash Price (Primary)

```
Font:           headlineSmall (24sp) or titleLarge (20sp)
Weight:         Bold (700) or ExtraBold (800)
Colour:         AccentInk (#E05D0A) or Ink (#121210)
Format:         1,200,000 ج.م — tabular nums
Direction:      LTR numbers in RTL context
```

### 11.2 Monthly Installment (Secondary)

```
Font:           bodyMedium (15sp)
Weight:         Medium (500)
Colour:         InkSoft (#3A3935)
Format:         15,000 / شهري
```

### 11.3 Compose Signature

```kotlin
@Composable
fun PriceTag(
    amount: Long,
    currency: String = "ج.م",
    modifier: Modifier = Modifier,
    size: PriceSize = PriceSize.Medium,
    color: Color = DealTheme.colors.accentInk,
)

@Composable
fun InstallmentTag(
    amount: Long,
    frequency: String,     // شهري / ربع سنوي / سنوي
    modifier: Modifier = Modifier,
)
```

---

## 12. Empty & Loading States

### 12.1 Empty State

```
Layout:         Centered column
Icon:           64dp, Muted colour, themed illustration
Title:          titleMedium, Ink
Subtitle:       bodyMedium, Muted, text-center
Action:         Optional DealButton (Primary or Ghost)
Padding:        48dp vertical
```

### 12.2 Loading State

```
Skeleton:       Rounded rectangles with animate-pulse
                bg: Line (#E7E5DF), animating opacity 40%–100%
Spinner:        20dp, animate-spin, Brand colour, 1s linear infinite
Full Page:      Centered spinner + optional text
```

### 12.3 Error State

```
Icon:           AlertTriangle, Danger colour
Title:          "حدث خطأ" / "Something went wrong"
Subtitle:       Error message, Muted
Action:         "إعادة المحاولة" / "Retry" — Ghost button
Background:     DangerSoft tint (optional)
```

---

## 13. Dividers

| Type | Thickness | Colour |
|------|-----------|--------|
| Default | 1px | `Line` (#E7E5DF) |
| Strong | 1px | `LineStrong` (#D6D3CB) |
| Section | 1px | `Line` @ 60% |

---

## 14. Avatar / User Icon

```
Size:           40dp (default), 32dp (small), 48dp (large)
Shape:          Circle (rounded-full)
Border:         2px white (when overlapping)
Fallback:       Brand-soft bg + user initials in Brand colour
```

---

## 15. Notification Badge (Counter)

```
Size:           18–22dp min
Shape:          Pill
Background:     Danger (#B42318) or Accent
Text:           White, 10–11sp, bold
Position:       top: -4dp, end: -6dp (relative to parent icon)
```

---

## 16. Offer Negotiation Card

```
┌─────────────────────────────────────────┐
│ 🏷️ عرض  •  12:30 م                     │  ← Badge + timestamp
│                                          │
│ المشتري: عرض   ← 1,100,000 ج.م         │  ← Actor + action + price
│ ───────────────────────────────────────  │
│ البائع: رد بـ  ← 1,150,000 ج.م         │  ← Counter-offer
│ ───────────────────────────────────────  │
│ المشتري: رفع إلى ← 1,130,000 ج.م      │
│                                          │
│ ┌──────────┐  ┌──────────┐              │
│ │  قبول ✓  │  │  رفض ✗   │              │  ← Action buttons
│ └──────────┘  └──────────┘              │
│                                          │
│ ⏱ باقي 3 ساعات                         │  ← Expiry countdown
└─────────────────────────────────────────┘
```

---

## 17. Cancellation Calculator Widget

An interactive comparison tool showing:
- **Unit original price** (slider)
- **Amount paid so far** (slider)
- **If you cancel**: amount lost (deductions over 3–7 years)
- **If you sell through DEAL**: get your cash back now

Two columns comparing outcomes, with a share-to-WhatsApp CTA.
