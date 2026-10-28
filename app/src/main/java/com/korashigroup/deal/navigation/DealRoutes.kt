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
@Serializable data object OffersRoute

@Serializable data class UnitDetailRoute(val unitId: String)

@Serializable data class OfferDetailRoute(val offerId: String)

@Serializable data object ReceivedOffersRoute

@Serializable data object SellRequestRoute

// One sent sell request, opened from My account (`SellRequestScreen`)
@Serializable data class SellRequestDetailRoute(val code: String)

// Profile sub-screens
@Serializable data object FavouritesRoute

@Serializable data object NotificationsRoute

@Serializable data object TermsRoute

@Serializable data object MySellRequestsRoute

// Account's "Market comparisons" tile (placeholder until its source and screen are known)
@Serializable data object ComparisonsRoute

// Home > Sell's "Free statement" / "Get my statement": the statement inquiry (placeholder until M7)
@Serializable data object StatementRequestRoute

// Home's Seller rules / Buyer rules open Your protection on that side; verify is a placeholder until M7
@Serializable data class ProtectionRoute(val buyer: Boolean = false)

@Serializable data object VerifyUnitRoute

// Drawer's FAQ and About us (placeholders until their content and screenshots arrive)
@Serializable data object FaqRoute

@Serializable data object AboutRoute

// Full-screen app drawer opened from the header menu (`MenuScreen`)
@Serializable data object MenuRoute

// Temporary (M1): live reference data, reached from the Home placeholder
@Serializable data object LookupsDebugRoute
