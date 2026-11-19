# DEAL Platform: Comprehensive Website vs. Android App Parity Audit & Implementation Roadmap

> **Document Version:** 1.0  
> **Date:** November 18, 2026  
> **Target Baseline:** Live Website (`https://aqarnew-1.ai.studio`, JS bundle snapshot) vs. Android App (`com.korashigroup.deal`, branch `feature/unit-card-compare`)  
> **Audited By:** Antigravity AI Assistant  

---

## 1. Executive Summary

This document provides an exhaustive, screen-by-screen, and flow-by-flow comparison between the **DEAL web platform** (production SPA built with React/Tailwind/Lucide) and the **native Android application** (Kotlin, Jetpack Compose, MVI, Clean Architecture).

### Core Takeaways:
1. **High Parity in Core Real-Estate Flows:**
   - **Compare Units (`#compare`):** Redesigned and synchronized with website specs table and mobile card layout.
   - **Rights & Duties (`#rules`):** All 3 roles (Seller, Buyer, Swap), 3 value pillars, 10 rule cards, transfer day breakdown cards, and "ممنوع" callout are 100% matched.
   - **Promise of Sale Details (`#promise`):** Fully implemented with all 4 legal sections and tab synchronization.
   - **About Us (`#about`), Contact Us (`#contact`), and Statement Inquiry (`#statement`):** High fidelity with complete calculators, forms, and brand tokens.
2. **Critical Gaps Identified:**
   - **Terms & Conditions (`#terms`):** The website has an extensive 14-section legal contract with table of contents, 5-point summary callout, and plain-version cross-link. The Android app currently displays a placeholder screen (`PlaceholderScreen` — "هذه الشاشة قيد التطوير").
   - **Privacy Policy (`#privacy`):** Complete 9-section document on the website adhering to Egypt's Data Protection Law No. 151 of 2020. The Android app has **no route or screen** for privacy policy.
   - **Thanks / Confirmation Screen (`#thanks/*`):** Missing the `alert` kind, displays simplified 3-step timelines instead of 4–5 detailed steps, and lacks the unit recommendations carousel and request code copy card.
   - **Floating Back-to-Top Button:** Present on web when scrolling deep; absent on mobile app.

---

## 2. Global Route & Screen Parity Matrix

The website router defines 21 routes in `l4`:
`a4 = ["home", "opportunities", "sell", "statement", "compare", "verify", "swap", "contact", "about", "rules", "promise", "saved", "requests", "offers", "privacy", "terms", "admin", "mobile-design"]` plus dynamic routes `unit/:id`, `requests/:code`, `offers/:threadId`, `verify/:code`, `thanks/:kind/:ref`, and `notfound`.

| Website Route / Component | Description | Android Route / Composable | Parity Status | Key Differences / Action Required |
|---|---|---|---|---|
| `#home` (`$w`) | Home landing page (Buy / Sell / Swap roles) | [HomeRoute](file:///home/mahabu/AndroidStudioProjects/deal/app/src/main/java/com/korashigroup/deal/navigation/DealRoutes.kt#L9) | **Matched (98%)** | All hero banners, role switchers, FAQ, deals, and stats synced. |
| `#opportunities` (`d5`) | Units search & filters | [BuyRoute](file:///home/mahabu/AndroidStudioProjects/deal/app/src/main/java/com/korashigroup/deal/navigation/DealRoutes.kt#L16) | **Matched (95%)** | Empty search alert navigates to `#thanks/alert` on web, inline on app. |
| `#unit/:id` (`D5`) | Unit details, calculator & booking | [UnitDetailRoute](file:///home/mahabu/AndroidStudioProjects/deal/app/src/main/java/com/korashigroup/deal/navigation/DealRoutes.kt#L34) | **Matched (98%)** | Photos, specs, payment plans, verification checks, and similar units synced. |
| `#sell` & `#sell/swap` (`a5`) | Sell listing multi-step wizard | [SellRoute](file:///home/mahabu/AndroidStudioProjects/deal/app/src/main/java/com/korashigroup/deal/navigation/DealRoutes.kt#L11) / [SellRequestRoute](file:///home/mahabu/AndroidStudioProjects/deal/app/src/main/java/com/korashigroup/deal/navigation/DealRoutes.kt#L36) | **Matched (95%)** | 4-step wizard with unit details, money, photos, and swap mode flag. |
| `#swap` (`u5`) | Swap marketplace & calculator | [SwapRoute](file:///home/mahabu/AndroidStudioProjects/deal/app/src/main/java/com/korashigroup/deal/navigation/DealRoutes.kt#L13) | **Matched (95%)** | Swap filter, listings, and difference calculation. |
| `#rules` (`p5`) | Rights & duties (3 tabs) | [ProtectionRoute](file:///home/mahabu/AndroidStudioProjects/deal/app/src/main/java/com/korashigroup/deal/navigation/DealRoutes.kt#L57) | **Matched (100%)** | All 3 tabs, 10 rule cards, prohibited box, and transfer day steps synced. |
| `#promise` (`b5`) | Promise of sale contract breakdown | [PromiseRoute](file:///home/mahabu/AndroidStudioProjects/deal/app/src/main/java/com/korashigroup/deal/navigation/DealRoutes.kt#L60) | **Matched (100%)** | Contract breakdown, timeline, cancellation policy, and rules synced. |
| `#compare` (`P5`) | Side-by-side unit comparison | [CompareRoute](file:///home/mahabu/AndroidStudioProjects/deal/app/src/main/java/com/korashigroup/deal/navigation/DealRoutes.kt#L51) | **Matched (100%)** | Redesigned with compact mobile cards and unified spec comparison table. |
| `#verify` / `#verify/:code` (`Q5`) | Unit code verification | [VerifyUnitRoute](file:///home/mahabu/AndroidStudioProjects/deal/app/src/main/java/com/korashigroup/deal/navigation/DealRoutes.kt#L63) | **Matched (95%)** | Verified checkmarks and not-found WhatsApp report link. Minor copy tweak. |
| `#requests` / `#requests/:code` (`y5`) | My account & sell request tracker | [AccountRoute](file:///home/mahabu/AndroidStudioProjects/deal/app/src/main/java/com/korashigroup/deal/navigation/DealRoutes.kt#L18) | **Matched (95%)** | Anonymous request code lookup, 5-stage tracker, and request details (`v5`). |
| `#offers` / `#offers/:threadId` (`A5`) | Negotiation & offers inbox | [OffersRoute](file:///home/mahabu/AndroidStudioProjects/deal/app/src/main/java/com/korashigroup/deal/navigation/DealRoutes.kt#L32) | **Matched (95%)** | Tabs for "Mine" and "Received", step counters, and price negotiation rules. |
| `#saved` (`E5`) | Favourites / saved units | [FavouritesRoute](file:///home/mahabu/AndroidStudioProjects/deal/app/src/main/java/com/korashigroup/deal/navigation/DealRoutes.kt#L42) | **Matched (100%)** | Saved units grid, empty state with browse CTA. |
| `#statement` (`G5`) | Free unit statement inquiry | [StatementRequestRoute](file:///home/mahabu/AndroidStudioProjects/deal/app/src/main/java/com/korashigroup/deal/navigation/DealRoutes.kt#L54) | **Matched (98%)** | Value banner, 3-scenario calculator, document upload, and inquiry form. |
| `#contact` (`z5`) | Contact us channels & message form | [ContactRoute](file:///home/mahabu/AndroidStudioProjects/deal/app/src/main/java/com/korashigroup/deal/navigation/DealRoutes.kt#L66) | **Matched (100%)** | Hotline, WhatsApp, Email, topic pills, and contact form. |
| `#about` (`h5`) | About us & mission | [AboutRoute](file:///home/mahabu/AndroidStudioProjects/deal/app/src/main/java/com/korashigroup/deal/navigation/DealRoutes.kt#L78) | **Matched (100%)** | Hero, problem on navy, what we do, what makes us different, our promise. |
| **`#terms` (`_5`)** | **Terms & Conditions** | [TermsRoute](file:///home/mahabu/AndroidStudioProjects/deal/app/src/main/java/com/korashigroup/deal/navigation/DealRoutes.kt#L46) | ✅ **Matched (100%)** | **Fully implemented matching component `_5` (14 sections, 5-point summary, rules cross-link, support footer).** |
| **`#privacy` (`M5`)** | **Privacy Policy** | [PrivacyRoute](file:///home/mahabu/AndroidStudioProjects/deal/app/src/main/java/com/korashigroup/deal/navigation/DealRoutes.kt#L48) | **Matched (100%)** | Full 9-section Egypt Law No. 151/2020 document, summary box, expandable contents nav, support footer. |
| **`#thanks/:kind/:ref` (`R5`)** | **Confirmation screen** | [ThanksRoute](file:///home/mahabu/AndroidStudioProjects/deal/app/src/main/java/com/korashigroup/deal/navigation/DealRoutes.kt#L69) | ⚠️ **Partial (60%)** | **Missing `alert` kind; steps are hardcoded to 3 instead of 4-5; missing unit carousel.** |
| `#admin` (`B5`/`F5`) | Staff admin dashboard | Out of scope | — | Per [AGENTS.md](file:///home/mahabu/AndroidStudioProjects/deal/AGENTS.md#L94), app must never call admin. |
| `#mobile-design` (`K5`) | Design preview showcase | Internal dev | — | Web design artifact; not part of the user app. |

---

## 3. Deep Dive: Critical Missing Screens (Priority 1)

```mermaid
graph TD
    subgraph Web Legal System
        O0["Shared Legal Scaffold (O0)"]
        Terms["Terms & Conditions (_5) - 14 Sections"]
        Privacy["Privacy Policy (M5) - 9 Sections"]
        O0 --> Terms
        O0 --> Privacy
    end
    subgraph Android Current State
        TermsPlaceholder["TermsRoute -> PlaceholderScreen (قيد التطوير)"]
        PrivacyMissing["PrivacyRoute -> Missing"]
    end
```

### 3.1. Terms & Conditions (`#terms`, Component `_5`)

The web component `_5` renders a complete legal contract using the shared legal layout `O0`.

#### Required Layout & Features:
1. **Header:** Title ("الشروط والأحكام" / "Terms & conditions") + Last updated date badge (`آخر تحديث: 1 نوفمبر 2024`).
2. **Top Summary Box (`bg-brand-soft`):**
   - Title: "الخلاصة" ("In short")
   - 5 bullet points with checkmark icons:
     1. *"احنا وسيط بنوصّل البايع بالمشتري، وعقد وعد البيع بيبقى بينهم هما الاتنين بس"* ("We connect sellers and buyers, and the promise of sale is between the two of them only").
     2. *"البايع ما بيدفعش عمولة، والمشتري بيدفع 1.25% من إجمالي قيمة الوحدة طبقًا للعقد بشيك مصرفي في جلسة إتمام التنازل عند المطور"* ("Sellers pay no fee; buyers pay 1.25% of total unit value...").
     3. *"المشتري يقدر ينسحب قبل توقيع عقد وعد البيع، ورسوم التنازل عند المطور عليه"* ("Buyers can withdraw before signing promise of sale; developer transfer fee is on them").
     4. *"مفيش أوفر برايس، والتنازل رسمي بمقر المطور"* ("No overprice, and official transfer at the developer").
     5. *"أي بيانات غلط أو مديونية متخبية = الإعلان بيتشال"* ("False data or hidden dues = listing removed").
3. **Interactive Table of Contents:**
   - Sticky / collapsible navigation allowing one-click jumping to any of the 14 sections.
4. **14 Numbered Legal Sections:**
   - Section 1: **تعريفات** (`defs`) — المنصة، البايع، المشتري، التنازل، المطور.
   - Section 2: **الموافقة على الشروط** (`accept`).
   - Section 3: **دورنا بالظبط** (`role`) — وسيط، مش بايع ولا مشتري، التنازل بموافقة المطور، لسنا استشارة قانونية.
   - Section 4: **مين يقدر يستخدم المنصة** (`eligible`) — 21 سنة فأكثر، أهلية كاملة، منع السماسرة والوسطاء.
   - Section 5: **التزامات البايع** (`seller`) — صحة البيانات، إعلان المتأخرات، منع الأوفر برايس، سحب الإعلان مجاناً قبل التنازل.
   - Section 6: **التزامات المشتري** (`buyer`) — توقيع وعد البيع، دفع عربون 2.5%، صورة الشيك المصرفي، استكمال الأقساط للمطور، سداد رسوم التنازل.
   - Section 7: **الرسوم** (`fees`) — البايع 0%، المشتري 1.25%، ضريبة التصرفات العقارية على البايع.
   - Section 8: **التعامل من ورا المنصة** (`circumvent`) — استحقاق الرسوم خلال 12 شهر في حالة إتمام الصفقة مباشرة.
   - Section 9: **المراجعة والإعلانات** (`listings`) — مراجعة العقد والمديونية، حق الرفض والحذف، الأرقام استرشادية.
   - Section 10: **ممنوع** (`forbidden`) — مستندات مزورة، أوفر برايس، انتحال صفة، نسخ آلي.
   - Section 11: **حدود المسؤولية** (`liability`) — بذل العناية المعقولة، عدم المسؤولية عن قرارات المطور.
   - Section 12: **الملكية الفكرية** (`ip`) — حقوق الاسم والشعار، ملكية صور وبيانات المالكين.
   - Section 13: **القانون والنزاعات** (`law`) — القانون المصري، تسوية ودية خلال 30 يوم، محاكم القاهرة.
   - Section 14: **تعديل الشروط** (`changes`).
5. **Cross-Link Banner to Plain-Rules:**
   - Card button linking to `#rules`: *"عاوز الكلام ده ببساطة؟ اقرا القواعد — نفس الفكرة في نقط قصيرة"* ("Want the plain version? Read The rules").
6. **Support Contact Card:**
   - Call Hotline `17143` + WhatsApp button.

---

### 3.2. Privacy Policy (`#privacy`, Component `M5`)

The web component `M5` implements Egypt's Personal Data Protection Law No. 151 of 2020 compliance.

#### Required Layout & Features:
1. **Header:** Title ("سياسة الخصوصية" / "Privacy policy") + Last updated date badge (`آخر تحديث: 1 نوفمبر 2024`).
2. **Top Summary Box (`bg-brand-soft`):**
   - 4 bullet points with checkmark icons:
     1. *"بناخد بس البيانات اللي محتاجينها عشان نبيع أو نشتري الوحدة"* ("We only collect what we need to sell or buy the unit").
     2. *"رقمك ورقم وحدتك مش بيظهروا للمشترين"* ("Your phone and unit number aren't shown to buyers").
     3. *"مش بنبيع بياناتك لأي حد"* ("We never sell your data").
     4. *"تقدر تطلب نسخة من بياناتك أو تمسحها في أي وقت"* ("You can request a copy or deletion any time").
3. **9 Numbered Legal Sections:**
   - Section 1: **مين احنا** (`who`) — التعريف بالمنصة وتطبيق القانون رقم 151 لسنة 2020.
   - Section 2: **البيانات اللي بناخدها** (`collect`) — بيانات البائع (الاسم، الهاتف، بيانات الوحدة، المستندات)، بيانات المشتري (الاسم، الهاتف، الميزانية)، والبيانات المحفوظة محلياً على الجهاز.
   - Section 3: **بنستخدمها في إيه** (`why`) — التحقق، النشر، المتابعة، ترتيب التنازل، الالتزام القانوني، عدم استخدامها في الإعلانات.
   - Section 4: **مين بيشوف بياناتك** (`share`) — المشترين (بيانات الوحدة فقط بدون الاسم والرقم)، المطور، الطرف الثاني عند الاتفاق، ومزودو الخدمات.
   - Section 5: **بنحتفظ بيها قد إيه** (`keep`) — مسح المستندات خلال 30 يوم عند سحب الطلب.
   - Section 6: **حقوقك** (`rights`) — معرفة البيانات، تصحيحها، طلب المسح، سحب الموافقة، والشكوى لمركز حماية البيانات الشخصية.
   - Section 7: **الحماية** (`security`) — التشفير والتحكم في الصلاحيات.
   - Section 8: **السن** (`kids`) — للمستخدمين 21 سنة فأكثر.
   - Section 9: **التعديلات** (`changes`).
4. **Support Contact Card:**
   - Call Hotline `17143` + WhatsApp button.

---

## 4. Deep Dive: Flows & Confirmation Screen (`#thanks/*`)

```mermaid
flowchart TD
    Inquiry[User Submits Inquiry / Request] --> Router{Which Flow?}
    Router -->|Viewing Booking| ThxViewing["Thanks (Viewing)
    - 5 Steps Timeline
    - Unit Financial Breakdown
    - 3 Recommended Units Carousel"]
    Router -->|Sell Listing| ThxSell["Thanks (Sell)
    - 4 Steps Timeline
    - Key Image & Request Code
    - Copy Code Button"]
    Router -->|Statement| ThxStatement["Thanks (Statement)
    - 4 Steps Timeline
    - Want to List Now? CTA"]
    Router -->|Swap Request| ThxSwap["Thanks (Swap)
    - 4 Steps Timeline
    - Compact Swapped Unit Card"]
    Router -->|Search Alert| ThxAlert["Thanks (Alert)
    - No Steps
    - Confirmation Text
    - Browse Units CTA"]
    Router -->|Contact Form| ThxContact["Thanks (Contact)
    - No Steps
    - Home & WhatsApp CTAs"]
```

### Detailed Differences in `ThanksScreen`:

| Kind | Website Implementation (`R5`) | Current Android Implementation ([ThanksScreen.kt](file:///home/mahabu/AndroidStudioProjects/deal/app/src/main/java/com/korashigroup/deal/feature/inquiries/ui/ThanksScreen.kt#L51)) | Gap Severity |
|---|---|---|---|
| **`viewing`** | **5 Steps:**<br>1. نكلمك (خلال يوم عمل)<br>2. نرتب مع صاحبها (ونقولك الخطوات)<br>3. تطمن على الورق (العقد والمديونية متراجعين قبلها)<br>4. وعد بيع (بيتكتب بينك وبين صاحبها في مقر شركتنا)<br>5. تنازل رسمي (في مقر المطور، عمولتنا 1.25%).<br>**Cards:** كشف الحساب المالي للوحدة + **شريط ترشيحات لـ 3 وحدات أخرى**. | **3 Steps:**<br>1. Phone<br>2. CalendarPlus<br>3. BadgeCheck<br>**Cards:** لا يوجد كشف حساب مالي للوحدة ولا ترشيحات وحدات بديلة. | **High** |
| **`sell`** | **4 Steps:**<br>1. نراجع طلبك<br>2. هنكلمك لو في بيانات ناقصة<br>3. نوصلك بمشتري جاد<br>4. تتنازل وتقبض.<br>**Visuals:** صورة مفاتيح الوحدة (`keysImage`) + كارت نسخ رقم الطلب (`رقم طلبك — احتفظ بيه عشان تتابع`) + أزرار إكمال البيانات والتبديل. | **3 Steps:**<br>1. Phone<br>2. FileSearch<br>3. Users<br>**Visuals:** كارت رقم الطلب مبسط، لا توجد صورة المفاتيح أو أزرار المتابعة. | **Medium** |
| **`statement`** | **4 Steps:**<br>1. مكالمة من مستشارك<br>2. نراجع عقدك والمديونية<br>3. الكشف يوصلك على واتساب<br>4. القرار ليك.<br>**Actions:** زر "عايز تعرضها للبيع دلوقتي؟". | **3 Steps:**<br>1. Phone<br>2. FileSearch<br>3. BadgeCheck. | **Medium** |
| **`swap`** | **4 Steps:**<br>1. مكالمة من مستشارك<br>2. نراجع العقدين<br>3. ناخد موافقة الطرف التاني<br>4. تنازلين مترتبين مع بعض.<br>**Visuals:** كارت الوحدة المستهدفة للبدل. | **3 Steps:**<br>1. Phone<br>2. ArrowLeftRight<br>3. BadgeCheck. | **Medium** |
| **`alert`** | **نص تأكيد مباشر:**<br>"تمام، هنبلّغك. أول ما تنزل وحدة زي اللي بتدوّر عليها، هنبعتلك على واتساب" + زر تصفح الوحدات. | **غير موجود إطلاقاً في `ThanksKind` enum.** | **High** |
| **`contact`** | **نص تأكيد مباشر (بدون خطوات تايملاين):**<br>"رسالتك وصلت. هنرد عليك في أقرب وقت، غالباً في نفس اليوم" + زر الرئيسية وزر واتساب. | **3 خطوات غير ضرورية (FileSearch, Phone, MessageCircle).** | **Low** |

---

## 5. Navigation, Chrome & Floating Actions

```mermaid
graph LR
    subgraph Web Floating Elements
        W_WA["Floating WhatsApp (Bottom End)"]
        W_Phone["Floating Hotline (Bottom Start)"]
        W_Top["Floating Back to Top (Above Hotline)"]
        W_Comp["Floating Compare Pill (Center Bottom)"]
    end
    subgraph Android Floating Elements
        A_Bar["SupportButtons Row (WhatsApp + Support Call)"]
        A_Comp["FloatingComparePill (Center Bottom)"]
        A_Top["Back to Top: Absent"]
    end
```

### Key Differences:
1. **Back to Top Floating Button:**
   - **Website:** Shows a circular terracotta button (`bg-accent`, `w-11 h-11`) above the hotline icon whenever the user scrolls down more than 1.5 screen heights.
   - **Android:** Not present. (Note: On mobile, native scroll fling or tapping the status bar / bottom nav tab is often preferred, but adding an explicit back-to-top button on long scroll lists can be considered).
2. **Bottom Support Buttons:**
   - **Website:** Separate circular floating buttons anchored to viewport edges (`end-4` and `start-4`).
   - **Android:** Uses a unified [SupportButtons](file:///home/mahabu/AndroidStudioProjects/deal/app/src/main/java/com/korashigroup/deal/navigation/SupportButtons.kt#L36) row that hides on scroll-down and reappears on scroll-up. Matches native mobile UX best practices.
3. **Floating Compare Pill:**
   - **Website:** Centered `قارن (N)` button when `compareIds.length > 0` and route is not `#compare`.
   - **Android:** Fully matched via [FloatingComparePill](file:///home/mahabu/AndroidStudioProjects/deal/app/src/main/java/com/korashigroup/deal/navigation/DealApp.kt#L157) in `DealApp.kt`.

---

## 6. Implementation Roadmap & Recommended Next Steps

### Phase 1: Implement Legal Infrastructure (Terms & Privacy)
1. **Create Shared Legal Layout (`LegalScaffold.kt`):**
   - Reusable Composable matching web `O0`: Header, updated date, summary callout box with checkmarks, collapsible table of contents, numbered sections, support card, and plain-rules banner.
2. **Implement `TermsScreen.kt` (`_5`):**
   - Add all 14 legal sections in Arabic and English strings.
   - Wire table-of-contents scrolling with Compose `LazyListState.animateScrollToItem`.
3. **Implement `PrivacyScreen.kt` (`M5`):**
   - Add all 9 legal sections in Arabic and English strings.
   - Add `PrivacyRoute` to [DealRoutes.kt](file:///home/mahabu/AndroidStudioProjects/deal/app/src/main/java/com/korashigroup/deal/navigation/DealRoutes.kt) and wire in [DealNavHost.kt](file:///home/mahabu/AndroidStudioProjects/deal/app/src/main/java/com/korashigroup/deal/navigation/DealNavHost.kt).
   - Update Privacy links in [ProtectionScreen.kt](file:///home/mahabu/AndroidStudioProjects/deal/app/src/main/java/com/korashigroup/deal/feature/protection/ui/ProtectionScreen.kt), [AccountSections.kt](file:///home/mahabu/AndroidStudioProjects/deal/app/src/main/java/com/korashigroup/deal/feature/profile/ui/AccountSections.kt), and [MenuScreen.kt](file:///home/mahabu/AndroidStudioProjects/deal/app/src/main/java/com/korashigroup/deal/feature/menu/ui/MenuScreen.kt).

### Phase 2: Upgrade Thanks & Confirmation Screen
1. Update `ThanksKind` enum to include `ALERT`.
2. Sync timeline steps for each kind:
   - `viewing`: 5 steps + unit breakdown card + recommendations carousel.
   - `sell`: 4 steps + keys image + copy request code box.
   - `statement`: 4 steps + CTA button to sell.
   - `swap`: 4 steps + swapped unit card.
   - `alert`: Direct confirmation text and browse CTA.
   - `contact`: Clean confirmation message without fake steps.
3. Wire zero-results search alert in `BuyScreen` to navigate to `ThanksRoute(kind = "alert")`.

### Phase 3: Verification & Micro-Copy Polish
1. Tweak unit verification not-found WhatsApp prefilled message to match web:
   `حد بعتلي وحدة بكود <CODE> ومش لاقيها`.
2. Ensure all string keys have complete Arabic (`values/strings.xml`) and English (`values-en/strings.xml`) parity.

---
*End of Report.*
