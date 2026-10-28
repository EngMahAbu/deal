package com.korashigroup.deal.feature.sell.ui

import androidx.annotation.StringRes
import com.korashigroup.deal.R

/** The four steps of the sell form, in order, as on the website and iOS. */
enum class SellStep(@StringRes val label: Int) {
    Details(R.string.sell_step_details),
    Unit(R.string.sell_step_unit),
    Money(R.string.sell_step_money),
    Photos(R.string.sell_step_photos);

    val number: Int get() = ordinal + 1
}

/** A required answer the current step is missing, named in the "Missing:" box. */
enum class SellMissing(@StringRes val label: Int) {
    Name(R.string.sell_missing_name),
    Mobile(R.string.sell_missing_mobile)
}

data class SellState(
    val step: SellStep = SellStep.Details,
    val ownerName: String = "",
    val ownerMobile: String = "",
    /** Filled when Next finds gaps; cleared on any step change. */
    val missing: List<SellMissing> = emptyList()
)

sealed interface SellIntent {
    data class NameChanged(val value: String) : SellIntent

    data class MobileChanged(val value: String) : SellIntent

    data object NextClicked : SellIntent

    data object BackClicked : SellIntent

    /** A step in the strip; only steps already passed can be opened again. */
    data class StepClicked(val step: SellStep) : SellIntent

    data object WhatsAppClicked : SellIntent
}

sealed interface SellEffect {
    /** Bring the form card back into view, so the new step or the "Missing:" box shows. */
    data object ScrollToForm : SellEffect

    data object OpenWhatsApp : SellEffect
}
