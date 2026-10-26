package com.korashigroup.deal.navigation

import kotlinx.serialization.Serializable

// Type-safe routes for every screen in doc 03 section 2. Ids are strings because units accept a numeric id or a
// public code.

// Bottom-bar tabs
@Serializable data object HomeRoute

@Serializable data object SearchRoute

@Serializable data object SellRoute

@Serializable data object OffersRoute

@Serializable data object ProfileRoute

// Auth (nested graph)
@Serializable data object AuthGraph

@Serializable data object LoginRoute

@Serializable data object RegisterRoute

@Serializable data class VerifyOtpRoute(val phone: String)

@Serializable data object ResetPasswordRoute

// Details
@Serializable data class UnitDetailRoute(val unitId: String)

@Serializable data class OfferDetailRoute(val offerId: String)

@Serializable data object ReceivedOffersRoute

@Serializable data object SellRequestRoute

// Profile sub-screens
@Serializable data object FavouritesRoute

@Serializable data object NotificationsRoute

@Serializable data object SettingsRoute

@Serializable data object TermsRoute

@Serializable data object MySellRequestsRoute

// Temporary (M1): live reference data, reached from the Home placeholder
@Serializable data object LookupsDebugRoute
