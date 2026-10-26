# 04 — API Contracts & Domain Mapping

> **Project**: DEAL (ديل) — Real Estate Resale Platform  
> **Backend**: ASP.NET (Azure App Service)  
> **API Base URL**: `https://forsa-h3bmgghpcybshtfg.westus3-01.azurewebsites.net`  
> **Source**: JS bundle static analysis (endpoints, fields, enums)

> [!WARNING]
> This document was built from **client-side JS analysis** — not the Swagger spec directly. The Swagger JSON endpoint could not be reached during extraction. Some request/response schemas are **inferred** and should be validated against the actual Swagger spec. Missing endpoints (e.g., `GET /units`, `GET /compounds`, `GET /developers`) are noted as gaps.

---

## 1. API Overview

### 1.1 Base Configuration

```kotlin
// ApiConstants.kt
object ApiConstants {
    const val BASE_URL = "https://forsa-h3bmgghpcybshtfg.westus3-01.azurewebsites.net/"
    const val CONNECT_TIMEOUT = 30L   // seconds
    const val READ_TIMEOUT = 30L
    const val WRITE_TIMEOUT = 60L     // for file uploads
}
```

### 1.2 Authentication

| Aspect | Value |
|--------|-------|
| **Type** | Bearer Token (JWT probable) |
| **Login Method** | Phone + Password |
| **Registration** | Phone + OTP verification |
| **Token Storage** | EncryptedSharedPreferences / DataStore |
| **Token Refresh** | TBD (check Swagger for refresh endpoint) |

```kotlin
// AuthInterceptor.kt
class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager,
) : Interceptor {
    override fun intercept(chain: Chain): Response {
        val token = tokenManager.getAccessToken()
        val request = chain.request().newBuilder().apply {
            token?.let { addHeader("Authorization", "Bearer $it") }
            addHeader("Accept-Language", "ar")  // Arabic-first
        }.build()
        return chain.proceed(request)
    }
}
```

---

## 2. Endpoint Catalog

### 2.1 Authentication — `AuthApiService`

#### `POST /auth/register/start`

Begin registration — sends OTP to phone.

```kotlin
@POST("auth/register/start")
suspend fun registerStart(
    @Body request: RegisterStartRequest
): Response<RegisterStartResponse>

@Serializable
data class RegisterStartRequest(
    val phone: String,       // e.g. "+201234567890"
)

@Serializable
data class RegisterStartResponse(
    val message: String,
    val otpExpiry: Long?,    // seconds until OTP expires
)
```

#### `POST /auth/register`

Complete registration with OTP + user details.

```kotlin
@POST("auth/register")
suspend fun register(
    @Body request: RegisterRequest
): Response<AuthResponse>

@Serializable
data class RegisterRequest(
    val phone: String,
    val otp: String,
    val name: String,
    val password: String,
)
```

#### `POST /auth/login`

```kotlin
@POST("auth/login")
suspend fun login(
    @Body request: LoginRequest
): Response<AuthResponse>

@Serializable
data class LoginRequest(
    val phone: String,
    val password: String,
)

@Serializable
data class AuthResponse(
    val token: String,
    val user: UserDto,
)
```

#### `POST /auth/otp/request`

Request a new OTP (for verification or password reset).

```kotlin
@POST("auth/otp/request")
suspend fun requestOtp(
    @Body request: OtpRequest
): Response<OtpResponse>

@Serializable
data class OtpRequest(
    val phone: String,
    val purpose: String?,    // "register" | "reset" | "verify"
)
```

#### `POST /auth/password/reset`

```kotlin
@POST("auth/password/reset")
suspend fun resetPassword(
    @Body request: ResetPasswordRequest
): Response<MessageResponse>

@Serializable
data class ResetPasswordRequest(
    val phone: String,
    val otp: String,
    val newPassword: String,
)
```

#### `GET /auth/me`

Get current authenticated user profile.

```kotlin
@GET("auth/me")
suspend fun getMe(): Response<UserDto>

@Serializable
data class UserDto(
    val id: String,
    val name: String,
    val phone: String,
    val email: String?,
    val createdAt: String?,
)
```

#### `POST /auth/logout`

```kotlin
@POST("auth/logout")
suspend fun logout(): Response<MessageResponse>

@Serializable
data class MessageResponse(
    val message: String,
)
```

---

### 2.2 Units / Listings — `UnitsApiService`

> [!IMPORTANT]
> The endpoints below for browsing units (`GET /units`, `GET /units/{id}`) are **inferred** from the client-side JS behavior. They were not directly extractable as string literals from the minified bundle. Validate against Swagger.

#### `GET /units` *(inferred)*

Browse/search available units.

```kotlin
@GET("units")   // or "properties" — confirm from Swagger
suspend fun getUnits(
    @QueryMap filters: Map<String, String>
): Response<PaginatedResponse<UnitDto>>
```

**Expected Query Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| `page` | Int | Page number |
| `limit` | Int | Items per page |
| `region` | String? | Filter by region |
| `compound` | String? | Filter by compound name |
| `developer` | String? | Filter by developer |
| `type` | String? | Property type (apartment, villa, etc.) |
| `bedrooms` | Int? | Number of bedrooms |
| `priceMin` | Long? | Minimum cash price |
| `priceMax` | Long? | Maximum cash price |
| `areaMin` | Int? | Minimum area m² |
| `areaMax` | Int? | Maximum area m² |
| `deliveryStatus` | String? | ready, under_construction |
| `sort` | String? | newest, cheapest, expensive, area |

#### `GET /units/{id}` *(inferred)*

```kotlin
@GET("units/{id}")
suspend fun getUnitById(
    @Path("id") unitId: String
): Response<UnitDetailDto>
```

#### Unit DTO

```kotlin
@Serializable
data class UnitDto(
    val id: String,
    val compound: String,
    val compoundEn: String?,
    val region: String,
    val regionEn: String?,
    val developer: String,
    val developerEn: String?,
    val type: String?,                     // شقة، فيلا، etc.
    val areaM2: Int?,
    val bedrooms: Int?,
    val originalContractPrice: Long,
    val currentMarketPrice: Long?,
    val cashAmountToSeller: Long?,
    val askingPrice: Long?,
    val installmentValue: Long?,
    val installmentFrequency: String?,     // monthly, quarterly, annual
    val installmentFrequencyEn: String?,
    val installmentPeriodYears: Int?,
    val deliveryStatus: String?,           // ready, under_construction
    val deliveryDate: String?,             // ISO date
    val sellerWillingDiscountAmount: Long?,
    val swapTargetType: String?,
    val swapTargetTypeEn: String?,
    val photos: List<String>?,             // URLs
    val createdAt: String?,
)

@Serializable
data class UnitDetailDto(
    // All fields from UnitDto plus:
    val contractPages: List<String>?,
    val paymentSchedule: String?,          // URL
    val contractFile: String?,             // URL
    val developerAccountStatementVerified: Boolean?,
    val developerSoaMatched: Boolean?,
    val developerTransferTermsClear: Boolean?,
    val developerTier: String?,
    val originalContractValid: Boolean?,
    val sellerName: String?,
    val sellerPhone: String?,
    // ... inherits all UnitDto fields
) // Consider using inheritance or composition

@Serializable
data class PaginatedResponse<T>(
    val data: List<T>,
    val total: Int,
    val page: Int,
    val limit: Int,
    val totalPages: Int,
)
```

---

### 2.3 Sell Requests — `SellRequestApiService`

#### `POST /me/sell-requests`

Submit a new unit for sale. **Multipart** (includes file uploads).

```kotlin
@Multipart
@POST("me/sell-requests")
suspend fun submitSellRequest(
    @Part("compound") compound: RequestBody,
    @Part("region") region: RequestBody,
    @Part("developer") developer: RequestBody,
    @Part("type") type: RequestBody,
    @Part("bedrooms") bedrooms: RequestBody,
    @Part("areaM2") areaM2: RequestBody,
    @Part("originalContractPrice") originalContractPrice: RequestBody,
    @Part("askingPrice") askingPrice: RequestBody?,
    @Part("installmentValue") installmentValue: RequestBody?,
    @Part("installmentFrequency") installmentFrequency: RequestBody?,
    @Part("installmentPeriodYears") installmentPeriodYears: RequestBody?,
    @Part("deliveryStatus") deliveryStatus: RequestBody?,
    @Part("deliveryDate") deliveryDate: RequestBody?,
    @Part("sellerWillingDiscountAmount") discount: RequestBody?,
    @Part("swapTargetType") swapTargetType: RequestBody?,
    @Part("cashInstallmentsTerms") cashTerms: RequestBody?,
    @Part("notes") notes: RequestBody?,
    @Part contractPages: List<MultipartBody.Part>,
    @Part paymentSchedule: MultipartBody.Part?,
    @Part photos: List<MultipartBody.Part>?,
): Response<SellRequestResponse>

@Serializable
data class SellRequestResponse(
    val code: String?,
    val message: String?,
    val failedUploads: Int?,
)
```

#### `GET /me/sell-requests`

List the authenticated user's submitted sell requests.

```kotlin
@GET("me/sell-requests")
suspend fun getMySellRequests(): Response<List<SellRequestDto>>

@Serializable
data class SellRequestDto(
    val id: String,
    val compound: String,
    val status: String,       // pending, active, closed, rejected
    val createdAt: String,
    // ... similar to UnitDto
)
```

---

### 2.4 Offers — `OffersApiService`

#### `POST /offers`

Submit a new offer on a unit.

```kotlin
@POST("offers")
suspend fun submitOffer(
    @Body request: SubmitOfferRequest
): Response<OfferResponse>

@Serializable
data class SubmitOfferRequest(
    val unitId: String,
    val priceOffer: Long,
    val note: String? = null,
    val myPaid: Long? = null,       // if swapping: what I've paid
    val myMonthly: Long? = null,    // if swapping: my monthly
    val notes: String? = null,
)
```

#### `GET /me/offers`

List offers the authenticated user has **sent** (as buyer).

```kotlin
@GET("me/offers")
suspend fun getMyOffers(): Response<List<OfferDto>>
```

#### `GET /me/offers/received`

List offers the authenticated user has **received** (as seller).

```kotlin
@GET("me/offers/received")
suspend fun getReceivedOffers(): Response<List<OfferDto>>
```

#### Offer DTO & Negotiation

```kotlin
@Serializable
data class OfferDto(
    val id: String,
    val unitId: String,
    val unit: UnitDto?,              // nested unit summary
    val status: String,              // open, closed, completed
    val events: List<OfferEventDto>,
    val createdAt: String,
    val expiresAt: String?,
)

@Serializable
data class OfferEventDto(
    val type: String,    // offer, counter, accept, reject, withdraw, expire
    val actor: String,   // buyer, seller, system, staff
    val price: Long?,
    val note: String?,
    val timestamp: String,
)
```

#### Offer Actions *(inferred — likely POST endpoints or sub-resources)*

```kotlin
// These may be under /offers/{id}/counter, /offers/{id}/accept, etc.
// Confirm exact paths from Swagger

@POST("offers/{offerId}/counter")
suspend fun counterOffer(
    @Path("offerId") offerId: String,
    @Body request: CounterOfferRequest,
): Response<OfferResponse>

@POST("offers/{offerId}/accept")
suspend fun acceptOffer(
    @Path("offerId") offerId: String,
): Response<OfferResponse>

@POST("offers/{offerId}/reject")
suspend fun rejectOffer(
    @Path("offerId") offerId: String,
): Response<OfferResponse>

@POST("offers/{offerId}/withdraw")
suspend fun withdrawOffer(
    @Path("offerId") offerId: String,
): Response<OfferResponse>

@Serializable
data class CounterOfferRequest(
    val priceOffer: Long,
    val note: String? = null,
)

@Serializable
data class OfferResponse(
    val message: String?,
    val offer: OfferDto?,
)
```

---

### 2.5 Inquiries — `InquiriesApiService`

```kotlin
interface InquiriesApiService {

    @POST("inquiries/contact")
    suspend fun submitContactInquiry(
        @Body request: ContactInquiryRequest
    ): Response<MessageResponse>

    @POST("inquiries/swap")
    suspend fun submitSwapInquiry(
        @Body request: SwapInquiryRequest
    ): Response<MessageResponse>

    @POST("inquiries/statement")
    suspend fun requestStatement(
        @Body request: StatementRequest
    ): Response<MessageResponse>

    @POST("inquiries/alert")
    suspend fun subscribeAlert(
        @Body request: AlertRequest
    ): Response<MessageResponse>
}

@Serializable
data class ContactInquiryRequest(
    val unitId: String?,
    val name: String?,
    val phone: String?,
    val message: String?,
)

@Serializable
data class SwapInquiryRequest(
    val unitId: String,
    val myCompound: String?,
    val myType: String?,
    val myPaid: Long?,
    val myMonthly: Long?,
    val notes: String?,
)

@Serializable
data class StatementRequest(
    val unitId: String,
    val notes: String?,
)

@Serializable
data class AlertRequest(
    val region: String?,
    val compound: String?,
    val type: String?,
    val priceMin: Long?,
    val priceMax: Long?,
    val bedrooms: Int?,
)
```

---

### 2.6 Favourites — `FavouritesApiService`

```kotlin
@POST("me/favorites/sync")
suspend fun syncFavorites(
    @Body request: SyncFavoritesRequest
): Response<SyncFavoritesResponse>

@Serializable
data class SyncFavoritesRequest(
    val unitIds: List<String>,     // full list of current favourites
)

@Serializable
data class SyncFavoritesResponse(
    val favorites: List<String>,   // confirmed synced list
)
```

---

### 2.7 Notifications — `NotificationsApiService`

```kotlin
@GET("me/notifications")
suspend fun getNotifications(
    @Query("page") page: Int? = null,
    @Query("limit") limit: Int? = null,
): Response<PaginatedResponse<NotificationDto>>

@POST("me/notifications/read-all")
suspend fun markAllRead(): Response<MessageResponse>

@Serializable
data class NotificationDto(
    val id: String,
    val type: String,       // offer, counter, accept, reject, system, verification
    val title: String,
    val titleEn: String?,
    val body: String,
    val bodyEn: String?,
    val unitId: String?,
    val offerId: String?,
    val read: Boolean,
    val createdAt: String,
)
```

---

### 2.8 Reference Data *(inferred — likely exist but paths unknown)*

> [!NOTE]
> The client JS dynamically builds compound/developer/region lists. These likely come from dedicated endpoints or are embedded in unit responses. Check Swagger for endpoints like:

```kotlin
// Confirm these paths from Swagger
@GET("compounds")
suspend fun getCompounds(): Response<List<CompoundDto>>

@GET("developers")
suspend fun getDevelopers(): Response<List<DeveloperDto>>

@GET("regions")
suspend fun getRegions(): Response<List<RegionDto>>

@Serializable
data class CompoundDto(
    val id: String,
    val name: String,
    val nameEn: String?,
    val developer: String?,
    val region: String?,
)

@Serializable
data class DeveloperDto(
    val id: String,
    val name: String,
    val nameEn: String?,
    val tier: String?,
)

@Serializable
data class RegionDto(
    val id: String,
    val name: String,
    val nameEn: String?,
)
```

---

## 3. Endpoint → Screen Mapping

| Screen | Primary Endpoint(s) | Auth |
|--------|---------------------|------|
| **Home** | `GET /units` (featured + latest) | No |
| **Search** | `GET /units` + filters | No |
| **Unit Detail** | `GET /units/{id}` | No |
| **Submit Offer** | `POST /offers` | Yes |
| **Sell Request** | `POST /me/sell-requests` | Yes |
| **My Sell Requests** | `GET /me/sell-requests` | Yes |
| **Sent Offers** | `GET /me/offers` | Yes |
| **Received Offers** | `GET /me/offers/received` | Yes |
| **Offer Negotiation** | `POST /offers/{id}/counter,accept,reject,withdraw` | Yes |
| **Favourites** | `POST /me/favorites/sync` + local cache | Yes |
| **Notifications** | `GET /me/notifications`, `POST .../read-all` | Yes |
| **Contact Inquiry** | `POST /inquiries/contact` | No |
| **Swap Inquiry** | `POST /inquiries/swap` | Yes |
| **Statement Request** | `POST /inquiries/statement` | Yes |
| **Alert Subscription** | `POST /inquiries/alert` | No/Yes |
| **Login** | `POST /auth/login` | No |
| **Register** | `POST /auth/register/start` → `POST /auth/register` | No |
| **Profile** | `GET /auth/me` | Yes |
| **Logout** | `POST /auth/logout` | Yes |

---

## 4. Retrofit Service Interfaces Summary

```kotlin
// ApiModule.kt (Hilt)
@Module
@InstallIn(SingletonComponent::class)
object ApiModule {
    
    @Provides @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApiService =
        retrofit.create(AuthApiService::class.java)

    @Provides @Singleton
    fun provideUnitsApi(retrofit: Retrofit): UnitsApiService =
        retrofit.create(UnitsApiService::class.java)

    @Provides @Singleton
    fun provideOffersApi(retrofit: Retrofit): OffersApiService =
        retrofit.create(OffersApiService::class.java)

    @Provides @Singleton
    fun provideSellRequestApi(retrofit: Retrofit): SellRequestApiService =
        retrofit.create(SellRequestApiService::class.java)

    @Provides @Singleton
    fun provideInquiriesApi(retrofit: Retrofit): InquiriesApiService =
        retrofit.create(InquiriesApiService::class.java)

    @Provides @Singleton
    fun provideFavouritesApi(retrofit: Retrofit): FavouritesApiService =
        retrofit.create(FavouritesApiService::class.java)

    @Provides @Singleton
    fun provideNotificationsApi(retrofit: Retrofit): NotificationsApiService =
        retrofit.create(NotificationsApiService::class.java)
}
```

---

## 5. Enums

```kotlin
// Enums.kt

enum class PropertyType(val ar: String, val en: String) {
    APARTMENT("شقة", "Apartment"),
    VILLA("فيلا", "Villa"),
    TOWNHOUSE("تاون هاوس", "Townhouse"),
    DUPLEX("دوبلكس", "Duplex"),
}

enum class DeliveryStatus(val ar: String, val en: String) {
    READY("استلام فوري", "Ready"),
    UNDER_CONSTRUCTION("تحت الإنشاء", "Under Construction"),
}

enum class InstallmentFrequency(val ar: String, val en: String) {
    MONTHLY("شهري", "Monthly"),
    QUARTERLY("ربع سنوي", "Quarterly"),
    SEMI_ANNUAL("نصف سنوي", "Semi-Annual"),
    ANNUAL("سنوي", "Annual"),
}

enum class OfferEventType {
    OFFER, COUNTER, ACCEPT, REJECT, WITHDRAW, EXPIRE
}

enum class OfferActor {
    BUYER, SELLER, SYSTEM, STAFF
}

enum class OfferStatus {
    OPEN, CLOSED, COMPLETED
}

enum class SellRequestStatus {
    PENDING, ACTIVE, CLOSED, REJECTED
}

enum class InquiryType {
    CONTACT, SWAP, STATEMENT, ALERT
}
```

---

## 6. Known Gaps (To Be Filled from Swagger)

| # | Gap | Impact |
|---|-----|--------|
| 1 | Exact URL paths for `GET /units` and `GET /units/{id}` | Core browsing feature |
| 2 | Offer action sub-endpoints (counter/accept/reject/withdraw) | Negotiation flow |
| 3 | Reference data endpoints (compounds, developers, regions) | Filter dropdowns |
| 4 | Image upload endpoint (separate from sell-request?) | Media management |
| 5 | Token refresh mechanism | Session management |
| 6 | Pagination format (cursor vs offset) | List implementations |
| 7 | Error response schema | Error handling |
| 8 | WebSocket / SSE for real-time offer updates | Live negotiation |
| 9 | FCM push notification registration endpoint | Push notifications |
| 10 | Admin/staff endpoints (if any exposed) | — |

> [!TIP]
> Once the Swagger JSON is accessible, these gaps can be filled by running: `curl https://forsa-h3bmgghpcybshtfg.westus3-01.azurewebsites.net/swagger/v1/swagger.json | python -m json.tool > swagger_full.json`
