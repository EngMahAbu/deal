# Website Feature Sync — Implementation Plan (DEAL Android)

> **Document Status:** Agreed with Owner — 2026-11-08  
> **Source:** Reverse-engineered from live production web bundle (`https://aqarnew-1.ai.studio`, build Nov 8, 2026) and verified on physical Android device (`spinel` / Redmi 2510DRA23E).  
> **Target Architecture:** MVI, Clean Architecture (UI / Domain / Data), Hilt, Kotlin Coroutines & StateFlow, Jetpack Compose, Material 3, Type-safe Navigation Compose, Spotless + ktlint.  
> **Governing Rules:** Follow all conventions in [AGENTS.md](file:///home/mahabu/AndroidStudioProjects/deal/AGENTS.md).

---

## 1. Overview & Objectives

Following analysis of the DEAL website and testing on the connected device, this plan outlines the step-by-step vertical slice roadmap to bring the native Android app into full parity with the production website while adhering to the owner's specific directions:

1. **Unimplemented screens** (`VerifyUnitRoute`, `StatementRequestRoute`, `ContactRoute`, `CompareRoute`, and confirmation flows) will be fully built.
2. **In-screen enhancements** ("Alert Me" box on empty search, developer filter search, floating compare pill, UnitCard compare toggle, dynamic Account compare tile, sell auth gating) will be implemented.
3. **Navigation Drawer** stays intact with all existing items, including the **FAQ** screen.
4. **"Rights & Duties" Screen** will be upgraded to feature the top 3-tab bar (**Buy**, **Sell**, and **Swap**), each with its full detailed rules, golden rules cards, forbidden practices, and transfer day timeline.

---

## 2. Feature & Architecture Comparison

| Area | Website Behavior | Current Android Status | Sync Plan |
|---|---|---|---|
| **Rights & Duties** | 3 top tabs (**Buy, Sell, Swap**) with golden rules, numbered rules, forbidden items, and transfer day | 2 sides (Seller, Buyer) without Swap; missing web copy | **Slice 3:** Upgrade to 3-tab layout matching web component `x5` |
| **Unit Verification** | Dedicated `/verify` page with code search (`GET /api/verify/{code}`) | `VerifyUnitRoute` is a `PlaceholderScreen` | **Slice 2:** Build full verification screen and card |
| **Free Statement** | Dedicated `/statement` page, live calculator, multipart `POST /api/inquiries/statement` | `StatementRequestRoute` is a `PlaceholderScreen` | **Slice 4:** Build financial inquiry screen & calculator |
| **Contact Us** | Dedicated `/contact` page with category chips and `POST /api/inquiries/contact` | Only `SupportCallDialog` (hotline/WhatsApp) | **Slice 5:** Build `ContactScreen` and route |
| **Search Alerts** | "نبّهني" (Alert Me) on empty search results (`POST /api/inquiries/alert`) | Empty state with clear filters only | **Slice 6:** Add WhatsApp alert inquiry box on empty results |
| **Unit Comparison** | Custom comparison (`P5`) with persistent floating `قارن (N)` button | Only static 6 market comparisons (`G5`) | **Slice 7:** Implement custom comparison, floating pill, and tray |
| **Unit Booking** | Viewing inquiry modal (`POST /api/inquiries`, type 9) & thanks screen | Inline offer panel, WhatsApp only | **Slice 8:** Add booking modal and confirmation screen |
| **Sell Tab Gating** | Gated by Auth Guard (`Hm`: "سجّل دخول الأول") | Unauthenticated form filling | **Slice 9:** Gate sell flow behind sign-in |
| **Account Comparing Tile** | 3rd tile is "في المقارنة" (count of compared units) | Static "6 Market comparisons" | **Slice 7:** Bind 3rd tile to active compare list |
| **Navigation Drawer** | 11 items | 12 items including FAQ | **Retain drawer as-is** (keep FAQ) |

---

## 3. Slice Roadmap & Delivery Order

```mermaid
flowchart TD
    S1["Slice 1: Inquiries & Verification Data Layer"] --> S2["Slice 2: Unit Verification Screen"]
    S1 --> S3["Slice 3: Rights & Duties 3-Tab Screen (Buy, Sell, Swap)"]
    S1 --> S4["Slice 4: Free Statement Request Screen"]
    S1 --> S5["Slice 5: Contact Us Screen"]
    S1 --> S6["Slice 6: Search 'Alert Me' & Filter Refinements"]
    S7["Slice 7: Interactive Comparison Engine & Floating Pill"]
    S1 --> S8["Slice 8: Unit Detail Viewing Booking & Confirmation Flow"]
    S9["Slice 9: Sell Flow Auth Guard & Server Drafts Sync"]
```

---

### Slice 1: Inquiries & Verification Data Layer (`feature/inquiries-core`)
**Scope:** Shared data and domain infrastructure for the new backend endpoints.

* **Endpoints Implemented:**
  * `POST /api/inquiries` (Viewing/Booking: `{ unitId, fullName, phone, inquiryType: 9 }`)
  * `POST /api/inquiries/contact` (`{ name, phone, category, message }`)
  * `POST /api/inquiries/statement` (multipart: name, phone, developer, compound, contractPrice, paidAmount, hasLatePenalties, latePenaltiesAmount, file)
  * `POST /api/inquiries/alert` (`{ phone, searchParams }`)
  * `GET /api/verify/{code}` (returns verification contract details, matching status, penalties flag)
* **Code Structure:**
  * `core/data/inquiries/`: `InquiriesApi.kt`, `InquiryDtos.kt`, `InquiriesRepository.kt`, `InquiriesRepositoryImpl.kt`, `InquiriesModule.kt`
  * `core/data/verify/`: `VerifyApi.kt`, `VerifyDto.kt`, `VerifyRepository.kt`, `VerifyRepositoryImpl.kt`, `VerifyModule.kt`
  * `core/model/Inquiry.kt`, `core/model/UnitVerificationResult.kt`
* **Testing:**
  * Unit tests with MockWebServer and real JSON fixtures for each endpoint.
  * Mapping tests for `ApiResult` and `DataError`.

---

### Slice 2: Unit Verification Screen (`feature/verify-screen`)
**Scope:** Replace `PlaceholderScreen` for `VerifyUnitRoute` with the full verification experience.

* **Screen Contract (`feature/verify/ui/`):**
  * `VerifyUnitState`: `query: String`, `isLoading: Boolean`, `result: UnitVerificationResult?`, `error: DataError?`
  * `VerifyUnitIntent`: `QueryChanged(String)`, `VerifyClicked`, `ClearClicked`, `UnitClicked(String)`
  * `VerifyUnitEffect`: `OpenUnit(String)`, `ShowToast(Int)`
* **UI Components:**
  * LTR-styled code input field with uppercase auto-formatting (`WHD-PH-xxxx`)
  * Verification summary card:
    * Verified contract badge
    * Payment matching developer statement
    * No late penalties or dues in writing
    * "افتح صفحة الوحدة" (Open unit page) primary button
  * Unverified / Not Found state card with warning colors.
* **Navigation:** Connect `VerifyUnitRoute` in `DealNavHost.kt`.
* **Testing:** ViewModel Turbine state assertions, LTR/RTL `@Preview`s.

---

### Slice 3: Rights & Duties 3-Tab Screen (`feature/rights-duties-sync`)
**Scope:** Upgrade `feature/protection/ui/` to match web component `x5` with 3 top tabs.

* **Top Tab Navigation:**
  * `ProtectionTab`: `Buy` (*للمشتري*), `Sell` (*للبائع*), `Swap` (*للتبديل*).
* **Tab-Specific Content (matching web `x5`):**
  * **Buy Tab:**
    * Subtitle: *"قواعد بسيطة بتحميك وانت بتشتري وحدة"*
    * Golden Rules: Zero overprice, Transfer at developer, Everything in writing.
    * Rules: Pay only what seller paid, Deposit rules (10% at promise of sale), Dues declared, Fee at transfer session.
    * Transfer Day Timeline: 3 clear steps for closing.
    * CTA: *"تصفح الوحدات"* (Browse units) → navigates to Buy tab.
  * **Sell Tab:**
    * Subtitle: *"قواعد بسيطة بتحميك وانت بتبيع وحدتك"*
    * Golden Rules: Zero overprice, Transfer at developer, Everything in writing.
    * Rules: Owners only (no brokers), Price = what was paid (zero fee on seller), Declare all dues, 24h review before listing.
    * Forbidden items ("ممنوعات"): Overpricing, hidden dues, brokers.
    * Transfer Day Timeline: At developer, receive certified cheque.
    * CTA: *"اعرض وحدتك"* (List your unit) → navigates to Sell tab.
  * **Swap Tab:**
    * Subtitle: *"قواعد بسيطة بتحميك وانت بتبدّل وحدتك"*
    * Golden Rules: Both owners agree, Simultaneous transfer at developers, Everything in writing.
    * Rules: Both contracts checked, Difference at today's price, No cash transfer until transfer day.
    * CTA: *"بدّل وحدتك"* (Swap your unit) → navigates to Swap tab.
* **Navigation:**
  * Maintain entry points: Home (Buyer rules → opens Buy tab, Seller rules → opens Sell tab), Drawer ("حقوقك والتزاماتك").
* **Testing:** ViewModels, tab switching assertions, LTR/RTL `@Preview`s.

---

### Slice 4: Free Statement Request Screen (`feature/statement-screen`)
**Scope:** Replace `PlaceholderScreen` for `StatementRequestRoute` with the interactive calculation and submission form.

* **Screen Contract (`feature/statement/ui/`):**
  * `StatementRequestState`: `user: User?`, `developer: String`, `compound: String`, `contractPrice: Long?`, `paidAmount: Long?`, `hasLatePenalties: Boolean`, `latePenaltiesAmount: Long?`, `attachedFileName: String?`, `isSubmitting: Boolean`, `submissionSuccess: Boolean`
  * `StatementRequestIntent`: Field change intents, `PenaltiesToggled`, `FilePicked(Uri, String)`, `SubmitClicked`, `LoginClicked`
  * `StatementRequestEffect`: `OpenLogin`, `ShowSuccess`, `ScrollToTop`
* **UI Components:**
  * Header card with confidential statement value proposition
  * Live decision helper / penalty estimator (calculating ~10–15% cancellation penalty vs DEAL cash in hand)
  * Form fields with validation: Developer, Compound, Contract Price, Paid Amount, Arrears checkbox & amount, Document upload button
  * Submit button with loading spinner
  * Submission success view with next steps.
* **Navigation:** Connect `StatementRequestRoute` in `DealNavHost.kt`.

---

### Slice 5: Contact Us Screen (`feature/contact-screen`)
**Scope:** Add a dedicated Contact Us route and form matching web component `D5`.

* **Navigation Update:**
  * Add `@Serializable data object ContactRoute` to `DealRoutes.kt`.
  * Update `MenuScreen.kt` drawer item: Contact row navigates to `ContactRoute`.
  * **Keep FAQ intact** in the drawer as specified.
* **Screen Contract (`feature/contact/ui/`):**
  * `ContactState`: `name: String`, `phone: String`, `selectedCategory: ContactCategory`, `message: String`, `isSubmitting: Boolean`, `sent: Boolean`
  * `ContactIntent`: `NameChanged`, `PhoneChanged`, `CategorySelected`, `MessageChanged`, `SubmitClicked`, `WhatsAppClicked`, `CallClicked`
  * `ContactEffect`: `OpenWhatsApp`, `DialHotline`, `ShowSuccess`
* **UI Components:**
  * Category chips: "عندي وحدة" (I have a unit), "عايز أشتري" (I want to buy), "عايز أبدّل" (I want to swap), "حاجة تانية" (Something else)
  * Inputs: Name, 11-digit Egyptian phone, message text area
  * Submit button calling `InquiriesRepository.submitContact(...)`
  * Footer: Company headquarters address, operating hours, Hotline dialer, and WhatsApp direct link.

---

### Slice 6: Search "Alert Me" Box & Developer Filter Refinement (`feature/buy-alert-filters`)
**Scope:** Enhance the Buy screen (`BuyRoute`) to match web component `o5`.

* **"Alert Me" ("نبّهني") on Empty Search:**
  * When filtered results are empty, display the alert card underneath the "Nothing matches" banner.
  * Inputs: WhatsApp mobile number with validation (`01xxxxxxxxx`).
  * Action: "نبّهني" (Alert me) calling `POST /api/inquiries/alert`.
* **Filter Sheet Refinements (`BuyFilterSheet.kt`):**
  * Add real-time developer search input ("دوّر على مطور") above the developer list.
  * Verify all 7 sort options from the web:
    * Newest (`newest`)
    * Biggest savings (`savings`)
    * Lowest cash (`cash`)
    * Lowest monthly (`monthly`)
    * Soonest delivery (`delivery`)
    * Most viewed (`popular`)
    * Largest area (`area`)

---

### Slice 7: Interactive Unit Comparison Engine & Floating Pill (`feature/compare-engine`)
**Scope:** Build dynamic multi-unit comparison (`P5`), tray management, and the floating compare pill.

* **Core Compare Storage (`core/data/compare/`):**
  * `CompareRepository`: Exposes `val compareIds: StateFlow<Set<String>>`, `fun toggleCompare(unitId: String)`, `fun clearCompare()`, `fun remove(unitId: String)`.
  * Persisted in DataStore Preferences so selections survive app restart.
* **Unit Card Action:**
  * Add a Compare toggle icon/checkbox on `UnitCard.kt` (`isCompared: Boolean`).
* **Floating Compare Pill (`DealApp.kt`):**
  * If `compareIds.isNotEmpty()` and current route is not `CompareRoute`:
    * Render bottom-center floating button: `قارن (N)` / `Compare (N)`
    * Tapping navigates to `CompareRoute`.
* **Compare Screen (`feature/comparisons/ui/custom/`):**
  * Add `@Serializable data object CompareRoute` to `DealRoutes.kt`.
  * Horizontal side-by-side comparison table (Price, Paid now, Remaining, Monthly, Area, Bedrooms, Finishing, Delivery, Savings).
  * "Add unit" search bottom sheet to search and append more units.
  * Remove unit button on each column.
* **Account Screen Update:**
  * Bind 3rd tile to **"في المقارنة" / "Comparing"** (dynamic count from `CompareRepository.compareIds`), navigating to `CompareRoute`.

---

### Slice 8: Unit Detail Booking Flow & Confirmation/Thanks Flow (`feature/unit-booking-thanks`)
**Scope:** Add viewing inquiry modal to Unit Detail and standard confirmation screens.

* **Viewing Booking Sheet (`feature/units/ui/detail/`):**
  * Add "احجز معاينة" / "Book a viewing" action on `UnitDetailScreen.kt`.
  * Gated behind login (`state.user == null` opens `AuthGraph`).
  * Collects Name and Phone, submits to `POST /api/inquiries` (type 9).
* **Thanks / Confirmation Screen (`feature/inquiries/ui/ThanksScreen.kt`):**
  * Reusable confirmation screen supporting kinds: `viewing`, `statement`, `swap`, `sell`, `contact`.
  * Features:
    * Checkmark icon / animation
    * "وصلنا طلبك" (We got your request)
    * Next steps timeline ("اللي هيحصل بعد كده", "مكالمة من مستشارك خلال يوم عمل")
    * WhatsApp immediate follow-up CTA.

---

### Slice 9: Sell Flow Auth Guard & Server Drafts Sync (`feature/sell-auth-drafts`)
**Scope:** Align `/sell` with web component `e5` gating and draft sync.

* **Auth Gating:**
  * In `SellScreen.kt`, check `state.user`. If null, display `SignedOutSellCard` ("سجّل دخول الأول عشان تعرض وحدتك") with Sign In CTA.
* **Server Drafts:**
  * Wire draft persistence with `POST /api/sell-requests?draft=true` and `PUT /api/sell-requests/{id}?draft=true` using `X-Request-Token`.
* **Explicit 3-Rules Agreement:**
  * Require checking the 3 golden rules before enabling final submission.
* **5-Stage Request Tracker:**
  * Align sell request statuses in `SellRequestScreen.kt` with the web tracker:
    `Received` (1) → `In review` (2) → `Listed` (3) → `Buyer found` (4) → `Paid out` (5).

---

## 4. Verification & Quality Gates

Every slice must satisfy before PR handover:
1. **Local Checks Green:**
   ```bash
   ./gradlew spotlessApply lint testDebugUnitTest assembleDebug
   ```
2. **Device Verification:** Verified on physical device (`spinel`) in both Arabic (default) and English.
3. **No Secret Leaks:** Clean diff check with no credentials committed.
4. **Docs Updated:** Update `07_app_structure.md` and `08_project_structure.md` whenever routes or packages are added.
