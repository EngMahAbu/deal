# 08 — Project structure (files and folders)

> Status: **2026-10-27**, matches `development` after M2 slices `feature/units-data`, `feature/main-layout` , `feature/unit-card`, `feature/home-part1`, `feature/unit-filters`, `feature/home-part2`, `feature/buy-list`, `feature/unit-detail` and `feature/your-protection`.
> The rules behind this layout are in `AGENTS.md` sections 3 and 4. This file is the map: where each thing lives today and where new things go.
> When you add a folder or move a file, update this file in the same slice.

## 1. Repository root

```
deal/
├── AGENTS.md, CLAUDE.md          Agent rules (CLAUDE.md only imports AGENTS.md)
├── 00_ … 06_*.md                 Product, design, API and milestone docs (see AGENTS.md section 1)
├── 07_app_structure.md           Screens and navigation
├── 08_project_structure.md       This file
├── swagger.json                  Backend API spec (source of truth with doc 05)
├── .githooks/                    pre-commit, commit-msg (AGENTS.md section 9)
├── .editorconfig                 ktlint rules (android_studio style)
├── .gitignore, .gitattributes
├── build.gradle.kts              Root: plugin aliases, Spotless config, sets core.hooksPath on every sync
├── settings.gradle.kts           Repositories, single :app module
├── gradle.properties
├── gradle/libs.versions.toml     Version catalog: every dependency and plugin version lives here
├── gradle/wrapper/, gradlew*     Gradle wrapper
├── local.properties              Git-ignored: sdk.dir and secrets (test account). Never commit
└── app/                          The only module
```

## 2. The `app` module

```
app/
├── build.gradle.kts              SDK levels, BuildConfig.API_BASE_URL per build type, dependencies
├── proguard-rules.pro
└── src/
    ├── main/
    │   ├── AndroidManifest.xml
    │   ├── assets/licenses/      Third-party licences (IBM Plex Sans Arabic OFL)
    │   ├── java/com/korashigroup/deal/   All Kotlin code (section 3)
    │   └── res/                  Resources (section 4)
    ├── debug/                    Debug-only: HiltTestActivity + its manifest entry, the host for Hilt Robolectric UI tests
    ├── test/                     JVM unit tests + Robolectric (section 5)
    └── androidTest/              Instrumented tests (only the template test so far)
```

Kotlin sources sit under `src/main/java/` (the Android default); there is no separate `kotlin/` folder.

## 3. Kotlin packages (`com.korashigroup.deal`)

```
com.korashigroup.deal
├── DealApplication.kt            @HiltAndroidApp
├── MainActivity.kt               Single activity: edge to edge, DealTheme { DealApp() }
│
├── core/                         Shared by every feature. No feature code imports another feature
│   ├── designsystem/
│   │   ├── theme/                Tokens from doc 01: Color, DealColors, Type, Shape, DealSpacing, DealSize, DealMotion, Theme (DealTheme)
│   │   ├── component/            Shared composables from doc 02: DealButton, DealTextField, DealPhoneField (country code picker + number; use it for every phone field, state in `core/ui/PhoneInput`, countries in `core/model/PhoneCountry`), DealSelectField, DealFilterChip, DealBadge, DealTopBar, Loading, States (Empty/Error)
│   │   ├── icon/                 DealIcons (vector drawables in res/drawable)
│   │   └── preview/              @DealPreviews (LTR/RTL × light/dark) and DealPreviewSurface
│   ├── network/                  ApiResult, DataError, safeApiCall, PagedDto, interceptors (Accept-Language, auth), RedactingLogger, TokenStore, TokenAuthenticator (single-flight refresh on 401) + TokenRefresher
│   │   └── di/                   NetworkModule: Json, OkHttpClient (with the authenticator), Retrofit, and a bare @RefreshClient Retrofit used only for /api/auth/refresh
│   ├── data/                     Repositories that several features use, one folder each
│   │   ├── compare/                  CompareRepository (compareIds StateFlow, toggleCompare, add, remove, clearCompare) + Impl (DataStore), CompareModule. Shared: Home, Buy, unit detail, Account, DealApp floating pill
│   │   ├── favorites/            FavoritesApi, FavoritesRepository (savedIds that follow the session, getSavedUnits, toggle with instant flip and rollback) + Impl, FavoritesModule. Covers /api/me/favorites, /favorites/units, PUT/DELETE /favorites/{unitId}. Shared: Home, Buy, unit detail, Saved
│   │   ├── inquiries/            InquiriesApi, InquiryDtos, InquiriesRepository + Impl, InquiriesModule. Covers POST /api/inquiries (booking), /api/inquiries/contact, /api/inquiries/statement (multipart), /api/inquiries/alert, /api/inquiries/swap, and GET /api/me/inquiries. Shared: Unit detail booking, Contact, Free statement, Search alerts, Account
│   │   ├── lookups/              LookupsApi, LookupsDto, LookupsMappers, LookupsRepository (interface) + Impl, LookupsModule (Hilt). Covers /api/lookups and /api/locations/*
│   │   ├── notifications/        NotificationsApi (+ DTOs), NotificationsRepository (a shared `inbox` StateFlow, refresh, markRead, markAllRead, clear) + Impl and NotificationsModule. Covers /api/me/notifications (+ read, read-all) and the stage of /api/me/sell-requests. Shared: header badge (AppSessionViewModel polls it) and the Notifications screen
│   │   ├── session/              The signed-in session: AuthApi (login, register/start, register, logout, me) + RefreshApi, AuthDto, StoredSession (+ mappers), SessionStore (Tink-encrypted DataStore, the app's TokenStore; excluded from backup), SessionTokenRefresher, SessionRepository (currentUser, login, startRegistration, register, refreshCurrentUser, logout) + Impl, SessionModule. OTP and reset calls join AuthApi with their screens
│   │   ├── units/                UnitsApi, UnitDto, UnitsMappers, UnitsRepository (interface) + Impl, UnitsModule, BuySearchRequests (hands a search from Home to the Buy tab). Covers /api/units, /units/{idOrCode}, /units/{id}/similar. Shared: Home, Search, detail, later favourites and offers
│   │   └── verify/               VerifyApi, VerifyDto, VerifyRepository + Impl, VerifyModule. Covers GET /api/verify/{code}. Shared: Verify unit screen, unit detail verification check
│   ├── model/                    Shared domain models: Paged<T>, IntEnum helper, User, LocalizedText, Lookups, UnitListing (+ UnitStatus), UnitPricing, UnitFilters, BuySearch, UnitsQuery (+ UnitSort), Notifications, Inquiry (InquiryCreated, ViewingInquiry, ContactInquiry, StatementInquiry, StatementAttachment, SearchAlertInquiry, UserInquiry, InquiryType, InquiryStatus), UnitVerificationResult (UnitVerificationResult, VerificationCheck)
│   ├── ui/                       MviViewModel<S, I, E>, CollectEffects, compactAmount, small UI helpers shared by screens
│   │   └── unit/                 UnitCard (iOS photo card, used by Home, Buy, similar units, Saved; `saved` fills the heart) + preview units
│   └── util/                     formatNumber (Latin digits), SupportContacts (hotline, WhatsApp)
│
├── feature/                      One package per feature, added as milestones land
│   └── <feature>/
│       ├── data/                 XxxApi, XxxDto, mappers, XxxRepositoryImpl, Hilt module
│       ├── domain/               Domain models, XxxRepository interface, use cases with real logic only
│       └── ui/                   XxxContract (State/Intent/Effect), XxxViewModel, XxxScreen, XxxContent (+ previews)
│
└── navigation/                   DealApp (Scaffold: header, bottom bar, support buttons on tabs), DealHeader, SupportButtons, DealNavHost, DealRoutes, TopLevelDestination, DealBottomBar, PlaceholderScreen
```

### Features: today and planned

| Package | Holds | Milestone |
|---|---|---|
| `feature/lookups/ui` | Temporary debug screen listing live lookups and regions. Only `ui/`; its data is in `core/data/lookups` | M1 (removed in M2) |
| `feature/home` | Home: top tabs (Buy, Sell my unit, Swap my unit), each swapping the whole content. `ui/`: shared hero (`HomeHero`), Buy (quick search with cash and monthly sliders, steps, regions, budget picker, offers, buying rules with the verify card, FAQ, closing card; `BuyRulesSections.kt`), Sell (pitch, benefits, cancellation calculator, why sell, comparison, closing card) and Swap (pitch, steps, "Only on DEAL" example, swappable units, closing card). `domain/`: region, budget and offers figures. The cancellation estimate (website rules) moved to `core/model`, since the Sell tab uses it too | M2 |
| `feature/menu` | `ui/`: the full-screen app drawer opened from the header menu (iOS IMG_0928–0930, IMG_1143): logo, language pill (عربي / English, through `core/ui/AppLocale`: the system per-app language on Android 13+, a SharedPreferences value applied in `MainActivity.attachBaseContext` below it) and close, user card with Log out or Sign in with your mobile, menu rows, WhatsApp us. Rows navigate through `MenuItem` (mapped to routes in `navigation/DealNavHost.kt`); Contact navigates to `ContactRoute`. No data layer, it reads the session | M4 |
| `feature/faq` | `ui/`: FAQ from the app drawer (iOS IMG_1022–1028): Close bar, Common questions, seven question cards that open one at a time. Static copy, no data layer | M4 |
| `feature/protection` | `ui/`: Your protection (حقوقك والتزاماتك, `x5`) and Promise of sale details (تفاصيل عقد وعد البيع, `b5`): top 3-tab selector (Buy, Sell, Swap), golden rules cards, numbered rules, promise of sale details screen with 4 sections (Contract details, Commitments with transfer steps, Cancellation policy, Promise rules), forbidden cards, transfer day steps, contact actions | Slice 3 |
| `feature/comparisons` | Market comparisons & Interactive unit comparison. `domain/`: the six ready-made comparisons (`MarketComparison`) and `bestIndex` helper. `ui/`: ready-made comparisons (`ComparisonsScreen`) and interactive multi-unit comparison (`ui/custom/CompareScreen`, `CompareViewModel`, `CompareTable`, `AddUnitBottomSheet`). Data in `core/data/compare` (DataStore tray) and `core/data/units` | M4, Slice 7 |
| `feature/about` | `ui/`: About us (احنا مين): intro, The problem, What do we do? (cards open the Sell/Buy/Swap tabs), What sets us apart?, Our promise to you (links to Your protection), contact card. Static copy, no data layer | Drawer |
| `feature/units` | `ui/buy`: Buy (units for sale: search, Deals/Negotiable chips, sort, active-filter pills, search alert card on empty results, sideways cards that load 20 at a time) and BuyFilterSheet (budget, area, location, category, type, developer search). `domain/`: ActiveFilters (pills). `ui/detail`: unit detail (gallery, price card with "Book a viewing" action, ViewingBookingBottomSheet modal, savings, figures, checks and payment plan, dues, similar units). Data in `core/data/units`, card in `core/ui/unit` | M2, Slice 6, Slice 8 |
| `feature/auth` | `ui/`: Login (iOS IMG_1078), Register (Create account + Confirm your number in one ViewModel, iOS IMG_1080, IMG_1144–1148), AuthTopBar (title + close X, optional back), AuthLink; OTP login and reset password to come. Login and Register take the mobile through DealPhoneField (country code picker). MobileNumber (Egyptian and international mobile checks, Arabic-Indic digits to Latin, number with country code) moved to `core/util`, since the sell form uses it too. The session itself (token storage, refresh, current user) is in `core/data/session`, since every feature reads it | M3 |
| `feature/profile` | `ui/`: My account on the Account tab (iOS IMG_0993-0995): user card with Log out, sell requests / saved / comparing tiles (comparing tile bound to dynamic `compareIds` count from `CompareRepository`), Offers card, sell requests section (rows with stage, compound, You'll get and Details %, website rules in `data/SellRequestMappers`), signed-out card. `data/`: AccountApi (/api/me/sell-requests, favorites), AccountRepository. Later: settings, terms, edit profile | M4, Slice 7 |
| `feature/favorites` | `ui/`: Saved (iOS IMG_1021, IMG_1082): big title with the count, saved unit cards with a red heart that removes the unit, the Nothing saved yet card with Browse units. Only `ui/`; its data is in `core/data/favorites`, shared with the hearts on Home, Buy and unit detail. Later: Room cache and offline sync | M4 |
| `feature/notifications` | `ui/`: Notifications (iOS IMG_1149–1151 and the website's bell panel): Close bar, Mark all read, offer notifications with the unread dot, sell request updates, "Nothing yet" and signed-out cards. Only `ui/`; its data is in `core/data/notifications`, shared with the header badge | M4 |
| `feature/offers` | Sent/received offers, negotiation. Built: `data/` (OffersApi for `/api/me/offers` and `/received`, OfferThreadDto, OffersRepositoryImpl + OffersModule), `domain/OfferThread.kt` (thread, moves, status / move / actor / action enums, the website's price steps), `ui/` (OffersContract, OffersViewModel, OffersScreen with the two tabs, OfferCard, OfferThreadPanel with the moves, OfferPriceSlider, OfferLabels for status, countdown and move labels, OfferPanel with the panel state, intents and the reduce step both hosts share), `ui/unit/` (UnitOffer contract, ViewModel and panel for the unit page, handed to it as a slot by `DealNavHost`), `domain/UnitOffer.kt`. The Api also posts the moves (`/api/offers/{id}/{action}`), reads `/api/offers/unit/{unitId}` and creates offers (`POST /api/offers`) | M5 (list, negotiation, make offer built) |
| `feature/sell` | `ui/`: the Sell tab (iOS IMG_0947–0950): intro, selling points, arrears note, auth guard card (`SignedOutSellCard`), the four-step form with its step strip and "Missing:" box (Your details; The unit with drop-down menus for area, location, activity and type and sheets for neighbourhood, developer, compound and delivery date; The money with EGP amount fields and toggle cards; Photos & papers with the system photo picker, document picker (images and PDFs), Cover badge and the three rules), What you'll get back, What happens next. `domain/`: SellDevelopers (the website's developer and compound list; the API has none), SellPayout (payout after discount and arrears, website rules), SellRepository + SellSubmission + SellDraftResult. `data/`: SellApi (create, update drafts, document and photo uploads with `X-Request-Token`, track endpoint), SellFormDto, SellRepositoryImpl + SellModule. `ui/`: also SellSentContent ("We got your request"); `ui/request/`: the sent request page (SellRequestContract, ViewModel, Screen, Sections). `data/`: also SellRequestDto + SellRequestsRepositoryImpl (reads `/api/me/sell-requests`). Shared request rules (stage, You'll get, Details %) in `core/model/SellRequestProgress`, also used by My account. Server drafts persist on Next; 3 rules required for submission; 5-stage tracker aligns with web | M6 & Slice 9 |
| `feature/swap` | The bottom-bar Swap tab. `domain/SwapMatching.kt`: the website's swap rules (filter by area, type and lower monthly; sort; the difference to pay or get after the buyer's fee and arrears). `data/`: `SwapApi` (`POST /api/inquiries/swap`), repository. `ui/`: screen, sections, request sheet, "Swap request received", ViewModel | M7 |
| `feature/verify` | `ui/`: VerifyUnitContract, VerifyUnitViewModel, VerifyUnitScreen, code input (LTR, auto-uppercase), verified summary card, checks list, open unit button, unverified / not found warning card with support dialog, trust pillars. Reads `core/data/verify` | Slice 2 |
| `feature/statement` | `ui/`: StatementRequestContract, StatementRequestViewModel, StatementRequestScreen, StatementRequestSections. Hero value proposition, live estimator comparing cancellation loss vs cash-in-hand, AuthGuard card, 4-step form with document attachment. A sent request opens `ThanksRoute(kind = statement)`. Calls `core/data/inquiries/InquiriesRepository` | Slice 4 |
| `feature/contact` | `ui/`: ContactContract, ContactViewModel, ContactScreen, ContactSections. Hero value proposition, direct communication channels (hotline, WhatsApp, email), headquarters & hours card with About link, 4-category message form with client validation. A sent message opens `ThanksRoute(kind = contact)`. Calls `core/data/inquiries/InquiriesRepository` | Slice 5 |
| `feature/inquiries` | `ui/`: the shared confirmation, website `#thanks/:kind` (`R5`). `ThanksContract` (`ThanksKind`: sell, statement, viewing, swap, contact, alert; state, intents, effects), `ThanksViewModel` (loads the unit and similar units through `UnitsRepository`), `ThanksScreen` (header, buttons per kind), `ThanksSections` (steps per kind, request number card, viewing breakdown card, swap unit card, suggestions). Similar units come from `core/model/UnitSimilarity.kt`, shared with Unit detail | Slice 8, website parity |

## 4. What goes where

| You are adding… | Put it in | Notes |
|---|---|---|
| A new screen | `feature/<name>/ui/` (Contract, ViewModel, Screen, Content) | Add its route to `navigation/DealRoutes.kt`, wire it in `DealNavHost.kt`, update `07_app_structure.md` |
| An endpoint used by one feature | `feature/<name>/data/<Name>Api.kt` | DTO field names mirror Swagger exactly |
| An endpoint or data used by two or more features | `core/data/<name>/` | Repository interface sits next to its impl here; the domain models go in `core/model/` |
| A domain model used by one feature | `feature/<name>/domain/` | No Android, Retrofit or serialization imports |
| A domain model shared across features | `core/model/` | Same rule |
| A backend integer enum | Kotlin enum implementing `IntEnum` (`core/model/IntEnum.kt`) with an `UNKNOWN` entry, parsed with `intEnumOf(code, UNKNOWN)` | Lives with the model that uses it |
| A reusable composable (used by 2+ features, or listed in doc 02) | `core/designsystem/component/` | Needs `@DealPreviews` |
| A shared composable that renders a domain model (e.g. `UnitCard`) | `core/ui/<name>/` | Keeps `core/designsystem` free of domain models; needs `@DealPreviews` |
| A composable used by one screen | Same file as the screen, or `feature/<name>/ui/component/` if it grows | — |
| A color, size, spacing, radius, motion value | `core/designsystem/theme/` | Ask the owner before changing tokens (AGENTS.md section 11) |
| An icon | Vector in `res/drawable/ic_*.xml`, exposed through `DealIcons` | Directional icons use `autoMirrored` |
| User-facing text | `res/values/strings.xml` (Arabic) **and** `res/values-en/strings.xml` | Names: `tab_*`, `screen_*`, `<feature>_*`, common ones without a prefix |
| A Hilt binding for a feature | `feature/<name>/data/<Name>Module.kt` | Network-wide bindings stay in `core/network/di` |
| Interceptors, error mapping, auth headers | `core/network/` | One place maps exceptions to `DataError` |
| A library | `gradle/libs.versions.toml` then `app/build.gradle.kts` | PR says why (AGENTS.md section 2) |
| A secret or machine path | `local.properties`, read through Gradle/`BuildConfig` | Never in git |

## 5. Tests

```
app/src/test/
├── java/com/korashigroup/deal/   Mirrors the main package: a test sits in the same package as the class it tests
│   ├── core/testing/             Shared test helpers: MainDispatcherRule, Fixtures, fake repositories, FakeDataModule (Hilt: replaces the real repositories in every Hilt test)
│   ├── core/network/             safeApiCall, interceptors, redaction
│   ├── core/model/, core/ui/     IntEnum, LocalizedText, MviViewModel
│   ├── core/data/lookups/, units/  Mappers and repositories (MockWebServer)
│   ├── feature/<name>/…          ViewModel, mapper, repository tests per feature
│   └── navigation/               DealAppNavigationTest (Robolectric + Compose UI test)
└── resources/fixtures/<area>/    JSON captured from Swagger examples or read-only live calls, personal data removed
```

- Robolectric tests pin `@Config(sdk = [35])` and a phone-sized screen.
- A UI test that shows a screen with a Hilt ViewModel runs under Hilt: `@HiltAndroidTest`, `@Config(application = HiltTestApplication::class)`, `HiltAndroidRule` (order 0) and `createAndroidComposeRule<HiltTestActivity>()` (order 1). `FakeDataModule` swaps in fake repositories, so no test calls the API.
- `androidTest/` is not used in v1 (AGENTS.md section 5).

## 6. Generated and local-only folders

Git-ignored, never edit or commit: `build/`, `app/build/`, `.gradle/`, `.kotlin/`, `.idea/`, `*.iml`, `captures/`, `local.properties`, keystores, `google-services.json`, `.env*`.
