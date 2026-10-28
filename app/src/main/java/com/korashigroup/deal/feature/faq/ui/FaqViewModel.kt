package com.korashigroup.deal.feature.faq.ui

import com.korashigroup.deal.core.ui.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/** FAQ: the questions are fixed text (no backend endpoint), so the state is only which one is open. */
@HiltViewModel
class FaqViewModel @Inject constructor() :
    MviViewModel<FaqState, FaqIntent, FaqEffect>(FaqState()) {
    override fun onIntent(intent: FaqIntent) {
        when (intent) {
            is FaqIntent.QuestionClicked -> setState {
                copy(expanded = if (expanded == intent.index) null else intent.index)
            }
        }
    }
}
