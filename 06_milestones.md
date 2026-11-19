# 06 — Milestones (DEAL Android v1)

> Status: **draft for owner review, 2026-10-26.** No coding starts until the owner says go.
> Rules for every milestone: `AGENTS.md` (MVI, `ApiResult<T>`, kotlinx.serialization, Hilt, JUnit 4, Arabic default, no Firebase, local repo only, never push).
> API source: `05_api_confirmed_from_swagger.md`. Screens: `03_features_and_navigation.md`. Look: `01_design_system.md`, `02_ui_components_catalog.md`.

## Overview

| # | Milestone | What the owner can see at the end | Prod writes needed? |
|---|---|---|---|
| M0 | Project setup | Empty app builds, hooks + Spotless work | No (done, commit e6eb342) |
| **M1** | **Foundation** | App opens in Arabic/RTL with DEAL theme, bottom bar with 5 tabs, real lookups loaded from the API | No |
| M2 | Browse units | Home, search with filters, unit detail, similar units, share, deep links | No |
| M3 | Auth & session | Login with the test account, session survives restart, token refresh, logout, auth guard | No (register/OTP/reset built but exercised only with approval) |
| M4 | My account (read) | Profile, favourites, notifications, language switch, my sell requests list, my inquiries list | Favourite toggle and mark-read are writes: one approval for the test account |
| M5 | Offers | Sent/received lists, negotiation thread, make/raise/counter/accept/reject/withdraw | Yes, approval per test run |
| M6 | Sell a unit | Multi-step sell form, server drafts, photo/document upload, tracker | Yes |
| M7 | Inquiries & verify | Contact, swap, alert, statement inquiry sheets; public "verify a unit" screen | Inquiries yes, verify no |
| M8 | Release readiness | Polish, accessibility, performance, offline, signed release build | Signing / Play Console need owner |
| Later | Push notifications | Needs backend device-registration endpoint + Firebase decision | Owner + backend |

Order reasoning: M1–M2 are fully testable against production with read-only calls, so work can start now without any approvals. Auth (M3) comes before anything personal. Writes (M5–M7) come last and are batched so the owner approves a few test sessions instead of many single calls.

Each milestone is split into **slices**: one branch, one "PR" (commit + summary in the thread), roughly under 400 changed lines. The owner squash-merges each slice into `main`.

---

## M1 — Foundation (detailed, ready to start)

**Goal:** every later feature only has to add a `feature/xxx` package; theme, networking, errors, navigation and the MVI base already exist and are tested.

### Slice 1.1 `chore/dependencies`
- Add to the version catalog and `app/build.gradle.kts`: Hilt (+ KSP), kotlinx.serialization plugin + json, Retrofit + kotlinx-serialization converter, OkHttp + logging-interceptor, Navigation Compose, Lifecycle ViewModel Compose, Hilt Navigation Compose, Coil 3 (+ network-okhttp), DataStore Preferences, Tink, kotlinx-coroutines; test: MockK, Turbine, kotlinx-coroutines-test, OkHttp MockWebServer.
- Bump Compose BOM to a version matching compileSdk 36 / AGP 9.0.1 (keep the pinned coreKtx/lifecycle note).
- `DealApplication` with `@HiltAndroidApp`, `MainActivity` `@AndroidEntryPoint`.
- `BuildConfig.API_BASE_URL` per build type (debug + release both prod for now).
- **Done when:** `./gradlew spotlessCheck lint testDebugUnitTest assembleDebug` passes; app launches on an emulator.

### Slice 1.2 `feature/design-system`
- `core/designsystem`: `Color.kt`, `Type.kt` (Arabic font from doc 01), `Spacing`, `Shapes`, `DealTheme` (light + dark).
- First components from doc 02: `DealButton` (primary/accent/ghost/danger), `DealTextField`, `DealFilterChip`, `DealBadge`, `DealTopBar`, `LoadingSkeleton`, `ErrorState` (message + retry), `EmptyState`.
- `values/strings.xml` (Arabic, default) and `values-en/strings.xml` with common strings (retry, errors, tab labels).
- `@Preview` for every component in LTR + RTL, light + dark.
- **Done when:** previews render in all 4 combos; no raw hex/dp in components outside tokens; screenshot of a preview sheet posted in the thread.

### Slice 1.3 `feature/network-core`
- `core/network`: `ApiResult<T>`, `DataError` (`Network`, `Unauthorized`, `NotFound`, `Validation(fieldErrors)`, `Server(code)`, `Unknown`), a single `safeApiCall {}` that maps `IOException`, `HttpException` and ProblemDetails bodies to `DataError`.
- OkHttp client: `Accept-Language` interceptor (from app locale), `AuthInterceptor` reading from a `TokenStore` interface (in-memory stub until M3), debug-only body logging with `Authorization` redacted.
- `Paged<T>` model and DTO; `IntEnum` helper for backend integer enums with `UNKNOWN` fallback.
- Hilt `NetworkModule` providing `Json`, `OkHttpClient`, `Retrofit`.
- **Tests:** `safeApiCall` mapping for 200/400/401/404/500/IOException using MockWebServer; ProblemDetails parsing; unknown enum code → `UNKNOWN`.
- **Done when:** tests green; no token or phone number can reach logs (checked by a test on the redaction interceptor).

### Slice 1.4 `feature/mvi-and-navigation`
- `core/ui/MviViewModel<S, I, E>` (state `StateFlow`, effects `Channel`, `onIntent`), kept small.
- `navigation/`: `@Serializable` routes for all screens in doc 03, `DealNavHost`, bottom bar (Home, Search, Sell, Offers, Profile) with placeholder screens; nested auth graph placeholder.
- Back handling and tab state restore (`saveState`/`restoreState`).
- **Tests:** `MviViewModel` emits state and one-shot effects correctly (Turbine).
- **Done when:** tapping each tab shows its placeholder, RTL bar order is mirrored, rotation keeps the selected tab.

### Slice 1.5 `feature/lookups`
- First real vertical slice, proving the stack end to end: `LookupsApi` (`GET /api/lookups`, `GET /api/locations/regions`, `/regions/{id}/sub-areas`, `/sub-areas/{id}/districts`), DTOs mirroring Swagger, `LookupsRepository` returning `ApiResult`, in-memory cache for the session, `LocalizedText {ar, en}` picks by app locale.
- Temporary debug screen (or Home placeholder) listing regions and categories from the live API.
- **Tests:** MockWebServer parsing with a fixture captured from a live read-only `GET /api/lookups` (no personal data), repository cache test, mapper test.
- **Done when:** the app shows real regions from production in Arabic and English; fixture tests green.

**M1 done criteria (all):** five slices merged into `main`; full check command green on the owner's PC; screenshots (LTR + RTL) posted; doc 05 updated with anything learned from the live lookups response (e.g. enum names).

---

## M2 — Browse units (read-only)

| Screen | Endpoints |
|---|---|
| Home: hero, quick search, type chips, featured (`FeaturedOnly=true`), latest, why DEAL, contact CTA | `GET /api/units`, `GET /api/lookups` |
| Search: text query, filters (region → sub-area → district, category/type, developer, bedrooms, price, area, delivery, finishing, flags), sort, result count, infinite scroll, pull to refresh | `GET /api/units` (Paged), locations endpoints |
| Unit detail: gallery, badges, price block, quick facts, installments, seller discount, swap, verification, sticky CTA bar (offer/contact/favourite shown, wired in later milestones) | `GET /api/units/{idOrCode}`, `GET /api/units/{id}/similar` |
| Share + deep links `deal://unit/{id}` and web unit links | — |
| Cancellation calculator widget (client-side, from doc 03) | — |

Slices: `units-data` (DTOs, `UnitStatus` enum, mappers, repository, paging) → `unit-card` component → `home` → `search-filters` → `unit-detail` → `deep-links-share`.

**Done when:** search with any filter combination returns the same units as the website for the same filters (spot-check 3 cases); paging loads past page 1; detail opens by id and by public code; empty/error/loading states shown; ViewModel tests for Home, Search, Detail; RTL screenshots posted.

---

## M3 — Auth & session

| Screen / piece | Endpoints |
|---|---|
| Login (phone + password) | `POST /api/auth/login` |
| Session storage (Tink-encrypted DataStore), `TokenStore` real impl | — |
| Token refresh (single-flight OkHttp `Authenticator`), clear session on failure | `POST /api/auth/refresh` |
| Current user, logout | `GET /api/auth/me`, `POST /api/auth/logout` |
| Auth guard: protected actions open login, then return to the intended screen | — |
| Register (start → OTP → finish), OTP passwordless login, reset password, OTP input with resend timer | `register/start`, `register`, `otp/request`, `otp/verify`, `password/reset` |

**Done when:** test account logs in, kill/restart keeps the session, an expired token refreshes once under concurrent calls (MockWebServer test), logout clears everything, guard returns to the right screen. Register/OTP/reset screens are complete and unit-tested against fixtures, but **sending a real OTP needs the owner's approval** (it sends a real SMS).

---

## M4 — My account

| Screen | Endpoints |
|---|---|
| Profile: header, menu, language toggle AR/EN (app restart-free), contact us (dial/WhatsApp), terms, logout | `GET/PUT /api/auth/me` |
| Edit profile (name, email, avatar) | `PUT /api/auth/me` (write, approval) |
| Favourites: heart on cards/detail, list screen, local cache (Room) + sync of offline favourites on login | `GET /api/me/favorites`, `/favorites/units`, `PUT/DELETE /favorites/{unitId}`, `POST /favorites/sync`, `GET /api/units/by-ids` |
| Notifications: list, unread badge on Profile tab, mark read, read all; refresh on app foreground (no push yet) | `GET /api/me/notifications`, `POST /{id}/read`, `POST /read-all` |
| My sell requests list, my inquiries list (read only here) | `GET /api/me/sell-requests`, `GET /api/me/inquiries` |

**Done when:** all screens show the test account's real data; favourites work offline and sync after login; `NotificationType` mapped with `UNKNOWN` fallback; one approved test session for favourite toggle + mark-read.

---

## M5 — Offers

| Screen | Endpoints |
|---|---|
| Offers tab: sent / received tabs, offer cards with status, last move, countdown to `deadlineAt` | `GET /api/me/offers`, `/me/offers/received` |
| Make offer sheet from unit detail: amount within server range, cash plan, buyer fee shown | `GET /api/offers/unit/{unitId}`, `POST /api/offers` |
| Negotiation thread: timeline of moves, action bar built from server `actions`, amount input limited by `nextMin/nextMax/step` | `GET /api/offers/{id}`, `POST raise / counter / accept / reject / withdraw` |
| Refresh on screen open, pull to refresh, periodic refresh while open (no realtime channel) | — |

**Done when:** read flows match the website for the test account; one owner-approved session walks make → counter → accept/reject on a unit the owner picks; no negotiation rules hard-coded on the client; enum names for `OfferThreadStatus`/`OfferMoveType` confirmed and written to doc 05.

**Status 2026-10-29:** following the website (owner: no iOS screenshots needed for offers). Built: the Offers list cards with status, countdown and your-turn count, and the negotiation inside a card with accept / counter / raise / reject / withdraw and the minute poll; enum names read from the website and written to doc 05; the make-offer panel under the unit page's price card (website `s5`: only on negotiable units, amounts from the floor price to the highest offer in the server's step, always paid in full; the owner sees the open-offer count; a buyer with an offer sees its negotiation). Not done: the `deal://offers` deep link, pull to refresh, and the owner-approved live run.

---

## M6 — Sell a unit

| Screen | Endpoints |
|---|---|
| Multi-step form (unit info, pricing, installments, documents, swap, review) with server drafts and resume | `POST /api/sell-requests?draft=`, `GET/PUT/DELETE /api/sell-requests/{code}` |
| Photo + document upload with per-file progress, delete | `POST/DELETE .../documents[/{documentId}]`, `POST/DELETE .../photos` |
| Success screen + request tracker | `GET /api/sell-requests/{code}/track` |
| My sell requests list (from M4) links to tracker / edit draft | `GET /api/me/sell-requests` |

**Done when:** form validation matches the website; a draft survives app restart; uploads resume-safe and show errors; one owner-approved real submission (then deleted or marked test by staff).

**Status 2026-10-28:** built and merged locally: the Sell tab's four-step form (iOS layout), sending with document and photo uploads, "We got your request", the request rows on My account, and a read-only sell request page.

**Deferred by the owner (2026-10-28), to pick up later:**
- Editing a sent request from its page: the five parts (Unit specs, Remaining installments, Dues & fees, Sell faster, Contract photo), adding and removing photos, deleting documents. All are writes (`PUT /api/sell-requests/{code}`, photo and document POST/DELETE); ask the owner for the iOS screenshots of each part first.
- Server drafts on every Next (`POST /api/sell-requests?draft=true`): the iOS app keeps answers only while the tab is open, so the app does the same for now.
- An offline cache for the request page (iOS shows "Couldn't refresh right now" under cached data).
- A Privacy policy page (the form's Terms and Privacy links both open the Terms placeholder).

---

## M7 — Inquiries & verify

| Screen | Endpoints |
|---|---|
| Contact sheet on unit detail, swap inquiry, price alert, statement request (multipart) | `POST /api/inquiries`, `/contact`, `/swap`, `/alert`, `/statement` |
| Verify a unit by code (public trust page) | `GET /api/verify/{code}` |
| Secure file / media viewer | `GET /api/files/{token}`, `GET /media/{path}` |

**Done when:** each sheet validates and submits in one approved test session; verify screen works for a known code.

**Shared confirmation (2026-11-19):** `ThanksRoute` matches the website's `#thanks/:kind` page for all six kinds. Viewing, Contact, Free statement and the search alert open it.

Swap joined it on 2026-11-19 (owner asked to sync the swap confirmation with the website): a sent swap request opens `ThanksRoute(kind = swap, unitId)`, and the iOS `SwapSentContent` was removed.

**Open question for the owner, to decide later:** should Sell also end on the shared Thanks screen, as on the website?
- Today it keeps its own iOS-built "sent" view: `feature/sell/ui/SellSentContent.kt` ("We got your request"). The owner chose this on 2026-11-19 because it follows iOS screenshots.
- `ThanksKind.SELL` already holds the website's copy, steps, keys photo, request number card and buttons, so switching is wiring only: send the sell code as `referenceCode`, then delete the sent view and its strings.
- Thing to settle first: the website's sell page has "Complete your unit details" (the app opens the Account tab) and no upload-failure note, while `SellSentContent` shows how many files failed to upload. Keep or drop that note?

---

## M8 — Release readiness

- Accessibility pass (TalkBack labels, touch targets, font scaling), RTL review of every screen.
- Performance: baseline profile, image sizes, list jank check.
- Offline: cached data shown on network error, consistent error UI.
- App icon, splash, Arabic/English store texts.
- R8/minify rules for serialization and Retrofit; release build tested.
- **Owner-only:** signing keystore, Play Console, privacy policy URL, release track.

**Done when:** signed release APK/AAB built on the owner's PC, smoke-tested on two real devices, owner signs off.

---

## Later — push notifications (blocked)

Needs (1) backend `POST /api/me/devices {fcmToken, platform}` for Android and iOS, and (2) the owner's decision to set up Firebase. Until then notifications refresh on app open.

## Open items for the backend team (send early, they block M4–M5 polish)

1. Enum names for all integer enums (OfferThreadStatus, OfferMoveType, UnitStatus, NotificationType, DocumentType, OfferCashPlan).
2. Device-registration endpoint for push.
3. Error response schema (ProblemDetails?) and field-error format.
4. A staging environment, so writes stop needing production approvals.
