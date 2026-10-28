package com.korashigroup.deal.feature.faq.ui

/** Which question is open: one at a time, like iOS and the website ([expanded] is its position, or null). */
data class FaqState(val expanded: Int? = null)

sealed interface FaqIntent {
    /** Tapping a question opens it, or closes it when it is already open. */
    data class QuestionClicked(val index: Int) : FaqIntent
}

/** The page has no one-off events; Close is handled by the caller of the screen. */
sealed interface FaqEffect
