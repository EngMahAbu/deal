# 03 — Features & Navigation

> **Project**: DEAL (ديل) — Real Estate Resale Platform  
> **Target**: Jetpack Compose Navigation (type-safe)  
> **Source**: JS bundle route analysis + CSS component classes from `https://aqarnew-1.ai.studio/#`

---

## 1. Navigation Graph Overview

```mermaid
graph TD
    A["App Entry"] --> B["Splash"]
    B --> C{"Authenticated?"}
    C -->|Yes| D["Main (BottomNav)"]
    C -->|No| D
    
    D --> H["Home"]
    D --> S["Search / Browse"]
    D --> SL["Sell"]
    D --> O["Offers"]
    D --> P["Profile"]
    
    H --> UD["Unit Detail"]
    S --> UD
    UD --> OF["Submit Offer"]
    UD --> IQ["Inquiry Sheet"]
    
    SL --> SR["Sell Request Form"]
    SR --> UP["Upload Docs"]
    
    O --> OD["Offer Detail / Negotiation"]
    O --> OR["Received Offers"]
    
    P --> FAV["Favourites"]
    P --> NT["Notifications"]
    P --> ST["Settings"]
    P --> TM["Terms & Privacy"]
    
    C -->|Auth Required| AUTH["Auth Flow"]
    AUTH --> LG["Login (OTP)"]
    AUTH --> RG["Register"]
    AUTH --> VF["Verify OTP"]
    AUTH --> RP["Reset Password"]
```

---

## 2. Route Definitions

### 2.1 Compose Navigation Routes

```kotlin
// Navigation.kt
sealed class DealRoute(val route: String) {
    // ── Auth (nested graph) ──
    object AuthGraph     : DealRoute("auth")
    object Login         : DealRoute("auth/login")
    object Register      : DealRoute("auth/register")
    object VerifyOtp     : DealRoute("auth/verify/{phone}") {
        fun create(phone: String) = "auth/verify/$phone"
    }
    object ResetPassword : DealRoute("auth/reset-password")

    // ── Main (bottom nav host) ──
    object MainGraph     : DealRoute("main")
    object Home          : DealRoute("home")
    object Search        : DealRoute("search")
    object Sell          : DealRoute("sell")
    object Offers        : DealRoute("offers")
    object Profile       : DealRoute("profile")

    // ── Detail Screens ──
    object UnitDetail    : DealRoute("unit/{unitId}") {
        fun create(unitId: String) = "unit/$unitId"
    }
    object OfferDetail   : DealRoute("offers/{offerId}") {
        fun create(offerId: String) = "offers/$offerId"
    }
    object ReceivedOffers : DealRoute("offers/received")

    // ── Sell Request ──
    object SellRequest   : DealRoute("sell/request")

    // ── Profile Sub-screens ──
    object Favourites    : DealRoute("profile/favourites")
    object Notifications : DealRoute("profile/notifications")
    object Settings      : DealRoute("profile/settings")
    object Terms         : DealRoute("profile/terms")
    object MySellRequests : DealRoute("profile/my-units")
}
```

### 2.2 Bottom Navigation Items

```kotlin
enum class BottomNavItem(
    val route: String,
    val labelAr: String,
    val labelEn: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
) {
    Home("home", "الرئيسية", "Home", Icons.Outlined.Home, Icons.Filled.Home),
    Search("search", "بحث", "Search", Icons.Outlined.Search, Icons.Filled.Search),
    Sell("sell", "بيع", "Sell", Icons.Outlined.AddCircle, Icons.Filled.AddCircle),
    Offers("offers", "العروض", "Offers", Icons.Outlined.Forum, Icons.Filled.Forum),
    Profile("profile", "حسابي", "Profile", Icons.Outlined.Person, Icons.Filled.Person),
}
```

---

## 3. Screen-by-Screen Feature Breakdown

### 3.1 Home Screen

**Route**: `home`  
**ViewModel**: `HomeViewModel`

#### Layout

| Section | Content | Order |
|---------|---------|-------|
| **Hero Banner** | Brand image, tagline, primary CTA ("ابدأ البيع") | 1 |
| **Search Bar** | Quick search input — navigates to Search screen | 2 |
| **Filter Chips** | Property type quick filters (شقة، فيلا، تاون هاوس، دوبلكس) | 3 |
| **Featured Units** | Horizontal scrollable list of `UnitCard` components | 4 |
| **Latest Units** | Vertical grid (2 cols mobile, 3 tablet) of `UnitCard` | 5 |
| **Why DEAL?** | Value proposition cards (fee structure, trust signals) | 6 |
| **Cancellation Calculator** | Interactive slider widget | 7 |
| **Contact / CTA** | Hotline, WhatsApp, business hours | 8 |

#### UI States

| State | Display |
|-------|---------|
| **Loading** | Skeleton shimmer for hero + card placeholders |
| **Content** | Full layout as described |
| **Error** | Error banner with retry button |
| **Empty** | "لا توجد وحدات حالياً" with illustration |

---

### 3.2 Search / Browse Screen

**Route**: `search`  
**ViewModel**: `SearchViewModel`

#### Layout

| Section | Content |
|---------|---------|
| **Search Input** | Text field with search icon, auto-focus |
| **Filter Bar** | Horizontal scroll of `DealFilterChip` — Region, Compound, Developer, Bedrooms, Price Range, Area Range, Delivery Status |
| **Active Filters** | Row of selected chips with clear button |
| **Results Count** | "تم العثور على 42 وحدة" |
| **Results Grid** | 1-col mobile, 2-col tablet, 3-col desktop grid of `UnitCard` |
| **Sort** | Dropdown — newest, cheapest, most expensive, area |

#### Filter Parameters

| Filter | Type | Values |
|--------|------|--------|
| `region` | Multi-select chip | Dynamic from API |
| `compound` | Multi-select chip | Dynamic, filtered by region |
| `developer` | Multi-select chip | Dynamic |
| `bedrooms` | Single-select chip | 1, 2, 3, 4, 5+ |
| `priceMin` / `priceMax` | Range slider | 0 – 10,000,000 |
| `areaMin` / `areaMax` | Range slider | 0 – 500 m² |
| `deliveryStatus` | Single-select | Ready, Under Construction |
| `type` | Multi-select chip | شقة، فيلا، تاون هاوس، دوبلكس |

#### UI States

| State | Display |
|-------|---------|
| **Loading** | Skeleton grid (6 card placeholders) |
| **Content** | Results grid with count |
| **Empty** | "لا توجد نتائج مطابقة" + clear filters CTA |
| **Error** | Error state with retry |

---

### 3.3 Unit Detail Screen

**Route**: `unit/{unitId}`  
**ViewModel**: `UnitDetailViewModel`

#### Layout

| Section | Content |
|---------|---------|
| **Image Gallery** | Full-width carousel, 16:10, swipe, dot indicators |
| **Badges Row** | Status badges (verified, hot, swap, delivery) |
| **Compound & Location** | Compound name, region, developer |
| **Price Block** | Cash price (large, accent), monthly installment, original contract price, market comparison |
| **Quick Facts** | Grid — bedrooms, area m², floor, delivery date |
| **Installment Breakdown** | Table — installment value, frequency, remaining years, total remaining |
| **Seller Discount** | If applicable: "البائع مستعد لتخفيض X عن المدفوع" |
| **Swap Section** | If swap-eligible: target type, swap description |
| **Verification Status** | Developer SOA matched, contract valid badges |
| **CTA Bar** | Sticky bottom — "أرسل عرض" (accent button), share, favourite |

#### Bottom Actions

| Action | Type | Auth Required |
|--------|------|--------------|
| **Submit Offer** | Accent Button → opens offer sheet | Yes |
| **Contact** | Ghost Button → inquiry sheet | No |
| **Swap Inquiry** | Text link → swap inquiry sheet | Yes |
| **Share** | Icon button → Web Share API / WhatsApp | No |
| **Favourite** | Icon button (heart toggle) | Yes |

#### UI States

| State | Display |
|-------|---------|
| **Loading** | Full page skeleton (image placeholder + text lines) |
| **Content** | Complete detail layout |
| **Error** | "الوحدة غير موجودة" or network error with retry |

---

### 3.4 Sell Request Screen

**Route**: `sell/request`  
**ViewModel**: `SellRequestViewModel`

#### Multi-Step Form

| Step | Fields | Validation |
|------|--------|------------|
| **1 — Unit Info** | Compound (dropdown), Region, Developer, Property Type, Bedrooms, Area m², Floor | All required |
| **2 — Pricing** | Original Contract Price, Amount Paid, Asking Price, Willing Discount, Current Market Estimate | Price > 0 |
| **3 — Installments** | Installment Value, Frequency (monthly/quarterly/annual), Remaining Years, Delivery Status, Delivery Date | If has installments |
| **4 — Documents** | Contract Pages (multi-image upload), Payment Schedule (file), Unit Photos (multi-image) | At least contract |
| **5 — Swap** | Open to swap? (toggle), Target unit type, Notes | Optional |
| **6 — Review** | Summary of all entered data, edit buttons per section | — |

#### Upload Component

```
Dropzone:       Dashed border, 2px, Line colour, rounded-xl
                "اسحب الملفات أو اضغط للرفع"
Active:         Border → Brand, bg Brand/5
Progress:       Linear progress bar, Brand colour
Error:          DangerSoft bg, error message
```

#### UI States

| State | Display |
|-------|---------|
| **Form** | Step indicator + current step form |
| **Uploading** | Progress bars per file, disable submit |
| **Submitting** | Full overlay spinner, "جاري الإرسال..." |
| **Success** | Success illustration + "تم إرسال طلبك" + CTA to view |
| **Error** | Error toast / inline field errors |

---

### 3.5 Offers Screen

**Route**: `offers`  
**ViewModel**: `OffersViewModel`

#### Layout

| Section | Content |
|---------|---------|
| **Tab Bar** | "العروض المرسلة" / "العروض المستلمة" |
| **Sent Offers List** | List of offer cards with unit thumbnail, price, status, last action |
| **Received Offers List** | Same layout but from seller perspective |

#### Offer Card Content

| Element | Data |
|---------|------|
| Unit thumbnail | Small image (96dp) |
| Compound | titleSmall |
| Offer price | headlineSmall, accent |
| Status badge | Accepted / Rejected / Pending / Expired / Countered |
| Last action | "المشتري: عرض 1,100,000" — bodySmall, muted |
| Timestamp | "منذ 3 ساعات" — bodySmall |
| Expiry | "باقي 5 ساعات" if active — warning colour |

#### UI States

| State | Display |
|-------|---------|
| **Loading** | Skeleton list (3 card placeholders) |
| **Content** | Offer cards list |
| **Empty (Sent)** | "لم ترسل أي عروض بعد" + browse CTA |
| **Empty (Received)** | "لا توجد عروض مستلمة" + list unit CTA |
| **Error** | Error state with retry |

---

### 3.6 Offer Detail / Negotiation Screen

**Route**: `offers/{offerId}`  
**ViewModel**: `OfferNegotiationViewModel`

#### Layout

| Section | Content |
|---------|---------|
| **Unit Summary** | Compact unit card (image, compound, price) |
| **Negotiation Timeline** | Vertical list of offer/counter/accept/reject events |
| **Each Event** | Actor badge + action + price + timestamp |
| **Action Bar** | Context-dependent buttons |

#### Action Bar (by state)

| My Role | Offer Status | Actions |
|---------|-------------|---------|
| Buyer | Waiting for seller | "سحب العرض" (Ghost) |
| Buyer | Counter received | "قبول" (Accent) + "رد بعرض" (Ghost) + "رفض" (Danger text) |
| Seller | Offer received | "قبول" (Accent) + "رد بعرض" (Ghost) + "رفض" (Danger text) |
| Seller | Waiting for buyer | "سحب" (Ghost) |
| Any | Accepted | "🎉 تم قبول العرض" — success banner |
| Any | Rejected/Withdrawn/Expired | Status banner, no actions |

---

### 3.7 Auth Screens

**Routes**: `auth/login`, `auth/register`, `auth/verify/{phone}`, `auth/reset-password`

#### Login

| Field | Type |
|-------|------|
| Phone number | DealTextField, phone keyboard |
| Password | DealTextField, password toggle |
| "نسيت كلمة المرور؟" | Text link → reset-password |
| "تسجيل حساب جديد" | Text link → register |
| Submit | btn-primary "دخول" |

#### Register

| Field | Type |
|-------|------|
| Full name | DealTextField |
| Phone number | DealTextField, phone keyboard |
| Password | DealTextField, password toggle, min length validation |
| Confirm password | DealTextField, match validation |
| Submit | btn-primary "تسجيل" |

#### OTP Verification

| Element | Detail |
|---------|--------|
| Title | "أدخل رمز التحقق" |
| Subtitle | "تم إرسال رمز إلى {phone}" |
| OTP input | 4–6 digit boxes, auto-advance |
| Resend | Timer countdown → "إعادة الإرسال" link |
| Submit | Auto-submit on complete or btn-primary |

---

### 3.8 Profile Screen

**Route**: `profile`  
**ViewModel**: `ProfileViewModel`

#### Layout

| Section | Content |
|---------|---------|
| **User Header** | Avatar + name + phone |
| **Menu Items** | List items with icons |

#### Menu Items

| Item | Icon | Route | Auth |
|------|------|-------|------|
| وحداتي (My Units) | Building | `profile/my-units` | Yes |
| المفضلة (Favourites) | Heart | `profile/favourites` | Yes |
| الإشعارات (Notifications) | Bell + count badge | `profile/notifications` | Yes |
| الشروط والأحكام (Terms) | FileText | `profile/terms` | No |
| تواصل معنا (Contact Us) | Phone | External (hotline) | No |
| تسجيل الخروج (Logout) | LogOut | — (action) | Yes |
| اللغة (Language) | Globe | Toggle AR/EN | No |

---

### 3.9 Notifications Screen

**Route**: `profile/notifications`  
**ViewModel**: `NotificationsViewModel`

| Element | Detail |
|---------|--------|
| "قراءة الكل" | Top-end link, marks all read |
| Notification item | Icon + title + body + timestamp + read/unread dot |
| Types | New offer, counter, accepted, rejected, unit verified, system |

---

### 3.10 Favourites Screen

**Route**: `profile/favourites`  
**ViewModel**: `FavouritesViewModel`

| State | Display |
|-------|---------|
| **Content** | Grid of `UnitCard` (same as search results) |
| **Empty** | Heart illustration + "لم تضف أي وحدات للمفضلة" + browse CTA |

---

## 4. UI State Architecture

### 4.1 Generic UiState

```kotlin
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Content<T>(val data: T) : UiState<T>
    data class Error(
        val message: String,
        val messageAr: String? = null,
        val retry: (() -> Unit)? = null,
    ) : UiState<Nothing>
    data object Empty : UiState<Nothing>
}
```

### 4.2 Per-Screen State Matrix

| Screen | Loading | Content | Empty | Error |
|--------|---------|---------|-------|-------|
| Home | Skeleton shimmer | Full sections | "No units" | Banner + retry |
| Search | Skeleton grid | Results + count | "No results" + clear | Toast + retry |
| Unit Detail | Full skeleton | Complete detail | "Not found" 404 | Error + retry |
| Sell Request | — | Multi-step form | — | Inline field errors |
| Offers (Sent) | Skeleton list | Offer cards | "No offers" | Error + retry |
| Offers (Received) | Skeleton list | Offer cards | "No received" | Error + retry |
| Offer Negotiation | Skeleton | Timeline | — | Error + retry |
| Profile | — | Menu list | — | — |
| Favourites | Skeleton grid | Unit cards | "No favourites" | Error + retry |
| Notifications | Skeleton list | Notification items | "No notifications" | Error + retry |
| Auth screens | — | Form | — | Inline errors |

---

## 5. Shared Patterns

### 5.1 Pull-to-Refresh

All list/grid screens support pull-to-refresh with a branded indicator.

### 5.2 Infinite Scroll / Pagination

Search results and offer lists paginate with:
- Loading indicator at bottom
- Auto-fetch next page at 80% scroll

### 5.3 Offline Handling

- Favourites synced locally (Room) and batched to server
- Draft sell request persisted in localStorage/DataStore
- Network error → error state with retry, cached data shown if available

### 5.4 Deep Linking

| Link Pattern | Route |
|-------------|-------|
| `deal://unit/{id}` | UnitDetail |
| `deal://offers` | Offers |
| `deal://sell` | Sell |
| Web: `https://.../#unit/{id}` | UnitDetail |

### 5.5 Auth Guard

Protected screens (Sell, Offers, Favourites, Profile sub-screens) check auth state:
- If not logged in → show auth bottom sheet or navigate to login
- After successful auth → return to intended destination
