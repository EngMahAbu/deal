package com.korashigroup.deal.feature.favorites.ui

import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.R
import com.korashigroup.deal.core.data.compare.CompareRepository
import com.korashigroup.deal.core.data.favorites.FavoritesRepository
import com.korashigroup.deal.core.data.session.SessionRepository
import com.korashigroup.deal.core.network.onFailure
import com.korashigroup.deal.core.network.onSuccess
import com.korashigroup.deal.core.ui.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel
class SavedViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val favoritesRepository: FavoritesRepository,
    private val compareRepository: CompareRepository
) : MviViewModel<SavedState, SavedIntent, SavedEffect>(SavedState()) {
    private var loadJob: Job? = null
    private var signedIn = false

    init {
        // Saved units live on the server per account; signed out there is nothing to load until the offline
        // favourites slice adds a local list.
        viewModelScope.launch {
            sessionRepository.currentUser.collect { user ->
                signedIn = user != null
                if (signedIn) {
                    load()
                } else {
                    loadJob?.cancel()
                    setState { SavedState(loading = false) }
                }
            }
        }
        viewModelScope.launch {
            compareRepository.compareIds.collect { ids ->
                setState { copy(compareIds = ids) }
            }
        }
    }

    override fun onIntent(intent: SavedIntent) {
        when (intent) {
            SavedIntent.Refresh -> if (signedIn && loadJob?.isActive != true) load()

            SavedIntent.Retry -> if (signedIn) load()

            is SavedIntent.UnitClicked -> sendEffect(SavedEffect.OpenUnit(intent.id))

            is SavedIntent.UnsaveClicked -> unsave(intent.id)

            is SavedIntent.CompareClicked -> viewModelScope.launch {
                val added = compareRepository.toggleCompare(intent.id)
                if (!added) {
                    sendEffect(SavedEffect.ShowToast(R.string.compare_max_reached))
                }
            }

            SavedIntent.BrowseClicked -> sendEffect(SavedEffect.OpenBuy)
        }
    }

    // A refresh keeps the current cards on screen; only the first load shows the spinner.
    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            setState { copy(loading = loading || units.isEmpty(), error = null) }
            favoritesRepository.getSavedUnits()
                .onSuccess { units -> setState { copy(loading = false, units = units) } }
                .onFailure { error ->
                    setState {
                        // A failed background refresh keeps the list; only an empty screen shows the error.
                        if (units.isEmpty()) {
                            copy(
                                loading = false,
                                error = error
                            )
                        } else {
                            copy(loading = false)
                        }
                    }
                }
        }
    }

    // Removed at once like iOS; if the server refuses, the list is reloaded so the card comes back.
    private fun unsave(id: String) {
        setState { copy(units = units.filterNot { it.id == id }) }
        viewModelScope.launch {
            favoritesRepository.toggle(id).onFailure {
                sendEffect(SavedEffect.UnsaveFailed)
                load()
            }
        }
    }
}
