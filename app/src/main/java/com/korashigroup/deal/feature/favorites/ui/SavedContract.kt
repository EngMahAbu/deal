package com.korashigroup.deal.feature.favorites.ui

import androidx.annotation.StringRes
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.network.DataError

data class SavedState(
    /** True until the first list arrives, so the empty card never flashes before the saved units. */
    val loading: Boolean = true,
    val units: List<UnitListing> = emptyList(),
    val error: DataError? = null,
    val compareIds: Set<String> = emptySet()
)

sealed interface SavedIntent {
    /** The screen came back to the foreground: a unit may have been saved or removed elsewhere. */
    data object Refresh : SavedIntent

    data object Retry : SavedIntent

    data class UnitClicked(val id: String) : SavedIntent

    data class UnsaveClicked(val id: String) : SavedIntent

    data class CompareClicked(val id: String) : SavedIntent

    data object BrowseClicked : SavedIntent
}

sealed interface SavedEffect {
    data class OpenUnit(val id: String) : SavedEffect

    data object OpenBuy : SavedEffect

    /** The server kept a unit the user removed; the list reloads and it reappears. */
    data object UnsaveFailed : SavedEffect

    data class ShowToast(@StringRes val messageRes: Int) : SavedEffect
}
