package com.korashigroup.deal.feature.inquiries.ui

import com.korashigroup.deal.core.model.UnitListing

/** Keys of `ThanksRoute` in the saved state: type-safe routes store arguments under their property names. */
internal const val THANKS_KIND_ARG = "kind"
internal const val THANKS_INQUIRY_ID_ARG = "inquiryId"
internal const val THANKS_REFERENCE_ARG = "referenceCode"
internal const val THANKS_UNIT_ID_ARG = "unitId"

/** The website's confirmation kinds (its `#thanks/:kind` route, list `s4`). Unknown ids fall back to [VIEWING]. */
enum class ThanksKind(val id: String) {
    SELL("sell"),
    STATEMENT("statement"),
    VIEWING("viewing"),
    SWAP("swap"),
    CONTACT("contact"),
    ALERT("alert");

    companion object {
        fun fromId(id: String?): ThanksKind =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: VIEWING
    }
}

data class ThanksState(
    val kind: ThanksKind = ThanksKind.VIEWING,
    val inquiryId: String? = null,
    /** The request number for [ThanksKind.SELL], the unit's code for [ThanksKind.VIEWING]. */
    val referenceCode: String? = null,
    /** The unit the request was about: breakdown card for a viewing, compact card for a swap. */
    val unit: UnitListing? = null,
    /** Up to three units like [unit], shown under a viewing confirmation. */
    val suggestions: List<UnitListing> = emptyList(),
    /** True for a moment after the request number is copied, as the website's "Copied" label. */
    val copied: Boolean = false
)

sealed interface ThanksIntent {
    data object BrowseClicked : ThanksIntent
    data object ListUnitClicked : ThanksIntent
    data object HomeClicked : ThanksIntent
    data object CompleteDetailsClicked : ThanksIntent
    data object SwapInsteadClicked : ThanksIntent
    data object WhatsAppClicked : ThanksIntent
    data object CopyCodeClicked : ThanksIntent
    data class UnitClicked(val unitId: String) : ThanksIntent
}

sealed interface ThanksEffect {
    data object OpenBuy : ThanksEffect
    data object OpenSell : ThanksEffect
    data object OpenHome : ThanksEffect

    /** "Complete your unit details": the sell request's own page, as the website's `#requests/<code>`. */
    data class OpenSellRequest(val code: String) : ThanksEffect
    data object OpenSwap : ThanksEffect
    data object OpenWhatsApp : ThanksEffect
    data class CopyCode(val code: String) : ThanksEffect
    data class OpenUnit(val unitId: String) : ThanksEffect
}
