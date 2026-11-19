package com.korashigroup.deal.feature.legal.ui

import com.korashigroup.deal.core.ui.MviViewModel
import com.korashigroup.deal.core.util.SupportContacts
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PrivacyViewModel @Inject constructor() :
    MviViewModel<PrivacyState, PrivacyIntent, PrivacyEffect>(PrivacyState()) {

    override fun onIntent(intent: PrivacyIntent) {
        when (intent) {
            PrivacyIntent.ToggleContents -> {
                setState { copy(isContentsExpanded = !isContentsExpanded) }
            }

            is PrivacyIntent.SectionClicked -> {
                setState { copy(isContentsExpanded = false) }
                sendEffect(PrivacyEffect.ScrollToSection(intent.index))
            }

            PrivacyIntent.WhatsAppClicked -> {
                sendEffect(
                    PrivacyEffect.OpenWhatsApp(
                        SupportContacts.whatsAppUrl("سؤال عن سياسة الخصوصية")
                    )
                )
            }

            PrivacyIntent.HotlineClicked -> {
                sendEffect(PrivacyEffect.DialHotline(SupportContacts.HOTLINE_DIAL_URI))
            }
        }
    }
}
