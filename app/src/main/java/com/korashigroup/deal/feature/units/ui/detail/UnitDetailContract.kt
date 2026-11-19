package com.korashigroup.deal.feature.units.ui.detail

import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.model.User
import com.korashigroup.deal.core.network.DataError

/** The website's "I'm interested in buying" form, open inside the price card in place of its two buttons. */
data class ViewingBookingForm(
    val name: String = "",
    val phone: String = "",
    val showErrors: Boolean = false,
    val isSubmitting: Boolean = false,
    val submitError: DataError? = null
) {
    val nameMissing: Boolean get() = name.trim().length < MIN_NAME_LENGTH

    // The website's own check, which accepts any 01 prefix.
    val phoneInvalid: Boolean get() = !PHONE.matches(phone)

    /** As on the website: after a send attempt, or as soon as the number is 11 digits long. */
    val showPhoneError: Boolean get() = (showErrors || phone.length >= PHONE_LENGTH) && phoneInvalid

    private companion object {
        const val MIN_NAME_LENGTH = 2
        const val PHONE_LENGTH = 11
        val PHONE = Regex("01\\d{9}")
    }
}

data class UnitDetailState(
    val isLoading: Boolean = true,
    val error: DataError? = null,
    val unit: UnitListing? = null,
    /** Empty until loaded, and when the API has none; the section is then hidden. */
    val similar: List<UnitListing> = emptyList(),
    val projectOtherUnitsCount: Int = 0,
    val projectLowestCash: Long = 0L,
    val photoIndex: Int = 0,
    /** The user's saved unit ids, for the Save pill and the similar cards' hearts. */
    val savedIds: Set<String> = emptySet(),
    /** Unit ids selected for comparison. */
    val compareIds: Set<String> = emptySet(),
    /** Current session user, needed to gate booking viewing and prefill form. */
    val user: User? = null,
    /** The "I'm interested in buying" form while it is open in the price card. */
    val bookingForm: ViewingBookingForm? = null
)

sealed interface UnitDetailIntent {
    data object Retry : UnitDetailIntent

    data class PhotoSelected(val index: Int) : UnitDetailIntent

    data object SaveClicked : UnitDetailIntent

    data object CompareClicked : UnitDetailIntent

    data object ShareClicked : UnitDetailIntent

    data object VerifyClicked : UnitDetailIntent

    data object BookViewingClicked : UnitDetailIntent

    data object BookingDismissed : UnitDetailIntent

    data class BookingNameChanged(val value: String) : UnitDetailIntent

    data class BookingPhoneChanged(val value: String) : UnitDetailIntent

    /** [message] is the website's note ("Interested in buying <compound> (<code>)") in the app's language. */
    data class BookingSubmitClicked(val message: String) : UnitDetailIntent

    data object TermsClicked : UnitDetailIntent

    data object PrivacyClicked : UnitDetailIntent

    data object WhatsAppClicked : UnitDetailIntent

    data object OwnUnitClicked : UnitDetailIntent

    data object OffersClicked : UnitDetailIntent

    data object CompareProjectClicked : UnitDetailIntent

    data object BuyerRulesClicked : UnitDetailIntent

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

    data object OpenCompare : UnitDetailEffect

    data object OpenBuyerRules : UnitDetailEffect

    data object OpenTerms : UnitDetailEffect

    data object OpenPrivacy : UnitDetailEffect

    /** Opens the support WhatsApp chat about [unit]; [viewing] picks the "book a free viewing" message. */
    data class OpenWhatsApp(val unit: UnitListing, val viewing: Boolean) : UnitDetailEffect

    data class ShareUnit(val unit: UnitListing) : UnitDetailEffect

    /** Saving, booking a viewing and asking on WhatsApp need an account: while signed out opens Login. */
    data object OpenLogin : UnitDetailEffect

    data class OpenThanks(val inquiryId: Int, val unitId: String, val unitCode: String?) :
        UnitDetailEffect

    data class ShowToast(val messageRes: Int) : UnitDetailEffect
}
