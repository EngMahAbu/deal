package com.korashigroup.deal.feature.legal.ui

import com.korashigroup.deal.core.ui.MviViewModel
import com.korashigroup.deal.core.util.SupportContacts
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class TermsViewModel @Inject constructor() :
    MviViewModel<TermsState, TermsIntent, TermsEffect>(TermsState()) {

    override fun onIntent(intent: TermsIntent) {
        when (intent) {
            TermsIntent.ToggleContents -> {
                setState { copy(isContentsExpanded = !isContentsExpanded) }
            }

            is TermsIntent.SectionClicked -> {
                setState { copy(isContentsExpanded = false) }
                sendEffect(TermsEffect.ScrollToSection(intent.index))
            }

            TermsIntent.WhatsAppClicked -> {
                sendEffect(
                    TermsEffect.OpenWhatsApp(
                        SupportContacts.whatsAppUrl("سؤال عن الشروط والأحكام")
                    )
                )
            }

            TermsIntent.HotlineClicked -> {
                sendEffect(TermsEffect.DialHotline(SupportContacts.HOTLINE_DIAL_URI))
            }

            TermsIntent.OpenRulesClicked -> {
                sendEffect(TermsEffect.NavigateToRules)
            }
        }
    }
}
