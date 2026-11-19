package com.korashigroup.deal.feature.contact.ui

import com.korashigroup.deal.core.model.ContactTopic
import com.korashigroup.deal.core.model.User
import com.korashigroup.deal.core.network.DataError

/**
 * State for the Contact Us screen (web component D5).
 */
data class ContactState(
    val user: User? = null,
    val name: String = "",
    val phone: String = "",
    val selectedTopic: ContactTopic = ContactTopic.SELL,
    val message: String = "",
    val isSubmitting: Boolean = false,
    val validationErrors: List<Int> = emptyList(),
    val submitError: DataError? = null
)

/**
 * User actions / intents for the Contact Us screen.
 */
sealed interface ContactIntent {
    data class NameChanged(val value: String) : ContactIntent
    data class PhoneChanged(val value: String) : ContactIntent
    data class TopicSelected(val topic: ContactTopic) : ContactIntent
    data class MessageChanged(val value: String) : ContactIntent
    data object SubmitClicked : ContactIntent
    data object WhatsAppClicked : ContactIntent
    data object HotlineClicked : ContactIntent
    data object EmailClicked : ContactIntent
    data object AboutClicked : ContactIntent
}

/**
 * One-off effects for the Contact Us screen.
 */
sealed interface ContactEffect {
    data class OpenWhatsApp(val url: String) : ContactEffect
    data class DialHotline(val uri: String) : ContactEffect
    data class OpenEmail(val uri: String) : ContactEffect
    data object OpenAbout : ContactEffect

    /** The message was sent: open the shared confirmation, as the website's `#thanks/contact`. */
    data class OpenThanks(val inquiryId: Int) : ContactEffect
    data class ShowToast(val messageRes: Int) : ContactEffect
    data object ScrollToTop : ContactEffect
}
