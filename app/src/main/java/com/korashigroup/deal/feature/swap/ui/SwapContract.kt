package com.korashigroup.deal.feature.swap.ui

import androidx.annotation.StringRes
import com.korashigroup.deal.core.model.LocalizedText
import com.korashigroup.deal.core.model.Region
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.core.util.MobileNumber
import com.korashigroup.deal.feature.swap.domain.MyUnit
import com.korashigroup.deal.feature.swap.domain.SwapMatch
import com.korashigroup.deal.feature.swap.domain.SwapTypeFilter
import com.korashigroup.deal.feature.swap.domain.SwapWish

data class SwapState(
    val isLoading: Boolean = true,
    val error: DataError? = null,
    val mine: MyUnit = MyUnit(),
    val wish: SwapWish = SwapWish(),
    /** Region chips after "Any area", from lookups. */
    val regions: List<Region> = emptyList(),
    /** Type chips after "Any home" and "Any type": every type of every category, from lookups. */
    val types: List<LocalizedText> = emptyList(),
    val matches: List<SwapMatch> = emptyList(),
    val savedIds: Set<String> = emptySet(),
    val compareIds: Set<String> = emptySet(),
    /** The "Request the swap" sheet while open. */
    val request: SwapRequestForm? = null,
    /** The unit just requested: "Swap request received" replaces the tab until Keep browsing. */
    val sent: UnitListing? = null
)

/** The request sheet for [match]; name and mobile start from the signed-in user, as on the website. */
data class SwapRequestForm(
    val match: SwapMatch,
    val name: String = "",
    val mobile: String = "",
    /** Set by the first Send, so empty fields only turn red after a try. */
    val showErrors: Boolean = false,
    val isSending: Boolean = false,
    val sendError: DataError? = null
) {
    val nameMissing: Boolean get() = name.trim().length < MIN_NAME_LENGTH
    val mobileInvalid: Boolean get() = !MobileNumber.isValid(mobile)

    private companion object {
        const val MIN_NAME_LENGTH = 2
    }
}

sealed interface SwapIntent {
    data object Retry : SwapIntent

    // Amount fields send the raw text; the ViewModel keeps digits only.
    data class PaidChanged(val text: String) : SwapIntent

    data class MonthlyChanged(val text: String) : SwapIntent

    data class PriceChanged(val text: String) : SwapIntent

    data class ArrearsToggled(val on: Boolean) : SwapIntent

    data class ArrearsChanged(val text: String) : SwapIntent

    data class LowerMonthlyToggled(val on: Boolean) : SwapIntent

    /** Null is "Any area". */
    data class RegionPicked(val regionId: Int?) : SwapIntent

    data class TypePicked(val type: SwapTypeFilter) : SwapIntent

    data class UnitClicked(val unitId: String) : SwapIntent

    data class FavouriteClicked(val unitId: String) : SwapIntent

    data class CompareClicked(val unitId: String) : SwapIntent

    /** "WhatsApp us" when nothing matches, and "In a hurry? WhatsApp us" after a request. */
    data object WhatsAppClicked : SwapIntent

    data class RequestClicked(val unitId: String) : SwapIntent

    data object RequestDismissed : SwapIntent

    data class NameChanged(val value: String) : SwapIntent

    data class MobileChanged(val value: String) : SwapIntent

    data object SendClicked : SwapIntent

    /** Back to the list from "Swap request received". */
    data object KeepBrowsingClicked : SwapIntent
}

sealed interface SwapEffect {
    data class OpenUnit(val unitId: String) : SwapEffect

    data object OpenLogin : SwapEffect

    data object OpenWhatsApp : SwapEffect

    data class ShowToast(@StringRes val messageRes: Int) : SwapEffect
}
