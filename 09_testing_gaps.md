# 09 — Testing gaps (tests to write later)

> Owner decision, 2026-10-27: to finish the remaining milestones faster, new slices **skip writing new tests**. Every slice adds a row here instead, so the tests can be written later. Existing tests must still pass: the pre-commit hook runs `testDebugUnitTest` and is never bypassed.
> When you write the tests for a row, delete the row in the same commit.

## How to write the tests (what a later agent needs)

**Test doubles and data** (`app/src/test/java/com/korashigroup/deal/core/testing/`)
- `Fixtures.units`: the 55 live units (2026-10-27) from `fixtures/units/units_all.json`, newest first. `Fixtures.lookups`: `fixtures/lookups/lookups.json`.
- `FakeUnitsRepository(units, failure)` and `FakeLookupsRepository(lookups, subAreas, failure)`: set `failure` to make every call fail with that `DataError`.
- `FakeDataModule.kt`: a Hilt test module for UI tests that need the whole app (see `DealAppNavigationTest`).
- `MainDispatcherRule`: puts `Dispatchers.Main` on a test dispatcher. Create the ViewModel **inside the test or `by lazy`**, never in a property initializer. A property runs before the rule, so `init { load() }` finds no units (bug fixed in `BuyFilterSheetTest`).

**Known fixture counts** (useful in assertions)
- 55 units. 13 have a seller discount (Deals chip), 18 are negotiable, and 4 are both.
- Region ids: 1 has 35 units, 2 has 13, 3 has 7. `Budget.Default` (2.5M cash, 55K monthly) fits 17 units.
- Region 1 + category سكني + type شقة + negotiable = 4.

**Patterns to copy**
- ViewModel: `BuyViewModelTest`, `BuyFilterSheetTest`, `HomeViewModelTest`. Send intents, assert `state.value`, and use Turbine `effects.test { }` for effects.
- Pure logic: `UnitFiltersTest`, `ActiveFiltersTest`, `UnitPricingTest`.
- API parsing: `UnitsRepositoryImplTest`, `LookupsRepositoryImplTest` (MockWebServer + fixture JSON).
- Compose UI: `UnitCardTest`, which uses `@RunWith(RobolectricTestRunner::class)`, `@Config(sdk = [35], qualifiers = "en-w400dp-h900dp")` and `createComposeRule()`. Use `ar-...` qualifiers for RTL.
- Screenshots without a device: the same Robolectric setup plus `@GraphicsMode(NATIVE)` and `onRoot().captureToImage()`. Keep these throwaway and don't commit them.

**Rules that still apply:** no real backend calls, fixtures without personal data, and no `@Ignore`.

## Gaps

| Area | Code | What to test | Notes |
|---|---|---|---|
| Buy screen UI | `feature/units/ui/buy/BuyScreen.kt` | Filter badge shows the active-filter count; sort menu hides "Biggest discount" unless the current sort is DEALS; cards load more near the end (LazyRow); empty state's Clear all | Robolectric compose test with `BuyContent(state, onIntent)` and a recording `onIntent` |
| Filter sheet UI | `feature/units/ui/buy/BuyFilterSheet.kt` | Type and More filters start folded; More filters ↔ Fewer filters label; budget sliders disabled when the switch is off; Show button text uses `formatNumber`; RTL layout | Logic is already covered by `BuyFilterSheetTest`; only the composable is missing |
| Sort label mapping | `BuyScreen.kt` `UnitSort.label` | Every `UnitSort` has a string in both `values` and `values-en` | A plain test over `UnitSort.entries` |
| Cancellation calculator | `feature/home/domain/CancellationEstimate.kt` | Default 6M / 1.5M gives loss 600K–900K, refund 600K–900K, 40–60% of paid; losses capped at paid (e.g. contract 6M, paid 500K → loss 500K–500K, refund 0); percent is 0 when paid is 0 | Pure JUnit, no fakes needed |
| Home Sell intents | `feature/home/ui/HomeViewModel.kt` (Sell block) | `SellContractChanged` lowers paid to the new contract when needed; `SellPaidChanged` caps at contract; ListUnit → `OpenSellTab`, Statement → `OpenStatementRequest`, Hotline → `DialHotline`, WhatsApp → `OpenWhatsApp`, Share → `ShareEstimate(current estimate)` | Copy `HomeViewModelTest` (Turbine for effects) |
| Calculator share text | `SellCalculator.kt` `estimateShareText` | The six amounts land in the right placeholders in both languages | Robolectric (needs `Resources`), `@Config(qualifiers = "en")` and `"ar"` |
| Home Sell UI | `SellHomeSections.kt`, `SellCalculator.kt` | Sell tab shows the Sell list (`HOME_SELL_LIST_TAG`); dragging the contract slider updates "Cancelling costs you"; comparison rows show a red dot only where `bad = true` | Robolectric compose test with `SellHomeContent(estimate, onIntent)` |
| Home Swap data | `feature/home/ui/HomeViewModel.kt` `load()` | `swapUnits` holds exactly the units with `terms.eligibleForSwap` (34 in the fixture); `SwapClicked` → `OpenSwapTab` | Copy `HomeViewModelTest` |
| Home Swap UI | `SwapHomeSections.kt` | Swap tab shows `HOME_SWAP_LIST_TAG`; count line uses `formatNumber`; loading/error placeholder replaces the cards; Safety's first tile is "Notarised official transfer" only on Swap | Robolectric compose test with `SwapHomeContent(state, onIntent)` and `SafetySection(swap = true)` |
| Unit detail ViewModel | `feature/units/ui/detail/UnitDetailViewModel.kt` | Loads `unitId` from `SavedStateHandle`; success fills `unit`, then `similar` without the unit itself; a failing unit call sets `error` and Retry reloads; a failing similar call leaves `similar` empty but keeps the unit; each intent sends its effect (Share → `ShareUnit`, Book → `OpenWhatsApp(viewing = true)`, WhatsApp → `viewing = false`, Save → `SaveUnavailable`, Own unit → `OpenSell`, Offers, Verify, similar → `OpenUnit`) | Copy `BuyViewModelTest`; `FakeUnitsRepository` needs `getUnit`/`getSimilarUnits` to read from its list. Build the ViewModel with `SavedStateHandle(mapOf("unitId" to "1"))` |
| Unit detail UI | `UnitDetailTop.kt`, `UnitDetailFacts.kt` | WHD-10001 shows "Special discount 150K…", cash 1.7M, "instead of 1.85M", monthly 45.83K, savings pill "4.39M EGP · 49%", Left to developer 2.75M, Delivery 2027, Transfer fee Exempt, Tax "Residential, exempt", swap target; a unit without discount hides the banner and the seller-discount row; a failed check is struck through; Arabic frequency maps to the English label | Robolectric compose test with `UnitDetailContent(state, backLabel, onBack, onIntent)` and `Fixtures.units` |
| Tab chrome on unit detail | `navigation/DealApp.kt` `originTab()`, `DealNavHost.kt` `tabBelow()` | Opening a unit from Buy keeps Buy selected and labels the back button "Buy"; a similar unit opened from a unit shows the arrow only; Home → unit selects Home | Robolectric navigation test like `DealAppNavigationTest` |
| Protection ViewModel | `feature/protection/ui/ProtectionViewModel.kt` | `buyer = true` in `SavedStateHandle` starts on Buyer, missing/false on Seller; `SideSelected` switches; `RulesClicked(side)` switches and sends `ScrollToRules`; `MainActionClicked` sends `OpenSell` on Seller and `OpenBuy` on Buyer; Terms → `OpenTerms`, WhatsApp → `OpenWhatsApp` | Copy `HomeViewModelTest`; build with `SavedStateHandle(mapOf("buyer" to true))` |
| Protection UI | `ProtectionScreen.kt`, `ProtectionSections.kt` | Seller side lists 9 numbered rules and 3 Not allowed lines, Buyer side 7 rules and 2 (hotline in the second); buyer fee title shows 1.25%; the safety section has no verify card; contact button reads List your unit / Browse units; tapping Terms & Conditions sends `TermsClicked`; RTL layout | Robolectric compose test with `ProtectionContent(state, onClose, onIntent)` and a recording `onIntent` |
| Home → Protection navigation | `DealNavHost.kt` `ProtectionRoute` | Buyer rules opens the page on the buyer side; Close returns to Home; List your unit opens the Sell tab and drops the page from the back stack | Extend `DealAppNavigationTest` (it already checks Seller rules opens the page) |
| Token refresh (single-flight) | `core/network/TokenAuthenticator.kt` | Five concurrent calls get 401 with the old token: exactly one `POST /api/auth/refresh`, all five retry with the new token; a retried call that gets 401 again is not retried; a 401 on a call sent without a bearer (login) returns null; a request whose token is older than the stored one retries without refreshing | MockWebServer + `InMemoryTokenStore` + a counting fake `TokenRefresher`; fire calls from several threads with `OkHttpClient.newCall().execute()` |
| Refresh outcome | `core/data/session/SessionTokenRefresher.kt` | Success saves the new tokens and keeps the old user when the response has none; 400/401/404 clears the session; network error and 500 keep it; a response without tokens counts as failure | MockWebServer `RefreshApi` + a fake store. `SessionStore` needs Android (Keystore), so put an interface in front of it or run under Robolectric with a fake Aead |
| Session repository | `core/data/session/SessionRepositoryImpl.kt` | Login saves the session and returns the mapped user; login 401 returns `Unauthorized` and saves nothing; `refreshCurrentUser` updates the stored user; logout clears locally even when the server call fails; `currentUser` emits null after logout | AuthResponse fixture from Swagger with made-up data (no real phone numbers) |
| Encrypted session store | `core/data/session/SessionStore.kt` | Save → new instance reads the same session (restart); clear removes it; a corrupted stored value reads as signed out and is removed | Instrumented test on a device (Android Keystore is not available on Robolectric) |
| Login ViewModel | `feature/auth/ui/LoginViewModel.kt` | Empty fields show the two required errors and call nothing; `0115` shows the invalid-mobile error; Arabic digits `٠١١٥...` become Latin; typing clears the field and form errors; success sends `LoggedIn`; `Unauthorized` and `Validation` show wrong-credentials, `Network` the network error; a second Submit while submitting is ignored | Copy `HomeViewModelTest`; a fake `SessionRepository` returning a set `ApiResult` |
| Mobile number rules | `feature/auth/domain/MobileNumber.kt` | `normalize` drops spaces and dashes, converts Arabic-Indic and Persian digits, caps at 11; `isValid` accepts 010/011/012/015 and rejects 013, 10 digits and 12 digits | Plain JUnit |
| Login UI and navigation | `LoginScreen.kt`, `DealNavHost.kt` `authGraph` | Password hidden until the eye is tapped; Done on the keyboard submits; X and a successful sign-in return to Account with the auth graph gone; Forgot password and Create one open their routes; RTL layout | Robolectric compose test with `LoginContent(state, onIntent)`; extend `DealAppNavigationTest` with a fake `SessionRepository` in `FakeDataModule` |
