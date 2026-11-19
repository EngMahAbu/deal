package com.korashigroup.deal.navigation

import kotlinx.serialization.Serializable

// Type-safe routes for every screen in doc 03 section 2. Ids are strings because units accept a numeric id or a
// public code.

// Bottom-bar tabs
@Serializable data object HomeRoute

@Serializable data object SellRoute

@Serializable data object SwapRoute

// Buy is the units search screen
@Serializable data object BuyRoute

@Serializable data object AccountRoute

// Auth (nested graph)
@Serializable data object AuthGraph

@Serializable data object LoginRoute

@Serializable data object RegisterRoute

@Serializable data class VerifyOtpRoute(val phone: String)

@Serializable data object ResetPasswordRoute

// Details (Offers lost its tab: it is reached from Home and the menu)
@Serializable data class OffersRoute(val offerId: String? = null, val received: Boolean = false)

@Serializable data class UnitDetailRoute(val unitId: String)

@Serializable data object SellRequestRoute

// One sent sell request, opened from My account (`SellRequestScreen`)
@Serializable data class SellRequestDetailRoute(val code: String)

// Profile sub-screens
@Serializable data object FavouritesRoute

@Serializable data object NotificationsRoute

@Serializable data object TermsRoute

@Serializable data object PrivacyRoute

@Serializable data object MySellRequestsRoute

// Custom interactive unit comparison (Slice 7)
@Serializable data object CompareRoute

// Home > Sell's "Free statement" / "Get my statement": the statement inquiry (placeholder until M7)
@Serializable data object StatementRequestRoute

// Home's Seller rules / Buyer rules / Swap rules open Your protection on that tab
@Serializable data class ProtectionRoute(val buyer: Boolean = false, val tab: String? = null)

// Promise of sale details (تفاصيل عقد وعد البيع, website component b5)
@Serializable data class PromiseRoute(val tab: String? = null)

// Unit verification by code (Slice 2)
@Serializable data class VerifyUnitRoute(val code: String? = null)

// Contact Us (Slice 5)
@Serializable data object ContactRoute

/**
 * The confirmation after a request is sent (website `#thanks/:kind`). [kind] is a `ThanksKind.id`; [unitId] loads the
 * unit card for a viewing or a swap. Ids are strings so the ViewModel reads them from the saved state as sent.
 */
@Serializable data class ThanksRoute(
    val kind: String = "viewing",
    val inquiryId: String? = null,
    val referenceCode: String? = null,
    val unitId: String? = null
)

// Drawer's FAQ and About us (placeholders until their content and screenshots arrive)
@Serializable data object FaqRoute

@Serializable data object AboutRoute

// Full-screen app drawer opened from the header menu (`MenuScreen`)
@Serializable data object MenuRoute

// Temporary (M1): live reference data, reached from the Home placeholder
@Serializable data object LookupsDebugRoute
