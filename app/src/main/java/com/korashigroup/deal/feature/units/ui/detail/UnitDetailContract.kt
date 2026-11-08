package com.korashigroup.deal.feature.units.ui.detail

import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.network.DataError

data class UnitDetailState(
    val isLoading: Boolean = true,
    val error: DataError? = null,
    val unit: UnitListing? = null,
    /** Empty until loaded, and when the API has none; the section is then hidden. */
    val similar: List<UnitListing> = emptyList(),
    val photoIndex: Int = 0,
    /** The user's saved unit ids, for the Save pill and the similar cards' hearts. */
    val savedIds: Set<String> = emptySet(),
    /** Unit ids selected for comparison. */
    val compareIds: Set<String> = emptySet()
)

sealed interface UnitDetailIntent {
    data object Retry : UnitDetailIntent

    data class PhotoSelected(val index: Int) : UnitDetailIntent

    data object SaveClicked : UnitDetailIntent

    data object CompareClicked : UnitDetailIntent

    data object ShareClicked : UnitDetailIntent

    data object VerifyClicked : UnitDetailIntent

    data object BookViewingClicked : UnitDetailIntent

    data object WhatsAppClicked : UnitDetailIntent

    data object OwnUnitClicked : UnitDetailIntent

    data object OffersClicked : UnitDetailIntent

    data class SimilarUnitClicked(val unitId: String) : UnitDetailIntent

    data class SimilarFavouriteClicked(val unitId: String) : UnitDetailIntent

    data class SimilarCompareClicked(val unitId: String) : UnitDetailIntent
}

sealed interface UnitDetailEffect {
    data class OpenUnit(val unitId: String) : UnitDetailEffect

    data class OpenVerify(val code: String? = null) : UnitDetailEffect

    /** "Own a unit and can't keep up?" opens the Sell tab, as the website's link opens its sell page. */
    data object OpenSell : UnitDetailEffect

    data object OpenOffers : UnitDetailEffect

    /** Opens the support WhatsApp chat about [unit]; [viewing] picks the "book a free viewing" message. */
    data class OpenWhatsApp(val unit: UnitListing, val viewing: Boolean) : UnitDetailEffect

    data class ShareUnit(val unit: UnitListing) : UnitDetailEffect

    /** Saving needs an account: Save or a heart while signed out opens Login. */
    data object OpenLogin : UnitDetailEffect

    data class ShowToast(val messageRes: Int) : UnitDetailEffect
}
