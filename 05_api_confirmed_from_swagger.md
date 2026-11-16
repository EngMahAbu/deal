# 05 — API confirmed from Swagger (supersedes guesses in 04)

Source: `swagger.json` (Aqar API v1, OpenAPI 3.0.1), shared 2026-10-26.
Base URL: `https://forsa-h3bmgghpcybshtfg.westus3-01.azurewebsites.net/` — **all app paths are under `/api/`**.
Auth: `Authorization: Bearer <JWT>`. `/api/admin/*` is the staff dashboard and is out of scope for the app.

## Auth
| Method | Path | Body → Response |
|---|---|---|
| POST | /api/auth/login | `{phone, password}` → AuthResponse |
| POST | /api/auth/register/start | `{fullName, phone, password}` → sends OTP |
| POST | /api/auth/register | `{fullName, phone, password, code}` → AuthResponse |
| POST | /api/auth/otp/request | `{phone}` |
| POST | /api/auth/otp/verify | `{phone, code, fullName?, role?, email?}` → AuthResponse (passwordless login) |
| POST | /api/auth/password/reset | `{phone, code, newPassword}` → AuthResponse |
| POST | /api/auth/refresh | `{refreshToken}` → AuthResponse |
| POST | /api/auth/logout | `{refreshToken}` |
| GET/PUT | /api/auth/me | UserDto / `{fullName, email, role, avatarUrl}` |

AuthResponse = `{accessToken, refreshToken, expiresAt, user: UserDto, isNewUser}`.
UserDto = `{id (uuid), fullName, phone, email, role, isPhoneVerified, avatarUrl, createdAt}`.

`phone` format (not in Swagger; read from the website's bundle, 2026-11-09): Egyptian numbers as 11 digits `01xxxxxxxxx`, any other country as `+<code><number>` without the local leading 0 (`+966501234567`). The website accepts `^(01\d{9}|\+[1-9]\d{7,13})$` and offers 23 country codes (Egypt first). The app builds the same value in `core/util/MobileNumber.compose`. Not yet tried against the live API with a non-Egyptian number (that needs a register, which sends a real SMS).

## Units, lookups, locations (no auth)
| Method | Path | Notes |
|---|---|---|
| GET | /api/units | Paged<UnitDto>. Filters: Query, RegionIds, SubAreaIds, DistrictIds, Categories, Types, Developers, Bedrooms, AreaMin/Max, PriceMin/Max, MaxCash, Delivery, Finishing, Frequency, Discounted, Negotiable, Swappable, NoTransferFee, NoPenalties, FeaturedOnly, Sort, Page, PageSize |
| GET | /api/units/{idOrCode} | UnitDto (accepts numeric id or public code) |
| GET | /api/units/{id}/similar?take= | [UnitDto] |
| GET | /api/units/by-ids?ids= | [UnitDto] (offline favourites) |
| GET | /api/lookups | regions, categories, typesByCategory, deliveryStatuses, finishings, frequencies, developers, subAreas |
| GET | /api/locations/regions → /regions/{id}/sub-areas → /sub-areas/{id}/districts | `{id, ar, en}` |
| GET | /api/verify/{code} | public verification result with checks |

Lookups response shape (live, checked 2026-10-26; fixtures in `app/src/test/resources/fixtures/lookups/`):
- `regions`: `[{id, ar, en}]` (same 10 regions as `/api/locations/regions`).
- `categories`, `deliveryStatuses`, `finishings`: `[{ar, en}]` with **no id**. Categories and types are identified by their Arabic name, which is the value to send back in filters.
- `typesByCategory`: object keyed by the category's **Arabic** name → `[{ar, en}]`.
- `frequencies`, `subAreas`: plain Arabic strings, no English. `developers`: strings like `"سوديك (SODIC)"`.
- Sub-areas from `/regions/{id}/sub-areas` also carry `districtsCount`.

Paged<T> = `{items, page, pageSize, totalCount, totalPages, hasNext}` (offset pagination).

Units response (live, checked 2026-10-27; fixtures in `app/src/test/resources/fixtures/units/`):
- `id` is a **string** of digits (`"1"`), although `/units/{id}/similar` and `/units/by-ids` take an int.
- `PageSize` defaults to 25 and is capped at 100. Public endpoints only return units with `status` 4.
- `Sort` keys that work (the website's own keys): `newest` (default), `deals`, `savings`, `cash`, `monthly`, `delivery`, `popular`, `area`. Other values fall back to newest.
- Unknown id or code: 404 with `{"message": "...", "errors": []}`.

## Offers (auth)
| Method | Path | Notes |
|---|---|---|
| GET | /api/offers/unit/{unitId} | UnitOfferStateDto: negotiable, isOwner, canOffer, reason, askingPrice, floorPrice, maxOffer, step, buyerFeePercent, openThreadsOnUnit, existing thread. Answers signed out too (checked live 2026-10-29: `canOffer: true`, `thread: null`) |
| POST | /api/offers | `{unitId, amount, cashPlan}` → OfferThreadDto |
| GET | /api/offers/{id} | OfferThreadDto (includes `moves`, `actions`, `nextMin/nextMax`, `deadlineAt`, moves left) |
| POST | /api/offers/{id}/raise · /counter | `{amount, cashPlan}` |
| POST | /api/offers/{id}/accept · /reject · /withdraw | no body |
| GET | /api/me/offers · /api/me/offers/received | [OfferThreadDto] (not paged) |

The server returns allowed `actions` and the valid amount range, so the app should render buttons from them rather than re-implement the rules.

## Sell requests (auth; also an access token per request)
| Method | Path | Notes |
|---|---|---|
| POST | /api/sell-requests?draft= | SellFormDto → `{code, accessToken, request}`. The live SellFormDto also has `ownerAltPhone` and `ownerNationality` (country code such as `EG`), which the bundled swagger.json lacks. Installments are sent as `installmentFrequency` (شهري / ربع سنوي / نصف سنوي / سنوي), `installmentValue`, `installmentsRemainingCount`, `installmentPeriodYears`. |
| GET/PUT/DELETE | /api/sell-requests/{code} | PUT supports `?draft=true` (server-side drafts) |
| POST/DELETE | /api/sell-requests/{code}/documents[/{documentId}] | multipart `docType` + `file`, with header `X-Request-Token: <accessToken>` from the create response (website). DocumentType values used by the website: contract 1, receipts 2, nationalId 3, statement 5, schedule 6, plan 7, location 8. **The final submit (`PUT ?draft=false`) is rejected with 400 until contract (1), schedule (6), plan (7) and location (8) are uploaded** (checked 2026-11-16), so upload to the draft first, then submit. |
| POST/DELETE | /api/sell-requests/{code}/photos | multipart `file`, same `X-Request-Token` header; delete by `?url=` |
| GET | /api/sell-requests/{code}/track | stage tracker |
| GET | /api/me/sell-requests | [SellRequestDto] |

## Inquiries, favourites, notifications
- Inquiries: POST /api/inquiries (generic), /contact, /swap, /alert, /statement (multipart); GET /api/me/inquiries.
- Favourites: GET /api/me/favorites (ids), GET /api/me/favorites/units, PUT/DELETE /api/me/favorites/{unitId}, POST /api/me/favorites/sync `{unitIds}`.
- Notifications: GET /api/me/notifications?take= → `{items, unreadCount}`; POST /{id}/read; POST /read-all. `NotificationType` names, from the website's bundle (2026-10-28): 1 offerReceived, 2 offerCountered, 3 offerRaised, 4 offerAccepted, 5 offerRejected, 6 offerExpired, 7 offerWithdrawn, 8 unitReserved, 9 offerClosed, 10 offerExtended, 11 offerReopened, 12 staffCallParties. The website shows `title` (Arabic) and `body` in Arabic only; in English it shows its own label per type plus `unitCode`. Its bell badge is `unreadCount` plus the number of the user's sell requests, which it lists under the notifications with their stage.
- Files: GET /api/files/{token}, GET /media/{path}.

## Differences found against the live API
Found with read-only production calls during M1 (2026-10-26). The live API wins over Swagger and doc 04.

| Area | Swagger / earlier assumption | Live behaviour | How the app handles it |
|---|---|---|---|
| Error body | Not declared; assumed ASP.NET ProblemDetails | `{"message": "...", "errors": ["Field: text", ...]}` for 400 and 404; 401 has an empty body | `core/network/SafeApiCall.kt` parses this shape (and ProblemDetails as a fallback) into `DataError` |
| Error language | `message` follows `Accept-Language` | `message` is always Arabic, even with `Accept-Language: en` | UI shows its own localized text per `DataError` type (`core/ui/DataErrorMessage.kt`) |
| Lookup ids | Lookup items have ids | Categories, types, delivery statuses and finishings are `{ar, en}` with no id; categories and types are identified by their Arabic name | Arabic name is the key sent back in filters (`Category.name.ar`) |
| `typesByCategory` | — | Object keyed by the category's Arabic name | Mapper matches types to categories by Arabic name |
| Bilingual lookups | All lookups bilingual | `frequencies` and `subAreas` in `/api/lookups` are Arabic-only strings; `developers` are strings like `"سوديك (SODIC)"` | Shown as sent; ask backend for English if needed |
| Sub-areas | `{id, ar, en}` | Also carry `districtsCount` | Kept in `SubArea.districtsCount` |
| Units text search | `Query` filters `GET /api/units` | `Query` is ignored (any value returns all units) and also makes the server ignore `PageSize` (always 25). The other filters work | The website does not use the server filters: it loads every unit (`page=N&pageSize=100&sort=newest`) and filters and sorts in the browser. `UnitsRepository.getAllUnits()` does the same; asking backend to fix `Query` |
| Unit id | `UnitDto.id` | String of digits, while other unit endpoints take an int | Kept as `String` in `UnitListing.id` and routes |
| Verification code lookup | Swagger `GET /api/verify/{code}` returns `VerifyCodeResult` | Returns 200 with `{found: false, verified: false, code, unit: null, checks: []}` when not found (not 404) | `VerifyRepositoryImpl` maps `found = false` directly to `UnitVerificationResult` |

## Gaps closed vs doc 04
Unit endpoints, offer actions, reference data, uploads, token refresh, and pagination are all confirmed above.

## Still open
1. **Enums are bare integers** in Swagger (e.g. UserRole 1–6, OfferThreadStatus 1–7, OfferMoveType 1–8, UnitStatus 1–10, NotificationType 1–12, DocumentType 1–7/99, OfferCashPlan 1–2). Names must come from the backend team or be read from live responses. Offer names read from the website's bundle (2026-10-29): `OfferThreadStatus` 1 awaitingSeller, 2 awaitingBuyer, 3 agreed, 4 rejected, 5 withdrawn, 6 expired (the website shows anything else, including 7, as "closed"); `OfferMoveType` 1 offer, 2 counter, 3 accept, 4 reject, 5 withdraw, 6 expire (7–8 unnamed); `OfferActor` 1 buyer, 3 system, 4 staff (2 is the seller by elimination); `OfferCashPlan` 1 full, 2 installments. `OfferThreadDto.role` is `"buyer"` or `"seller"`; `actions` holds `accept`, `counter`, `raise`, `reject`, `withdraw`. The website steps raises and counters by 10,000 between `nextMin` and `nextMax`.
2. **No push-notification device registration endpoint** — backend needs to add one (e.g. `POST /api/me/devices {fcmToken, platform}`) for both Android and iOS.
3. **No real-time channel** (WebSocket/SignalR) for offers — the app will poll / refresh on notification.
4. **Error response schema** is not declared in Swagger. Live responses (checked 2026-10-26) use `{"message": "...", "errors": ["Field: text", ...]}` for 400 and 404, not ProblemDetails; 401 has an empty body. `message` is always Arabic, even with `Accept-Language: en`, so the app shows its own localized text per error type. `core/network/SafeApiCall.kt` parses both this shape and ProblemDetails.
