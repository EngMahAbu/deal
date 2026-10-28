package com.korashigroup.deal.feature.swap.ui

import com.korashigroup.deal.core.model.LocalizedText
import com.korashigroup.deal.core.model.Region
import com.korashigroup.deal.core.network.DataError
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
    val savedIds: Set<String> = emptySet()
)

sealed interface SwapIntent {
    data object Retry : SwapIntent

    // Amount fields send the raw text; the ViewModel keeps digits only.
    data class PaidChanged(val text: String) : SwapIntent

    data class MonthlyChanged(val text: String) : SwapIntent

    data class ArrearsToggled(val on: Boolean) : SwapIntent

    data class ArrearsChanged(val text: String) : SwapIntent

    data class LowerMonthlyToggled(val on: Boolean) : SwapIntent

    /** Null is "Any area". */
    data class RegionPicked(val regionId: Int?) : SwapIntent

    data class TypePicked(val type: SwapTypeFilter) : SwapIntent

    data class UnitClicked(val unitId: String) : SwapIntent

    data class FavouriteClicked(val unitId: String) : SwapIntent

    /** "WhatsApp us" when nothing matches. */
    data object WhatsAppClicked : SwapIntent
}

sealed interface SwapEffect {
    data class OpenUnit(val unitId: String) : SwapEffect

    data object OpenLogin : SwapEffect

    data object OpenWhatsApp : SwapEffect
}
