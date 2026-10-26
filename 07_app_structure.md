# 07 — App structure (screens and navigation)

> Status: **2026-10-26**, matches `development` after slice 1.4 (`feature/mvi-and-navigation`) plus the lookups debug screen from slice 1.5.
> Source: the code in `navigation/` (`DealRoutes.kt`, `DealNavHost.kt`, `DealApp.kt`, `TopLevelDestination.kt`) and `03_features_and_navigation.md`.
> When you add, rename or rewire a screen, update this file in the same slice.

## 1. How the UI is put together

```
MainActivity (@AndroidEntryPoint, edge to edge)
└── DealTheme
    └── DealApp                     Scaffold: paper background, bottom inset only
        ├── DealBottomBar           shown only while a tab screen is on top
        └── DealNavHost             one NavHost, start = HomeRoute
            ├── 5 tab screens
            ├── detail screens      (unit, offer, received offers, sell request, lookups debug)
            ├── profile sub-screens (favourites, notifications, settings, terms, my sell requests)
            └── AuthGraph           nested graph, start = LoginRoute
```

- There is one activity and one `NavHost`. No fragments, no second activity.
- Routes are type-safe `@Serializable` objects in `navigation/DealRoutes.kt`. Doc 03 still shows the older string routes (`"unit/{unitId}"`). The code is the reference for names. Doc 03's paths are kept only as the meaning of each screen.
- Every screen draws its own top bar (`DealTopBar`), which also handles the status bar inset. `DealApp` passes only the navigation bar inset to the content.
- The bottom bar appears when the current destination is one of the five tabs (`topLevelDestination()` in `DealApp.kt`). Any screen pushed on top of a tab hides it.

## 2. Navigation map

```mermaid
graph TD
    APP["DealApp"] --> HOME

    subgraph Tabs["Bottom bar tabs"]
        HOME["Home<br/>HomeRoute"]
        SEARCH["Search<br/>SearchRoute"]
        SELL["Sell<br/>SellRoute"]
        OFFERS["Offers<br/>OffersRoute"]
        PROFILE["Profile<br/>ProfileRoute"]
    end

    HOME --> UNIT["Unit detail<br/>UnitDetailRoute(unitId)"]
    HOME -. "M1 only" .-> LOOKUPS["Lookups debug<br/>LookupsDebugRoute"]
    SEARCH --> UNIT
    SELL --> SELLREQ["Sell request<br/>SellRequestRoute"]
    OFFERS --> OFFER["Offer detail<br/>OfferDetailRoute(offerId)"]
    OFFERS --> RECEIVED["Received offers<br/>ReceivedOffersRoute"]

    PROFILE --> AUTH
    PROFILE --> FAV["Favourites<br/>FavouritesRoute"]
    PROFILE --> NOTIF["Notifications<br/>NotificationsRoute"]
    PROFILE --> MYSELL["My sell requests<br/>MySellRequestsRoute"]
    PROFILE --> SETTINGS["Settings<br/>SettingsRoute"]
    PROFILE --> TERMS["Terms<br/>TermsRoute"]

    subgraph AUTH["AuthGraph (nested)"]
        LOGIN["Login<br/>LoginRoute"]
        REGISTER["Register<br/>RegisterRoute"]
        OTP["Verify OTP<br/>VerifyOtpRoute(phone)"]
        RESET["Reset password<br/>ResetPasswordRoute"]
        LOGIN --> REGISTER
        LOGIN --> RESET
        REGISTER -. "M3" .-> OTP
    end
```

Solid arrows exist in the code today (as placeholder buttons). Dotted arrows are planned or temporary.

## 3. Screen inventory

All screens except the lookups debug screen are `PlaceholderScreen`s today. The "Built in" column is the milestone in `06_milestones.md` that replaces the placeholder. Labels are the string resources the screen title uses.

### 3.1 Tabs (bottom bar, in reading order; the bar mirrors in RTL)

| Tab | Route | Label (ar / en) | Icon | Leads to today | Doc 03 | Built in |
|---|---|---|---|---|---|---|
| Home | `HomeRoute` | الرئيسية / Home | `DealIcons.Home` | Unit detail, Lookups debug | 3.1 | M2 |
| Search | `SearchRoute` | بحث / Search | `DealIcons.Search` | Unit detail | 3.2 | M2 |
| Sell | `SellRoute` | بيع / Sell | `DealIcons.PlusCircle` | Sell request | 3.4 | M6 |
| Offers | `OffersRoute` | العروض / Offers | `DealIcons.MessageSquare` | Offer detail, Received offers | 3.5 | M5 |
| Profile | `ProfileRoute` | حسابي / Profile | `DealIcons.User` | Login, Favourites, Notifications, My sell requests, Settings, Terms | 3.8 | M4 |

### 3.2 Pushed screens (no bottom bar, back arrow in the top bar)

| Screen | Route (arguments) | Opened from | Doc 03 | Built in |
|---|---|---|---|---|
| Unit detail | `UnitDetailRoute(unitId: String)` | Home, Search (later: favourites, deep links) | 3.3 | M2 |
| Offer detail / negotiation | `OfferDetailRoute(offerId: String)` | Offers | 3.6 | M5 |
| Received offers | `ReceivedOffersRoute` | Offers | 3.5 | M5 (may become a tab inside Offers) |
| Sell request (multi-step form) | `SellRequestRoute` | Sell | 3.4 | M6 |
| Favourites | `FavouritesRoute` | Profile | 3.10 | M4 |
| Notifications | `NotificationsRoute` | Profile | 3.9 | M4 |
| My sell requests | `MySellRequestsRoute` | Profile | 3.8 (`profile/my-units`) | M4 |
| Settings | `SettingsRoute` | Profile | 3.8 | M4 |
| Terms and privacy | `TermsRoute` | Profile | 3.8 | M4 |
| Lookups debug (temporary) | `LookupsDebugRoute` | Home | — | M1, removed when Home is built in M2 |

`unitId` is a `String` because the API accepts a numeric id or a public code (`GET /api/units/{idOrCode}`).

### 3.3 Auth graph (`AuthGraph`, start `LoginRoute`)

| Screen | Route | Opened from | Doc 03 | Built in |
|---|---|---|---|---|
| Login | `LoginRoute` | Profile (later: auth guard on any protected action) | 3.7 | M3 |
| Register | `RegisterRoute` | Login | 3.7 | M3 |
| Verify OTP | `VerifyOtpRoute(phone: String)` | Register / OTP login, once a phone is entered | 3.7 | M3 |
| Reset password | `ResetPasswordRoute` | Login | 3.7 | M3 |

Profile navigates to `AuthGraph`, not to `LoginRoute` directly, so the auth flow can be popped as one unit after a successful login.

## 4. Navigation behaviour

| Behaviour | How it works | Where |
|---|---|---|
| Switching tabs | `navigate(tab.route)` with `popUpTo(start) { saveState = true }`, `launchSingleTop`, `restoreState`. Each tab keeps its own back stack, restored when you return to it | `DealApp.kt` `navigateToTab` |
| Selected tab | The tab whose route class is in the current destination's hierarchy | `DealApp.kt` `topLevelDestination` |
| Back | `navigateUp()`. From a pushed screen it returns to the tab underneath. From a non-Home tab, system back returns to Home (the graph start), then exits | `DealNavHost.kt` |
| Rotation / process restore | Nav back stack and the selected tab survive (covered by `DealAppNavigationTest`) | — |
| Opening a screen | `DealNavHost` passes a single `navigate: (Any) -> Unit` and `back: () -> Unit` to screens. Screens never get the `NavController` | `DealNavHost.kt` |

Rule for real screens: a `XxxScreen` takes callbacks such as `onUnitClick: (String) -> Unit` and `onBack: () -> Unit`. The ViewModel emits a navigation `Effect`, the screen turns it into the callback, and `DealNavHost` maps the callback to a route. Only `DealNavHost` knows about routes.

## 5. Not built yet (from doc 03)

These are in doc 03 but have no route or code yet. Add them to `DealRoutes.kt` and this file when their milestone starts.

| Item | Doc 03 | Plan |
|---|---|---|
| Splash / start check | 1 | Android 12+ system splash; no route needed. Session check happens in M3 |
| Auth guard ("return to intended destination") | 5.5 | M3. Protected: Sell, Offers, Favourites, profile sub-screens, offer/favourite/swap actions on unit detail |
| Submit offer sheet | 3.3 | M5, bottom sheet on unit detail (not a route) |
| Inquiry / contact / swap sheets | 3.3 | M7, bottom sheets (not routes) |
| Document upload step | 1, 3.4 | M6, a step inside the sell request form |
| Deep links `deal://unit/{id}`, `deal://offers`, `deal://sell`, web unit links | 5.4 | M2 (unit), later for offers and sell; declared with `deepLinks` on the composable plus intent filters in the manifest |
| Language toggle, contact us, logout | 3.8 | M4, actions on Profile (not routes) |
| Public "verify a unit" screen | — (06 M7) | M7 |
