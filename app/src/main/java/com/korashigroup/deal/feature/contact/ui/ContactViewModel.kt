package com.korashigroup.deal.feature.contact.ui

import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.R
import com.korashigroup.deal.core.data.inquiries.InquiriesRepository
import com.korashigroup.deal.core.data.session.SessionRepository
import com.korashigroup.deal.core.model.ContactInquiry
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.ui.MviViewModel
import com.korashigroup.deal.core.util.MobileNumber
import com.korashigroup.deal.core.util.SupportContacts
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class ContactViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val inquiriesRepository: InquiriesRepository
) : MviViewModel<ContactState, ContactIntent, ContactEffect>(ContactState()) {

    init {
        viewModelScope.launch {
            sessionRepository.currentUser.collect { user ->
                setState {
                    copy(
                        user = user,
                        name = if (name.isBlank() && user != null) user.fullName else name,
                        phone = if (phone.isBlank() && user != null) user.phone else phone
                    )
                }
            }
        }
    }

    override fun onIntent(intent: ContactIntent) {
        when (intent) {
            is ContactIntent.NameChanged -> {
                setState {
                    copy(
                        name = intent.value,
                        validationErrors = validationErrors - R.string.contact_error_name
                    )
                }
            }

            is ContactIntent.PhoneChanged -> {
                val normalized = MobileNumber.normalize(intent.value)
                setState {
                    copy(
                        phone = normalized,
                        validationErrors = validationErrors - R.string.contact_error_phone
                    )
                }
            }

            is ContactIntent.TopicSelected -> {
                setState { copy(selectedTopic = intent.topic) }
            }

            is ContactIntent.MessageChanged -> {
                setState {
                    copy(
                        message = intent.value,
                        validationErrors = validationErrors - R.string.contact_error_message
                    )
                }
            }

            ContactIntent.SubmitClicked -> submit()

            ContactIntent.WhatsAppClicked -> {
                sendEffect(ContactEffect.OpenWhatsApp(SupportContacts.whatsAppUrl()))
            }

            ContactIntent.HotlineClicked -> {
                sendEffect(ContactEffect.DialHotline(SupportContacts.HOTLINE_DIAL_URI))
            }

            ContactIntent.EmailClicked -> {
                sendEffect(ContactEffect.OpenEmail(SupportContacts.EMAIL_URI))
            }

            ContactIntent.AboutClicked -> {
                sendEffect(ContactEffect.OpenAbout)
            }

            ContactIntent.ResetSent -> {
                setState {
                    copy(
                        sent = false,
                        message = "",
                        createdInquiryId = null,
                        validationErrors = emptyList(),
                        submitError = null
                    )
                }
            }
        }
    }

    private fun submit() {
        val currentState = state.value
        if (currentState.isSubmitting) return

        val errors = buildList {
            if (currentState.name.trim().length < 2) {
                add(R.string.contact_error_name)
            }
            if (!MobileNumber.isValid(currentState.phone.trim())) {
                add(R.string.contact_error_phone)
            }
            if (currentState.message.trim().length <= 3) {
                add(R.string.contact_error_message)
            }
        }

        if (errors.isNotEmpty()) {
            setState { copy(validationErrors = errors) }
            sendEffect(ContactEffect.ScrollToTop)
            return
        }

        setState {
            copy(
                isSubmitting = true,
                validationErrors = emptyList(),
                submitError = null
            )
        }

        viewModelScope.launch {
            val inquiry = ContactInquiry(
                name = currentState.name.trim(),
                phone = currentState.phone.trim(),
                topic = currentState.selectedTopic,
                message = currentState.message.trim()
            )

            when (val result = inquiriesRepository.submitContactInquiry(inquiry)) {
                is ApiResult.Success -> {
                    setState {
                        copy(
                            isSubmitting = false,
                            sent = true,
                            createdInquiryId = result.data.id
                        )
                    }
                    sendEffect(ContactEffect.ShowSuccess)
                }

                is ApiResult.Failure -> {
                    setState {
                        copy(
                            isSubmitting = false,
                            submitError = result.error
                        )
                    }
                    sendEffect(ContactEffect.ShowToast(R.string.contact_error_general))
                }
            }
        }
    }
}
