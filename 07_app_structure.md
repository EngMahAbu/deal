# 07 — App structure (screens and navigation)

> Status: **2026-10-27**, matches `development` after M2 slice `feature/unit-detail` (iOS layout: Home, Sell, Swap, Buy, Account tabs, app header, support buttons).
> Source: the code in `navigation/` (`DealRoutes.kt`, `DealNavHost.kt`, `DealApp.kt`, `TopLevelDestination.kt`, `DealHeader.kt`, `SupportButtons.kt`) and `03_features_and_navigation.md`.
> The owner's iOS app screenshots are the visual reference for every screen (owner rule, 2026-10-27). When you add, rename or rewire a screen, update this file in the same slice.

## 1. How the UI is put together

```
MainActivity (@AndroidEntryPoint, edge to edge)
└── DealTheme
    └── DealApp                     Scaffold: paper background, bottom inset only
        ├── DealHeader              on tab screens only: logo, bell, account avatar, menu
        ├── DealBottomBar           on tab screens only
        ├── SupportButtons          on tab screens only: WhatsApp (start), support call dialog (end)
        └── DealNavHost             one NavHost, start = HomeRoute
            ├── 5 tab screens
            ├── detail screens      (menu, offers, unit, offer, received offers, sell request, lookups debug)
            ├── account sub-screens (favourites, notifications, settings, terms, my sell requests)
            └── AuthGraph           nested graph, start = LoginRoute
```

- There is one activity and one `NavHost`. No fragments, no second activity.
- Routes are type-safe `@Serializable` objects in `navigation/DealRoutes.kt`. Doc 03 still shows the older string routes (`"unit/{unitId}"`). The code is the reference for names. Doc 03's paths are kept only as the meaning of each screen.
- On tab screens `DealHeader` draws the status bar inset and `DealApp` consumes it, so a tab screen's own `DealTopBar` (its page title, e.g. "Buy") sits right under the header. Pushed screens get the whole screen and their `DealTopBar` handles the status bar.
- The header, bottom bar and support buttons appear when the current destination is one of the five tabs (`topLevelDestination()` in `DealApp.kt`). Any screen pushed on top of a tab hides them, except Unit detail: as on iOS it keeps them, with the tab it was opened from still selected (`DealApp` remembers the last tab shown). Its own top bar reads "‹ <that tab>".
- Header actions: bell → `NotificationsRoute`, avatar → Account tab, menu → `MenuRoute` (full-screen app drawer, `feature/menu`). The logo is a temporary word mark until the owner sends the logo file.
- Support buttons: chat opens `https://wa.me/<number>`, headset opens a dialog with the hotline and a call button (`tel:`). Numbers live in `core/util/SupportContacts.kt`.

## 2. Navigation map

```mermaid
graph TD
    APP["DealApp"] --> HOME
    APP --> HEADER["DealHeader"]

    subgraph Tabs["Bottom bar tabs"]
        HOME["Home<br/>HomeRoute"]
        SELL["Sell<br/>SellRoute"]
        SWAP["Swap<br/>SwapRoute"]
        BUY["Buy (search)<br/>BuyRoute"]
        ACCOUNT["Account<br/>AccountRoute"]
    end

    HEADER --> MENU["Menu (app drawer)<br/>MenuRoute"]
    HEADER --> NOTIF
    HEADER --> ACCOUNT

    BUY --> UNIT["Unit detail<br/>UnitDetailRoute(unitId)"]
    HOME --> UNIT
    UNIT --> VERIFY
    UNIT --> OFFERS
    UNIT --> SELL
    BUY --> SELL
    HOME --> RULES["Your protection (Buy / Sell / Swap rules)<br/>ProtectionRoute(tab)"]
    HOME --> VERIFY["Verify a unit<br/>VerifyUnitRoute"]
    HOME --> BUY
    ACCOUNT --> OFFERS["Offers<br/>OffersRoute"]
    SELL --> SELLREQ["Sell request<br/>SellRequestRoute"]

    MENU --> FAV
    MENU --> RULES
    MENU --> AUTH
    OFFERS --> UNIT

    ACCOUNT --> AUTH
    ACCOUNT --> FAV["Favourites<br/>FavouritesRoute"]
    ACCOUNT --> NOTIF["Notifications<br/>NotificationsRoute"]
    ACCOUNT --> MYSELL["My sell requests<br/>MySellRequestsRoute"]
    ACCOUNT --> TERMS["Terms<br/>TermsRoute"]

    subgraph AUTH["AuthGraph (nested)"]
        LOGIN["Login<br/>LoginRoute"]
        REGISTER["Register<br/>RegisterRoute"]
        OTP["Verify OTP<br/>VerifyOtpRoute(phone)"]
        RESET["Reset password<br/>ResetPasswordRoute"]
        LOGIN --> REGISTER
        LOGIN --> RESET
        LOGIN -. "M3" .-> OTP
    end
```

Solid arrows exist in the code today (as placeholder buttons). Dotted arrows are planned or temporary.

## 3. Screen inventory

All screens except the lookups debug screen are `PlaceholderScreen`s today. The "Built in" column is the milestone in `06_milestones.md` that replaces the placeholder. Labels are the string resources the screen title uses.

### 3.1 Tabs (bottom bar, in reading order; the bar mirrors in RTL)

| Tab | Route | Label (ar / en) | Icon | Leads to today | Doc 03 | Built in |
|---|---|---|---|---|---|---|
| Home | `HomeRoute` | الرئيسية / Home | `DealIcons.Home` | Buy tab (closing card), Seller rules, Buyer rules, Verify a unit. Real screen (`feature/home`), with top tabs Buy / Sell my unit / Swap my unit | 3.1 | M2 (Buy, Sell and Swap tabs built) |
| Sell | `SellRoute` | بيع / Sell | `DealIcons.Tag` | WhatsApp ("Don't want to fill the form?"). Signed-in only: every way into the tab goes through `openTab` in `DealApp`, which opens sign-in first and then the tab; signing out on it moves to Home. Real screen (`feature/sell`, iOS IMG_0947–0950): intro, selling points, arrears note, the four-step form inline (all four steps and sending built: Your details, The unit with its developer, compound, neighbourhood and delivery date sheets, The money, and Photos & papers with the photo and document pickers and the three rules), then "We got your request" with the request number, Copy number, Track your request (MySellRequestsRoute) and Done (new form). Server drafts persist on Next. All rules opens Your protection (seller), Terms and Privacy policy open TermsRoute. What you'll get back fills in from the money step, What you'll get back, What happens next | 3.4 | M6 & Slice 9 (auth gating, server drafts, 3-rule agreement, tracker sync) |
| Swap | `SwapRoute` | بدّل / Swap | `DealIcons.Repeat` | Unit detail, sign-in (favourite). Signed-in only: every way into the tab goes through `openTab` in `DealApp`, which opens sign-in first and then the tab; signing out on it moves to Home. Real screen (`feature/swap`): intro, steps, Your unit, What do you want instead?, swappable units with the difference and monthly change. "Request this swap" sheet (`POST /api/inquiries/swap`, sign-in first) and "Swap request received" | 3.3 | M7 (built) |
| Buy | `BuyRoute` | اشتري / Buy | `DealIcons.Search` | Unit detail, Sell tab ("Have a unit to sell?"), Login (a heart tapped while signed out). Signed-in only: every way into the tab goes through `openTab` in `DealApp`, which opens sign-in first and then the tab; signing out on it moves to Home. Real screen (`feature/units/ui/buy`); takes searches from Home through `BuySearchRequests`. The Filter button opens a bottom sheet (`BuyFilterSheet`, no route) | 3.2 | M2 (list and filter sheet built) |
| Account | `AccountRoute` | حسابي / Account | `DealIcons.ClipboardList` | My account (`AccountScreen`). Signed out: Log in (AuthGraph). Signed in: My sell requests (tile, request code, rows with stage badge, compound, date and You'll get, Details % bar, note "These are the requests sent from this device"); the Sell tab's Track your request opens this tab, Favourites (Saved), `CompareRoute` (في المقارنة / Comparing), Offers, Sell tab (List a unit). Signed out it shows the sign-in card above the same tiles and sections (iOS IMG_1081). Header: the user's initial when signed in, a sign-in button (opens AuthGraph) when signed out | 3.8 | M3 (built) |

### 3.2 Pushed screens (no bottom bar, back arrow in the top bar)

| Screen | Route (arguments) | Opened from | Doc 03 | Built in |
|---|---|---|---|---|
| Menu (full-screen app drawer) | `MenuRoute` | Header menu button | iOS IMG_0928–0930, IMG_1143 | Built (`feature/menu/ui`): account card with Log out (or Sign in with your mobile), rows Home, List your unit, Swap, Buy (tabs), Your protection, Contact (`ContactRoute`), Market comparisons, Offers & negotiation, Saved, My account (Account tab), FAQ, About us, then WhatsApp us. The row list is complete (owner, 2026-10-28); unbuilt rows open placeholders. The row of the tab it was opened from is highlighted; every row closes the drawer first. The language pill switches Arabic/English and restarts the screen. |
| Offers | `OffersRoute(offerId: String? = null, received: Boolean = false)` | Drawer (Offers & negotiation), Account Offers card, unit detail (its Offers row; the offer panel's "All my offers" opens that offer, the owner's "Offers on your unit" opens the received tab), a notification (opens with that offer's card open) | 3.5, iOS IMG_1019–1020, website Offers page (`Jw`, owner 2026-10-29) | Built (`feature/offers`): intro, My offers / Offers on my unit tabs (orange count of offers waiting on you), cards sorted your-turn first with photo, title, code, buyer label, status, time left and price. Tapping a card opens the negotiation inside it (no separate page, as on the website): asking price, fee, moves left, history bubbles, agreed note, and the moves from the server's `actions` (accept / reject / withdraw ask to confirm, counter / raise open a price slider within `nextMin`..`nextMax`). Open the unit leads to Unit detail. Lists refresh on resume and every minute while in front |
| Unit detail | `UnitDetailRoute(unitId: String)` | Buy, Home, similar units (later: favourites, deep links). Real screen (`feature/units/ui/detail`). Leads to: Login (Save or a similar card's heart while signed out, or Book viewing while signed out), Verify a unit, Sell tab ("Own a unit and can't keep up?"), Offers, another unit, Thanks screen (`ThanksRoute`, kind viewing, with the unit id) after a viewing is booked; Book a free viewing opens the viewing booking modal (`ViewingBookingBottomSheet`), while WhatsApp opens WhatsApp. On negotiable units an offer panel sits under the price card (`feature/offers/ui/unit`, handed in by `DealNavHost`, website `s5`): "Price not right for you?" → Negotiate the price (Login first when signed out) → the make-offer form; your own offer's negotiation; or, for the owner, the open-offer count | 3.3 | M2 (built), offer panel M5, viewing booking & thanks Slice 8 |
| Sell request (multi-step form) | `SellRequestRoute` | Sell | 3.4 | M6 |
| Market comparisons | `ComparisonsRoute` | Drawer. Leads to Unit detail, Buy tab | iOS IMG_1010–1018 | Built (`feature/comparisons`): six ready-made comparisons of four live units each (website rules, picked on the phone from all units), unit cards, one card per fact with "Best", Browse units opens the Buy tab. Full screen with a Close bar (a sheet on iOS). The Account tile count is the number of comparisons (6) |
| Unit comparison (interactive) | `CompareRoute` | Floating pill (`قارن (N)`), Account tile ("في المقارنة"). Leads to: Unit detail, Buy tab | website `/compare` (`P5`) | Slice 7: Real screen (`feature/comparisons/ui/custom`): side-by-side comparison table (Price, Paid now, Remaining, Monthly, Area, Bedrooms, Finishing, Delivery, Savings, Contract reviewed, No penalties) with best unit highlight, remove unit X button per column, '+ Add unit' search bottom sheet, Clear all, Empty state. Compare tray persisted in DataStore |
| FAQ | `FaqRoute` | Drawer | iOS IMG_1022–1028 | Built (`feature/faq/ui`): Close bar, "Common questions" and the seven iOS questions as cards that open one at a time. Fixed text from the website (no backend endpoint); the website's fee and backing-out questions are left out, like iOS |
| About us (احنا مين) | `AboutRoute` | Drawer. Leads to Sell, Buy and Swap tabs (What do we do? cards), Your protection (Read the full rules), WhatsApp, hotline | iOS IMG_1029–1035 | Built (`feature/about/ui`): intro with logo, The problem, What do we do?, What sets us apart?, Our promise to you, contact card. Full screen with a Close bar (a sheet on iOS) |
| Favourites (Saved) | `FavouritesRoute` | Account (Saved tile), drawer Saved row. Real screen (`feature/favorites/ui`). Leads to: Unit detail, Buy tab (Browse units); Close goes back | 3.10 | M4 (built) |
| Notifications | `NotificationsRoute` | Header bell (badge: unread notifications plus sell requests, website rule; polls every minute while the app is in front) | 3.9, iOS IMG_1149–1151 | Built (`feature/notifications`): Close bar, Mark all read when something is unread, offer notifications (unread dot, tap marks read and opens Offers with that offer open), then sell requests with their stage, code and date (tap opens `SellRequestDetailRoute`), "Nothing yet" card, signed-out card opens AuthGraph. Data in `core/data/notifications`, shared with the header badge |
| My sell requests | `MySellRequestsRoute` | Account | 3.8 (`profile/my-units`) | M4 |
| Sell request | `SellRequestDetailRoute(code)` | Account (a sell request row) | — | Real screen (`feature/sell/ui/request`, iOS IMG_1127–1131), read-only: header, details progress with the five parts, photos, documents, Where is my request?, You'll receive. Editing the parts, adding photos and deleting documents to come |
| Terms and privacy | `TermsRoute` | Account, Sell tab | 3.8 | M4 |
| Your protection (ضمان حقك / حقوقك والتزاماتك) | `ProtectionRoute(buyer, tab)` | Home safety section on the Sell and Swap tabs (Seller rules → Sell tab, Buyer rules → Buy tab; Home > Buy has none since 2026-11-09), Menu ("حقوقك والتزاماتك" → Buy tab). Leads to Promise details, Sell tab, Buy tab, Swap tab, WhatsApp | website `rules` page (`x5`) | Slice 3: 3 top tabs (Buy, Sell, Swap), golden rules cards, numbered rules, promise of sale details, forbidden items, transfer day timeline |
| Promise of sale details (تفاصيل عقد وعد البيع) | `PromiseRoute(tab)` | Your protection ("تفاصيل عقد وعد البيع" button). Leads to Your protection ("حقوقك والتزاماتك"), WhatsApp | website `promise` page (`b5`) | Built (`feature/protection/ui`): 3 top tabs (Buy, Sell, Swap), 4 sections (Contract details, Commitments with transfer stages/steps, Cancellation policy, Promise rules), Rights & duties and WhatsApp buttons |
| Free statement request | `StatementRequestRoute` | Home > Sell ("Free statement", "Get my statement") | website `/statement` (`I5`/`Hm`/`O5`) | Real screen (`feature/statement/ui`): hero value proposition, instant estimator comparing cancellation loss vs cash-in-hand, auth guard, 4-step form with document upload, and success view with next steps timeline |
| Verify a unit | `VerifyUnitRoute(code: String? = null)` | Home (Buy: buying rules section; Sell and Swap: safety section), Unit detail ("Verify" button) | website `/verify` | Real screen (`feature/verify/ui`): code input (LTR, uppercase auto-format), verified summary card, checks list, open unit button, unverified/not-found card with support dialer, trust pillars |
| Contact us | `ContactRoute` | Drawer (Contact row) | website `/contact` (`D5`) | Real screen (`feature/contact/ui`): hero intro, hotline, WhatsApp, email cards, headquarters & hours card with About link, 4-topic message form with validation, and success screen |
| Thanks / Confirmation | `ThanksRoute(kind: String, inquiryId: String?, referenceCode: String?, unitId: String?)` | Unit detail (viewing booked), Contact (message sent), Free statement (request sent), Buy (search alert saved). Contact and Statement replace themselves with it, so Back skips the sent form. Sell and Swap keep their own iOS "sent" views | website `#thanks/:kind` (component `R5`) | `feature/inquiries/ui`: `ThanksViewModel` loads the unit (viewing, swap) and three similar units (viewing). Check badge, title and subtitle per kind (sell, statement, viewing, swap, contact, alert); sell request number card with copy; viewing cash-breakdown card (cash now, 1.25% fee, instalment, left to the developer, arrears, total) with unit facts and "Open the unit page"; swap unit card; keys photo (sell, statement, swap); "What happens next" (4 or 5 steps; none for contact and alert); buttons per kind (Keep browsing / Want to list it now? / Home / Complete your unit details + Or swap it instead?) and "In a hurry? WhatsApp us"; "You might also like" for a viewing. Leads to: Buy, Sell, Swap, Home or Account tab, Unit detail |
| Lookups debug (temporary) | `LookupsDebugRoute` | Nothing since the real drawer (2026-10-28) | — | M1; remove before release |

`unitId` is a `String` because the API accepts a numeric id or a public code (`GET /api/units/{idOrCode}`).

### 3.3 Auth graph (`AuthGraph`, start `LoginRoute`)

| Screen | Route | Opened from | Doc 03 | Built in |
|---|---|---|---|---|
| Login | `LoginRoute` | Account (later: auth guard on any protected action). Close X and a successful sign-in pop the whole `AuthGraph`; "Forgot password?" opens Reset password, "Create one" opens Register | 3.7 | M3 (built, iOS IMG_1078) |
| Register | `RegisterRoute` | Login ("Create one"). Two steps in one screen: Create account (name, mobile, password twice) then Confirm your number (texted code, 60s resend). Back arrow or system back on the code step returns to the details; "Log in" goes back to Login; Close X and a successful sign-up pop the whole `AuthGraph` | 3.7 | M3 (built, iOS IMG_1080, IMG_1144–1148) |
| Verify OTP | `VerifyOtpRoute(phone: String)` | OTP login, once a phone is entered (sign-up keeps its code step inside Register) | 3.7 | M3 |
| Reset password | `ResetPasswordRoute` | Login | 3.7 | M3 |

Account navigates to `AuthGraph`, not to `LoginRoute` directly, so the auth flow can be popped as one unit after a successful login.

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
| Language toggle, contact us, logout | 3.8 | M4, actions on Account (not routes) |
| Public "verify a unit" screen | — (06 M7) | M7 |
