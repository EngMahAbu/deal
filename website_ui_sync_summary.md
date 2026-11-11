# Context Summary: Website UI Synchronization (`fix/website-ui-sync`)

### 1. Goal
Synchronizing the DEAL Android app's UI, layouts, colors, icons, filters, and texts with the live website (`https://aqarnew-1.ai.studio`) page-by-page and section-by-section as directed by the business team.

---

### 2. Git & Branching
- **Branch**: `fix/website-ui-sync` (branched from `development`).
- **Strategy**: All small, separate UI fixes across the pages are combined onto this single branch.
- **Commits**: Conventional Commits format (`feat(...)`, `fix(...)`).
- **Never push or delete branches**: The owner handles pushes, PRs, and merges.

---

### 3. Workflow & Rules of Engagement
1. **No screenshots in chat**: Do not generate or send screenshots in responses; the user verifies everything directly on the emulator.
2. **Fast iteration**: Skip the unit test suite during intermediate iterations. Build and deploy directly using:
   - Build: `./gradlew assembleDebug`
   - Install to emulator: `adb -s 127.0.0.1:6555 install -r app/build/outputs/apk/debug/app-debug.apk`
   - Restart: `adb -s 127.0.0.1:6555 shell am force-stop com.korashigroup.deal && adb -s 127.0.0.1:6555 shell am start -n com.korashigroup.deal/.MainActivity`
3. **Target Device**: Genymotion emulator is at `127.0.0.1:6555`. Always pass `-s 127.0.0.1:6555` to all `adb` commands (a physical phone is also plugged in via USB).
4. **App Locale Switching**:
   - Arabic: `adb -s 127.0.0.1:6555 shell cmd locale set-app-locales com.korashigroup.deal --locales ar`
   - English: `adb -s 127.0.0.1:6555 shell cmd locale set-app-locales com.korashigroup.deal --locales en`
5. **Verification before commit**: Never commit automatically; wait for the user to verify on the emulator and approve ("great, commit and move on").
6. **Text & Color Consistency**: Check both English (`values-en/strings.xml`) and Arabic (`values/strings.xml`) against the live website JS bundle (`curl -s https://aqarnew-1.ai.studio/assets/index-*.js`) and proactively report any differences.
7. **Mobile-specific exceptions**: The unit card layout on mobile is intentionally different from the web card; preserve it as is.
8. **Design Tokens**: Colors (`colors.accent`, `colors.brand`, etc.), dimensions, and radii must only come from `core/designsystem/theme` tokens.

---

### 4. What Was Completed

#### Tab: Buy (`HomeScreen.kt`)
1. `4cfb912` **Hero Check Icons**: Changed check circle background from `accentLight` to solid orange `colors.accent` (`#CC4E08`).
2. `5cb6f51` **Top Bar & Quick Chips**:
   - Auth icon changed from logout arrow to login (`DealIcons.LogIn`).
   - Quick search chips updated to outline Lucide flame (`ic_flame`), `key-round` (`ic_key`), and wallet outline (`ic_wallet`).
3. `992bdd4` **Floating Support Buttons**: Added `NestedScrollConnection` so the floating WhatsApp & Call buttons smoothly fade/slide out on scroll down, and reappear on scroll up or tab change.
4. `a5cf89d` **Steps & Region Deals**:
   - Added 4 two-tone vector illustrations (`StepBudget`, `StepIntent`, `StepPapers`, `StepTransfer`).
   - "Where the deals are": count chips changed to navy (`colors.brand`), added "Cash from X" and "Up to Y off", added "Soon" (`قريباً`) for 0-count regions, and fixed image URLs.
5. `a5d91b1` **Offers Section & Buying Rules**:
   - Removed redundant "See all ->" text button from offers header.
   - Changed bottom "See all units" button from outlined to solid accent orange.
   - Converted Buying rules into a clean 2-column grid (`rules.chunked(2)`) with equal-height cards and rounded icon boxes.
6. `10be972` **Closing CTA Card**: Changed "See all offers" button in "Found one you like?" to solid accent orange (`colors.accent`) with white icon and bold white text.

#### Tab: Sell (Home Tab Sub-sections - `SellHomeSections.kt`)
1. `1e3ff16` **Hero Points & Pitch Card**:
   - Checkpoint checkmark circle kept solid orange `colors.accent`.
   - Point 1 highlights "free" / "مجانا" in bold `colors.accentLight`.
   - Removed 3 extra glass cards from hero and description text above "List your unit" button.
2. `fdf764a` **Comparison Section & Free Statement Strip**:
   - Replaced old benefit cards with `CompareSection` ("Before you decide") with centered headers, `UsCard` ribbon `★ Best & Safest For You`, 6 comparison points, and orange `List your unit now` button.
   - Added `SellStatementStrip` with `Free statement` button and warning hotline callout.
3. `d6119a9` **Why Sell Through DEAL & Calculator Share**:
   - Replaced share icon with Lucide `share-2` (`DealIcons.Share2`, `ic_share.xml`).
   - Centered "Why sell through" + DEAL logo + "?" title row; synced English strings.
   - Updated Statement card pill to "Free" on `colors.accentSoft` with `DealIcons.ClipboardCheck`.
   - Updated "No pressure" card with Lucide `scale` (`DealIcons.Scale`, `ic_scale.xml`).
4. `cbe6e25` **Selling Rules, FAQ & Bottom CTA**:
   - Replaced generic `SafetySection` with dedicated "Selling rules" (`SellRulesSection`): 6 rules in 2-column grid + `VerifyCard`.
   - Removed extra mobile navigation buttons.
   - Added 6-question "Common questions" FAQ accordion (`SellFaqSection`) before the closing card.
   - Updated bottom closing card "Get my statement" button to solid orange `colors.accent` with white text and `DealIcons.ClipboardCheck`.

#### Tab: Swap (Home Tab Sub-sections - `SwapHomeSections.kt`)
1. `1ee26b6` **Hero Copy & Action Button**:
   - Broke hero headline into two lines (`line1\nline2`).
   - Added clean paragraph break (`\n\n`) in `home_swap_body`.
   - Removed 4 bullet points and 3 glass tiles from hero card.
   - Removed subtitle description from "Swap your unit for another" pitch card.
   - Updated button icon to Lucide `repeat` (`DealIcons.Repeat`).
2. `d17af68` **Only on DEAL & Illustrative Swap Card**:
   - Synced 2nd point text to `...and we help you with that`.
   - Removed 3rd point and redundant "Swap your unit" button below points.
   - Updated illustrative card labels: "Your unit — today's price" / "وحدتك — سعرها النهارده" and "The other owner's unit — today's price" / "وحدة اللي هيبدل معاك — سعرها النهارده".
   - Updated illustrative numbers to `4M` vs `4.5M` with `500K EGP` difference.
   - Matched color of "You pay only the difference" / "تدفع الفرق بس" to `colors.onBrand.copy(alpha = 0.7f)`.
3. `436b3d1` **Swap Units Section & Card Badges**:
   - Styled section title "Units whose owners want to swap" / "وحدات أصحابها عايزين يبدّلوا" to `headlineSmall` in `colors.brand`.
   - Removed number count placeholder from section title.
   - Added `showDiscount: Boolean = true` to `UnitCard`, suppressed discount/in-budget chips in `SwapUnits`.
4. `fdee3b0` **Swap Rules, FAQ & Bottom CTA**:
   - Replaced generic `SafetySection` with dedicated "Swap rules" (`SwapRulesSection`): 6 rules in 2-column grid + `VerifyCard`.
   - Removed extra "Selling rules" and "Buying rules" navigation buttons.
   - Added 6-question "Common questions" FAQ accordion (`SwapFaqSection`).
   - Updated bottom closing card "Swap your unit" button to solid accent orange (`colors.accent`) with white text and `DealIcons.Repeat`.

#### Tab: Sell (Bottom Navigation Sell Form - `SellScreen.kt`, `SellUnitStep.kt`, `SellMoneyStep.kt`, `SellPapersStep.kt`, `SellSections.kt`)
1. `43f8ab6` **Step 1: Icons, Phone Country Code, Next Button & WhatsApp Contact**:
   - Replaced "What you paid" icon with Lucide `coins` (`DealIcons.Coins`, `ic_coins.xml`).
   - Converted mobile phone inputs to `DealPhoneField` with country code selector (`+20` default).
   - Added auto-mirrored arrow icon (`DealIcons.ArrowForward`) to "Next" button.
   - Updated WhatsApp hotline to `201019330286` in `SupportContacts.kt`.
   - Synced WhatsApp text under Next to centered `MessageCircle` with `sell_whatsapp`.
2. `31c57c4` **Step 2: Developer & Compound Hints, Removed Neighbourhood**:
   - Added `"the"` to `sell_developer_choose` and `sell_compound_developer_first`.
   - Removed the extra "Neighbourhood" field when area and location are chosen.
3. `412069e` **Step 2: Developer Dropdown Bottom Sheet**:
   - Converted Developer selection field to a read-only trigger opening a modal bottom sheet (`DeveloperPickerSheet`).
   - Added search text field and alphabetical indexed list with section headers.
4. `2f2f7ec` **Step 2: Area / Location Multi-selection Bottom Sheet**:
   - Converted Area / Location field to a read-only trigger opening a modal bottom sheet (`AreaLocationPickerSheet`).
   - Replaced two-tier selector with grouped hierarchical view: Area headers with location chips underneath.
5. `ff804e3` **Step 2: Unit Type Chips & Bedroom Incrementer**:
   - Changed unit types from dropdown menu to horizontal wrap flow chips.
   - Converted bedrooms input into a `- / +` numeric stepper with bounds (0 to 10+).
6. `f38ec34` **Step 2: Finished Step 2 Synchronization**:
   - Replaced dropdowns for Finishing, Delivery Status, and Views with horizontal wrap chips.
   - Converted Floor Number to dropdown picker with values Ground, 1st–10th+, Duplex, Penthouse.
   - Converted Unit Area (m²) and Garden Area (m²) to numeric fields with `m²` trailing adornment.
7. `1ceae24` **Step 3: Financial Details Step Synchronization**:
   - Synced Original Contract Price, Paid Cash, Remaining Amount, and Next Due Date fields with formatting.
   - Synced Installment Frequency wrap chips: Monthly, Quarterly, Semi-annually, Annually.
   - Matched Overprice / Discount calculation slider and toggles with website formulas.
8. `2b3f271` **Step 4: Papers & Verification Step Synchronization**:
   - Synced file upload tiles: Contract copy, Account statement, ID/Passport with upload state cards.
   - Synced checkboxes for agreement terms and data accuracy confirmation.

#### Tab: Swap (Bottom Navigation Swap Form - `SwapScreen.kt`)
1. `485f17f` **Header, Badges & Swap Steps**:
   - Synced "Only on DEAL" / "حصرياً على ديل" badge in header.
   - Synced swap workflow step cards (1: Tell us about your unit, 2: Choose what you want, 3: We find your match).
2. `d3b0d72` **Unified Swap Form & Dynamic Pickers**:
   - Merged "Your Unit" and "Target Unit" inputs into a unified card matching the website.
   - Wired Developer, Area/Location, and Unit Type bottom sheets for both sides of the swap.

#### Tab: Buy (Bottom Navigation Buy Screen & Filter Sheet - `BuyScreen.kt`, `BuyFilterSheet.kt`, `ActiveFilters.kt`, `ActiveFilterPills.kt`)
1. `528635c` **Search Bar, Quick Chips, Sort & Developer Aggregation**:
   - Synced "Selling a unit?" / "عندك وحدة عايز تبيعها؟" header link.
   - Unified search container with "Search" label and Lucide `SlidersHorizontal` "Filter" button.
   - Added search autocomplete dropdown for Compounds (`DealIcons.Landmark`) and Developers (`DealIcons.Building`) with pluralized unit counts.
   - Grouped developers by base Arabic name `rawAr.split('(')[0].trim()` matching website's `As(x)` logic (merging Palm Hills & Badya into 14 units at #1).
   - Implemented 3 quick chips under search: "Top deals", "Ready now", "Low monthly".
   - Aligned sort row (count on start, sort dropdown on end) and synced sort labels ("Biggest savings", "Lowest monthly", "Soonest delivery", "Largest", etc.).
2. `6ab8a11` **Unit Card Icons, Colors & Savings Footnote Placement**:
   - Created `ic_flame_filled.xml` and added `DealIcons.FlameFilled` for filled flame icon on the discount badge (`"150K EGP off"`).
   - Changed favorite heart button active tint from red (`colors.danger`) to orange (`colors.accent`), matching website's `fill-accent-bright`.
   - Relocated savings note footnote from above the cards to below the unit cards at the bottom of the list.
   - Synced savings note copy:
     - **EN**: *"Savings are against the developer's price when the listing went up — an estimate."*
     - **AR**: *"التوفير محسوب على سعر المطور وقت نشر الإعلان، وهو تقديري."*
3. `a42cd09` **Filter Badge, Active Pills, Clear-All Visibility & Budget Text**:
   - Added `ActiveFilter.Discounted` to `ActiveFilters.kt` whenever `discounted` is active (via "Top deals" quick chip or "Below what was paid only" in the filter sheet).
   - Incremented badge count on the **Filter** button (`Filter 1`, `Filter 2`, etc.) when "Top deals" is active.
   - Added removable active pill:
     - **EN**: `"Below what was paid"`
     - **AR**: `"أقل من المدفوع"`
   - Matched delivery active pill label in English to `"Ready"` (matching website `Ready ✕` instead of `"Ready to move"`).
   - Moved `"Clear all"` link to the end of the active pills row (`[Chip ✕] [Chip ✕] Clear all`).
   - Added `sheet.hasFilters` in `BuyFilterSheet.kt` to hide `"Clear all"` in the sheet header when no filters are active.
   - Synced Budget filter text with website:
     - `filters_budget`: `"Search by budget"` (AR: `"دوّر بميزانيتك"`)
     - `filters_cash`: `"Cash you have"` (AR: `"معاك كاش قد إيه؟"`)
     - `filters_monthly`: `"Monthly you can pay"` (AR: `"تقدر تدفع كام في الشهر؟"`)

#### Tab: Account & Sell Request Screen (`AccountScreen.kt`, `SellRequestScreen.kt`, `SellRequestSections.kt`, `SellRequestWizard.kt`)
1. **Account Screen Sync**:
   - Kept "Log out" button on app.
   - Synced Member since date format, "Comparing" balance scale icon (`DealIcons.Scale`), "Offers & negotiation" card styling with swap horizontal icon, orange accent on "List a unit" and search icon button.
   - Synced date format on request card (`28 Oct 2026`) and bottom text.
   - Replaced placeholder navigation on "Sell requests" card with smooth scroll down to the requests list.
   - Connected empty compare and offers screens.
2. **Sell Request Screen & Multi-Step Wizard Sync**:
   - Implemented 5-step details wizard (`Specs`, `Installments`, `Dues & fees`, `Sell faster?`, `Documents`).
   - Synced Step 3 (Dues & fees): danger/red switch card with soft red background (`#FFF1F2`), overdue amount with `EGP` suffix, checkbox "Deduct from my payout; buyer settles it with the developer".
   - Synced wizard bottom bar: square orange accent (`colors.accent`) back button with white arrow, and primary "Save & next" button.
   - In Request Overview:
     - Automatically hides progress card when `detailsPercent == 100` (e.g. once Step 3 is completed).
     - "Unit photos" section is displayed at the top: `Unit photos` title with `f.length / 12` counter, subtitle (`Buyers see these once the unit is listed — the first photo is the cover`), 3-column grid (aspect ratio 4:3) with orange `Cover` badge and delete `✕` button on photos, dashed "Add photos" tile, and footer caption (`Up to 12 photos — JPG, PNG or WEBP`).
     - Removed redundant separate `Documents` card from overview page.
     - Synced `Where is my request?` timeline: Step 2 magnifying glass `Search` icon, Step 4 text "A buyer is interested in your unit" / "We agree the transfer date with you" (AR: `مشتري مهتم بوحدتك` / `ونتفق معاك على ميعاد التنازل`), Step 5 `Handshake` icon.
     - Synced `You'll receive` card numbers, cheque subtitle, zero fee row, and real-estate disposal tax disclaimer footnote.
     - Wired multi-image photo picker and remove intent.
     - Restructured `RequestHeader` from horizontal `Row` to vertical `Column` so the compound name spans the full width horizontally without line-breaking down into single-word lines, with `"Talk to your advisor"` placed cleanly below it.

---

### 5. Active Context
- **Branch**: `fix/website-ui-sync`
- **Working Tree**: Modified files in `feature/sell`, `strings.xml`. Tested and verified on Genymotion emulator (`127.0.0.1:6555`).
- **Target Device**: Genymotion emulator at `127.0.0.1:6555`.
- **Status**: Ready for user review and commit approval!
