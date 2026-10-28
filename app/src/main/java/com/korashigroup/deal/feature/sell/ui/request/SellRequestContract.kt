package com.korashigroup.deal.feature.sell.ui.request

import androidx.annotation.StringRes
import com.korashigroup.deal.feature.sell.domain.SellRequestDetail

data class SellRequestState(
    val loading: Boolean = true,
    val request: SellRequestDetail? = null,
    /** Why the request could not be loaded; with [request] null the page shows it with Retry. */
    @StringRes val error: Int? = null
)

sealed interface SellRequestIntent {
    data object Retry : SellRequestIntent

    data object BackClicked : SellRequestIntent
}

sealed interface SellRequestEffect {
    data object Close : SellRequestEffect
}
