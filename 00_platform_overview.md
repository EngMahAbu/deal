# DEAL — Platform Overview & Extracted Intelligence

> **Source**: Static analysis of `https://aqarnew-1.ai.studio/#` — HTML shell, Tailwind CSS v4.3.3 bundle, and minified Vite JS bundle.
>
> **Generated**: 2026-10-26

---

## 1. What Is DEAL?

**DEAL** (ديل) is a **real estate resale brokerage platform** serving the **Egyptian market**. It specialises in **secondary-market compound/developer units** — properties originally purchased on installment plans from developers that the current owner wants to exit.

### The Problem It Solves

Egyptian buyers who purchased compound units on multi-year installment plans often want to exit their contracts. The only official option is **cancelling with the developer**, which incurs heavy penalties (the developer deducts a percentage and refunds the rest over 3–7 years). DEAL provides a better alternative: **sell the unit on the open market** and recover the paid cash immediately.

### Core Tagline (from meta tags)

> **Arabic**: ديل | أول بيت أحلام بأحسن سعر — شقق، فيلات، تاون هاوس  
> **English**: DEAL — Your dream home at the best price

### Business Model

| Party | Fee |
|-------|-----|
| **Seller** | Pays **nothing** — key differentiator |
| **Buyer** | Pays a configurable `buyerFeePercent`% of the contract price, **only after the transfer is signed** |

---

## 2. Screens & Navigation (Hash Router SPA)

The website is a **single-page application** using a hash-based router (`/#route`).

| Screen | Route | Description |
|--------|-------|-------------|
| **Home / Landing** | `#home/` | Hero section with brand imagery, value proposition, trust signals, cancellation calculator, and featured/latest units |
| **Unit Detail** | `#unit/{id}` | Full property view — image carousel, price breakdown (cash price, installment plan, monthly payments), area, bedrooms, compound info, developer, delivery status, share button, offer CTA |
| **Sell Request** | `#sell` | Multi-step seller form: upload contract pages, payment schedule, unit plan/photos, enter unit details |
| **Offers Sent** | `#offers/` | Buyer's sent offers list with negotiation thread |
| **Offers Received** | `#offers/received` | Seller's incoming offers view |
| **Verify** | `#verify/` | Unit verification flow (developer account statement matching, contract validation) |
| **Mobile Design** | `#mobile-design` | Internal design reference for the native mobile app |

> [!NOTE]
> Auth screens (login, register, OTP) appear to be handled as **modal overlays** rather than separate routes — triggered by protected actions.

---

## 3. User Journeys

### 3.1 Seller Flow

```
Register (phone + OTP)
    → Submit Sell Request
        → Upload: contract pages, payment schedule, unit photos
        → Enter: compound, area, bedrooms, prices, installment details
    → Unit Verification (developer account statement check)
    → Unit Goes Live
    → Receive Offers
    → Negotiate (offer → counter → accept/reject)
    → Deal Closes (transfer signed, DEAL collects buyer fee)
```

### 3.2 Buyer Flow

```
Browse / Search Units (filter by region, compound, developer, price, area, bedrooms)
    → View Unit Detail
        → See: cash price, monthly installments, delivery status, developer info
    → Submit Offer (price offer)
    → Negotiate (counter-offer rounds)
    → Accept & Sign
    → Pay DEAL's buyer fee
```

### 3.3 Inquiry Types

| Inquiry Type | Endpoint | Purpose |
|-------------|----------|---------|
| **Contact** | `POST /inquiries/contact` | General contact / question about a unit |
| **Swap** | `POST /inquiries/swap` | Exchange units — "I'll swap my unit for another" |
| **Statement** | `POST /inquiries/statement` | Request developer account statement for a unit |
| **Alert** | `POST /inquiries/alert` | Subscribe to notifications for matching units |

### 3.4 Offer Negotiation State Machine

```
offer → counter → counter → ... → accept
                                 → reject
                                 → withdraw
                                 → expire (timeout)
```

Offer types (enum `Pn`):
- `offer` — initial offer
- `counter` — counter-offer
- `accept` — deal accepted
- `reject` — offer rejected
- `withdraw` — party withdrew
- `expire` — timed out

---

## 4. API Endpoints (Extracted from JS Bundle)

**Base URL**: `https://forsa-h3bmgghpcybshtfg.westus3-01.azurewebsites.net`

### 4.1 Authentication

| Method | Path | Purpose |
|--------|------|---------|
| `POST` | `/auth/register/start` | Begin registration (send OTP to phone) |
| `POST` | `/auth/register` | Complete registration |
| `POST` | `/auth/login` | Login with credentials |
| `POST` | `/auth/otp/request` | Request new OTP |
| `POST` | `/auth/password/reset` | Reset password |
| `GET` | `/auth/me` | Get current user profile |
| `POST` | `/auth/logout` | Logout / invalidate session |

### 4.2 Units & Sell Requests

| Method | Path | Purpose |
|--------|------|---------|
| `POST` | `/me/sell-requests` | Submit a new unit for sale |
| `GET` | `/me/sell-requests` | List seller's own submitted units |

### 4.3 Offers

| Method | Path | Purpose |
|--------|------|---------|
| `POST` | `/offers` | Submit a new offer on a unit |
| `GET` | `/me/offers` | List buyer's sent offers |
| `GET` | `/me/offers/received` | List seller's received offers |

### 4.4 Inquiries

| Method | Path | Purpose |
|--------|------|---------|
| `POST` | `/inquiries/contact` | Contact inquiry |
| `POST` | `/inquiries/swap` | Swap inquiry |
| `POST` | `/inquiries/statement` | Statement request |
| `POST` | `/inquiries/alert` | Set up unit alert |

### 4.5 Favourites & Notifications

| Method | Path | Purpose |
|--------|------|---------|
| `POST` | `/me/favorites/sync` | Sync favourites list |
| `GET` | `/me/notifications` | Get user notifications |
| `POST` | `/me/notifications/read-all` | Mark all notifications as read |

> [!IMPORTANT]
> There are likely additional endpoints (e.g., `GET /units`, `GET /units/{id}`, `GET /compounds`, `GET /developers`, filters) that are constructed dynamically in the minified JS and couldn't be statically extracted. The Swagger spec at the API URL will contain the full list.

---

## 5. Domain Model

### 5.1 Unit (Core Entity)

| Field | Type | Description |
|-------|------|-------------|
| `id` | string/int | Unique unit identifier |
| `compound` | string | Compound name (Arabic) |
| `compoundEn` | string | Compound name (English) |
| `region` | string | Region/area (Arabic) |
| `regionEn` | string | Region/area (English) |
| `developer` | string | Developer name (Arabic) |
| `developerEn` | string | Developer name (English) |
| `areaM2` | number | Unit area in square metres |
| `bedrooms` | number | Number of bedrooms |
| `originalContractPrice` | number | Original purchase price from developer |
| `currentMarketPrice` | number | Estimated current market value |
| `cashAmountToSeller` | number | Cash the seller receives |
| `askingPrice` | number | Seller's asking price |
| `installmentValue` | number | Remaining installment amount per period |
| `installmentFrequency` | string | Payment frequency (monthly/quarterly/yearly) |
| `installmentFrequencyEn` | string | Frequency in English |
| `installmentPeriodYears` | number | Remaining installment years |
| `deliveryStatus` | enum | `ready` / under construction / etc. |
| `deliveryDate` | date | Expected or actual delivery date |
| `sellerWillingDiscountAmount` | number | How much below paid price the seller will accept |
| `swapTargetType` | string | If open to swap, what type of unit they want |
| `swapTargetTypeEn` | string | Swap target (English) |
| `contractPages` | file[] | Uploaded contract page images |
| `paymentSchedule` | file | Payment schedule document |
| `photos` | file[] | Unit photographs |
| `contractFile` | file | Full contract PDF |
| `type` | string | Property type (apartment/villa/townhouse/duplex) |

### 5.2 Offer

| Field | Type | Description |
|-------|------|-------------|
| `type` | enum | `offer`, `counter`, `accept`, `reject`, `withdraw`, `expire` |
| `priceOffer` | number | Offered price |
| `actor` | enum | `system`, `staff`, `buyer`, `seller` |
| `note` | string | Optional note |
| `timestamp` | datetime | When the action occurred |

### 5.3 User / Auth

| Field | Type | Description |
|-------|------|-------------|
| `phone` | string | Phone number (primary identifier) |
| `name` | string | Full name |
| `favorites` | int[] | List of favourited unit IDs |
| `notifications` | object[] | User notifications |

### 5.4 Inquiry

| Field | Type | Description |
|-------|------|-------------|
| `type` | enum | `contact`, `swap`, `statement`, `alert` |
| `unitId` | int | Related unit (if applicable) |
| `message` | string | Inquiry content |

### 5.5 Developer Verification Fields

| Field | Type | Description |
|-------|------|-------------|
| `developerAccountStatementVerified` | bool | Developer's account statement matches |
| `developerSoaMatched` | bool | Statement of Account matched |
| `developerTransferTermsClear` | bool | Transfer terms are clear |
| `developerCancellation` | object | Developer's cancellation penalty details |
| `developerTier` | string | Developer rating/tier |
| `originalContractValid` | bool | Contract authenticity verified |

### 5.6 Enums (from JS analysis)

| Enum | Values |
|------|--------|
| **Offer Type** | `offer`, `counter`, `accept`, `reject`, `withdraw`, `expire` |
| **Actor** | `system`, `staff`, `buyer`, `seller` |
| **Status** | `active`, `pending`, `completed`, `closed`, `rejected`, `open`, `ready` |
| **Delivery** | `ready`, (and likely: `under_construction`, `not_delivered`) |
| **Installment Freq** | Monthly (`شهري`), Quarterly (`ربع سنوي`), Semi-annual, Annual (`سنوي`) |
| **Property Type** | Apartment (`شقة`), Villa (`فيلا`), Townhouse (`تاون هاوس`), Duplex (`دوبلكس`) |

---

## 6. Design System (from Tailwind CSS v4.3.3)

### 6.1 Colour Tokens

#### Brand Palette

| Token | Hex | Usage |
|-------|-----|-------|
| `--color-brand` | `#1E3A5F` | Primary brand — buttons, links, focus rings |
| `--color-brand-hover` | `#2A4D78` | Brand hover state |
| `--color-brand-soft` | `#E8EEF5` | Brand tint backgrounds, selected states |
| `--color-brand-ink` | `#162C47` | Dark brand text, gradient overlays |

#### Accent (CTA / Action)

| Token | Hex | Usage |
|-------|-----|-------|
| `--color-accent` | `#CC4E08` | Primary CTA buttons, badges |
| `--color-accent-bright` | `#F26A0A` | Vibrant accent, icon fills |
| `--color-accent-ink` | `#E05D0A` | Accent hover / active state |
| `--color-accent-soft` | `#FDEEE3` | Accent tint backgrounds |
| `--color-accent-light` | `#FF8A3D` | Light accent, border highlights |

#### Surface & Background

| Token | Hex | Usage |
|-------|-----|-------|
| `--color-paper` | `#F7F5EF` | Page background (warm cream) |
| `--color-surface` | `#FFFFFF` | Card / panel background |
| `--color-field` | `#FBFAF7` | Input field background |

#### Text & Ink

| Token | Hex | Usage |
|-------|-----|-------|
| `--color-ink` | `#121210` | Primary text colour |
| `--color-ink-soft` | `#3A3935` | Secondary text |
| `--color-muted` | `#595852` | Tertiary / muted text |

#### Lines & Borders

| Token | Hex | Usage |
|-------|-----|-------|
| `--color-line` | `#E7E5DF` | Default dividers & borders |
| `--color-line-strong` | `#D6D3CB` | Emphasized borders |
| `--color-field-border` | `#8F8B82` | Input field borders |

#### Decorative (Sand)

| Token | Hex | Usage |
|-------|-----|-------|
| `--color-sand` | `#E6DCCB` | Warm beige decorative |
| `--color-sand-soft` | `#EFE9DD` | Lighter sand |

#### Status / Semantic

| Token | Hex | Usage |
|-------|-----|-------|
| `--color-danger` | `#B42318` | Error, destructive actions |
| `--color-danger-soft` | `#FDECEA` | Danger tint background |
| Emerald 500 | `oklch(69.6% .17 162.48)` | Success / verified states |
| Amber 500 | `oklch(76.9% .188 70.08)` | Warning / pending states |
| Blue 600 | `oklch(54.6% .245 262.881)` | Info / links |

#### Dark Mode Surfaces (found in CSS)

| Purpose | Hex |
|---------|-----|
| Dark background | `#0A1525`, `#0F172A`, `#141518` |
| Dark surface | `#1A1B1E`, `#1B1C20`, `#1E1E1E`, `#1F2127` |
| Dark card | `#282A30`, `#2C2C2C` |
| Dark border | `#2A2A2A`, `#2D2E32`, `#333333`, `#3A3B40` |

### 6.2 Typography

| Token | Font Family | Usage |
|-------|-------------|-------|
| `--font-sans` | `"IBM Plex Sans Arabic", "Plus Jakarta Sans", system-ui, sans-serif` | Body text (default) |
| `--font-display` | `"IBM Plex Sans Arabic", system-ui, sans-serif` | Headings (`h1`, `h2`) |
| `--font-serif` | `ui-serif, Georgia, Cambria, ...` | Not actively used |
| `--font-mono` | `ui-monospace, SFMono-Regular, ...` | Code / tabular data |

#### Font Weights

| Token | Value | Usage |
|-------|-------|-------|
| `--font-weight-normal` | `400` | Body text |
| `--font-weight-medium` | `500` | Labels, chips, body default |
| `--font-weight-semibold` | `600` | Subheadings, emphasis |
| `--font-weight-bold` | `700` | Buttons, strong headings |
| `--font-weight-extrabold` | `800` | Hero headings |
| `--font-weight-black` | `900` | Maximum emphasis |

> [!NOTE]
> The `body` element defaults to `font-weight: 500` (medium) — slightly heavier than typical, optimised for Arabic readability.

#### Type Scale

| Token | Size | Line Height | Usage |
|-------|------|-------------|-------|
| `--text-xs` | `0.8125rem` (13px) | 1.45 | Badges, fine print |
| `--text-sm` | `0.9375rem` (15px) | 1.55 | Chips, labels, secondary text |
| `--text-base` | `1rem` (16px) | 1.5 | Body text |
| `--text-lg` | `1.125rem` (18px) | 1.56 | Large body |
| `--text-xl` | `1.25rem` (20px) | 1.4 | Section headings |
| `--text-2xl` | `1.5rem` (24px) | 1.33 | Card titles |
| `--text-3xl` | `1.875rem` (30px) | 1.2 | Page headings |
| `--text-4xl` | `2.25rem` (36px) | 1.11 | Hero subheading |
| `--text-5xl` | `3rem` (48px) | 1 | Hero heading |
| `--text-6xl` | `3.75rem` (60px) | 1 | Display |
| `--text-7xl` | `4.5rem` (72px) | 1 | Large display |

#### Letter Spacing

| Token | Value | Usage |
|-------|-------|-------|
| `--tracking-tight` | `-0.025em` | Headings |
| `--tracking-wide` | `0.025em` | Uppercase labels |
| `--tracking-wider` | `0.05em` | Spaced labels |
| `--tracking-widest` | `0.1em` | All-caps decorative |

### 6.3 Spacing System

**Base unit**: `--spacing: 0.25rem` (4px)

All spacing is a multiple of this base:

| Multiplier | Value | Usage Examples |
|-----------|-------|----------------|
| `1` | 4px | Tiny gaps |
| `2` | 8px | Icon gaps, tight padding |
| `3` | 12px | Chip padding, small gaps |
| `4` | 16px | Card padding, standard gaps |
| `5` | 20px | Section padding |
| `6` | 24px | Page-wrap mobile padding |
| `8` | 32px | Large section gaps |
| `10` | 40px | Page-wrap desktop padding |
| `12` | 48px | Large vertical spacing |
| `16` | 64px | Section separators |
| `24` | 96px | Hero spacing |

#### Page Container

```css
.page-wrap {
  width: 100%;
  max-width: 82rem;         /* 1312px */
  padding-inline: 16px;     /* mobile */
  margin-inline: auto;
}
/* sm (640px) */ padding-inline: 24px;
/* lg (1024px) */ padding-inline: 40px;
```

### 6.4 Corner Radii

| Token | Value | Usage |
|-------|-------|-------|
| `--radius-sm` | `0.25rem` (4px) | Small elements, table cells |
| `--radius-md` | `0.375rem` (6px) | Minor rounding |
| `--radius-lg` | `0.5rem` (8px) | Buttons (secondary) |
| `--radius-xl` | `0.75rem` (12px) | Buttons (primary), input fields |
| `--radius-2xl` | `1rem` (16px) | Larger cards |
| `--radius-3xl` | `1.5rem` (24px) | Modal sheets |
| `--radius-card` | `1rem` (16px) | Standard card radius |
| `rounded-full` | `3.40282e38px` | Pills, chips, avatars (effectively infinite) |

Additional custom values used: `24px`, `28px`, `38px`, `44px`, `48px`, `50px`, `54px`.

### 6.5 Elevation / Shadows

| Token | CSS Value | Usage |
|-------|-----------|-------|
| `shadow-soft` | `0 1px 2px rgba(18,18,16, 0.04)` | Default card shadow |
| `shadow-2xs` | `0 1px rgba(0,0,0, 0.05)` | Subtle lift |
| `shadow-xs` | `0 1px 2px 0 rgba(0,0,0, 0.05)` | Light shadow |
| `shadow-sm` / `shadow` | `0 1px 3px rgba(0,0,0,0.1), 0 1px 2px -1px rgba(0,0,0,0.1)` | Small card shadow |
| `shadow-md` | `0 4px 6px -1px rgba(0,0,0,0.1), 0 2px 4px -2px rgba(0,0,0,0.1)` | Medium elevation |
| `shadow-lg` | `0 10px 15px -3px rgba(0,0,0,0.1), 0 4px 6px -4px rgba(0,0,0,0.1)` | Dropdowns, popovers |
| `shadow-xl` | `0 20px 25px -5px rgba(0,0,0,0.1), 0 8px 10px -6px rgba(0,0,0,0.1)` | Dialogs |
| `shadow-2xl` | `0 25px 50px -12px rgba(0,0,0,0.25)` | Full-page modals |
| `shadow-lift` | `0 2px 4px rgba(18,18,16,0.04), 0 20px 40px -20px rgba(18,18,16,0.25)` | Hero cards, floating elements |

### 6.6 Breakpoints (Tailwind v4)

| Name | Width |
|------|-------|
| `sm` | `40rem` (640px) |
| `md` | `48rem` (768px) |
| `lg` | `64rem` (1024px) |
| `xl` | `80rem` (1280px) |
| `2xl` | `96rem` (1536px) |

---

## 7. Component Patterns (from CSS class definitions)

### 7.1 Buttons

| Class | Height | Radius | Font | Behaviour |
|-------|--------|--------|------|-----------|
| `.btn-primary` | `56px` (`14 × spacing`) | `--radius-xl` (12px) | 17px bold | `bg-brand`, hover: `bg-brand-hover`, scale 1.04 on hover, 0.98 on press |
| `.btn-accent` | `56px` | `--radius-xl` | 17px bold | `bg-accent` (orange), hover: `bg-accent-ink`, same scale effect |
| `.btn-ghost` | `56px` | `--radius-xl` | 17px bold | `bg-surface`, 1px border `line-strong`, hover: border `ink-soft` |
| `.btn` | `56px` | `--radius-xl` | 17px bold | Base button (unstyled variant) |

All buttons: `padding-inline: 32px`, `gap: 10px`, disabled: `opacity: 0.5, cursor: not-allowed`.

### 7.2 Chips / Filter Tags

| Class | Height | Radius | Font | State |
|-------|--------|--------|------|-------|
| `.chip-off` | `44px` (mobile) / `40px` (desktop) | full pill | `--text-sm` (15px) medium | Default: `bg-surface`, border `field-border`; hover: border `brand` |
| `.chip-on` | Same | Same | Same | Active: `bg-brand`, border `brand`, text `white` |
| `.chip` | Same | Same | Same | Base chip |

### 7.3 Cards

```css
.card {
  border-radius: var(--radius-card);       /* 16px */
  border: 1px solid var(--color-line);     /* #E7E5DF */
  background-color: var(--color-surface);  /* #FFFFFF */
  box-shadow: 0 1px 2px rgba(18,18,16, 0.04);  /* shadow-soft */
}
```

### 7.4 Input Fields

```css
.field {
  height: 52px;                             /* 13 × spacing */
  border-radius: var(--radius-xl);          /* 12px */
  border: 1px solid var(--color-field-border);  /* #8F8B82 */
  background: var(--color-field);           /* #FBFAF7 */
  padding-inline: 16px;
  font-size: 15px;
  color: var(--color-ink);
}
/* Placeholder: ink @ 40% opacity */
/* Hover: border-color → brand @ 60% */
/* Focus: border brand, bg surface, 4px ring brand @ 15% */
```

### 7.5 Labels

```css
.label {
  margin-bottom: 8px;
  font-size: 15px;          /* --text-sm */
  font-weight: 500;         /* medium */
  color: var(--color-ink-soft);  /* #3A3935 */
  display: block;
}
```

---

## 8. RTL & Localisation

| Aspect | Implementation |
|--------|---------------|
| **HTML Direction** | `<html lang="ar" dir="rtl">` |
| **Layout** | Uses Tailwind logical properties: `start-*`, `end-*`, `ps-*`, `pe-*`, `ms-*`, `me-*`, `inset-inline-*` |
| **Text Alignment** | `text-start` / `text-end` (not left/right) |
| **Spacing Reverse** | `.space-x-reverse` class available for RTL-safe horizontal spacing |
| **Bilingual Content** | All user-facing strings exist in Arabic + English pairs via `f("عربي", "English")` / `d()` / `o()` / `u()` / `c()` helper functions |
| **Number Formatting** | Uses `.toLocaleString()` for Arabic numeral formatting |
| **Font Strategy** | Arabic-first: `IBM Plex Sans Arabic` loads before `Plus Jakarta Sans` |

---

## 9. App Config Object (`be`)

The app exposes a global config object with these brand constants:

| Key | Purpose |
|-----|---------|
| `be.nameAr` | Brand name in Arabic (ديل) |
| `be.nameEn` | Brand name in English (DEAL) |
| `be.taglineAr` | Arabic tagline |
| `be.taglineEn` | English tagline |
| `be.hotline` | Support phone number |
| `be.whatsapp` | WhatsApp contact |
| `be.email` | Contact email |
| `be.hoursAr` | Business hours (Arabic) |
| `be.hoursEn` | Business hours (English) |
| `be.addressAr` | Physical address (Arabic) |
| `be.addressEn` | Physical address (English) |
| `be.buyerFeePercent` | Buyer commission percentage |
| `be.heroImage` | Hero section background image URL |
| `be.keysImage` | Keys handover image URL |
| `be.peopleImage` | Team/people image URL |
| `be.mapUrl` | Google Maps embed URL |

---

## 10. Technical Stack (Frontend)

| Layer | Technology |
|-------|-----------|
| **Framework** | React (Vite build) |
| **Styling** | Tailwind CSS v4.3.3 (utility-first) |
| **Routing** | Hash-based SPA router (`/#route`) |
| **Fonts** | Google Fonts — IBM Plex Sans Arabic + Plus Jakarta Sans |
| **Build** | Vite (asset fingerprinting: `index-B0_UszOT.js`, `index-oSQFiYjZ.css`) |
| **Icons** | Inline SVG (Lucide-style) |
| **Share API** | Web Share API with WhatsApp fallback |
| **Clipboard** | Clipboard API for link copying |
| **File Upload** | Multi-file upload (contract pages, photos, payment schedule) |
| **Storage** | `localStorage` for draft sell-request persistence |
