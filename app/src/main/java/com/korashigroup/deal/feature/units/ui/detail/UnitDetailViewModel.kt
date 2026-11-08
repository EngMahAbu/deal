package com.korashigroup.deal.feature.units.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.R
import com.korashigroup.deal.core.data.compare.CompareRepository
import com.korashigroup.deal.core.data.favorites.FavoritesRepository
import com.korashigroup.deal.core.data.units.UnitsRepository
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.core.network.onFailure
import com.korashigroup.deal.core.ui.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

/** Key of `UnitDetailRoute.unitId` in the saved state: type-safe routes store arguments under their property names. */
internal const val UNIT_ID_ARG = "unitId"

/** One unit by id or public code, then its similar units from `GET /api/units/{id}/similar`. */
@HiltViewModel
class UnitDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val unitsRepository: UnitsRepository,
    private val favoritesRepository: FavoritesRepository,
    private val compareRepository: CompareRepository
) : MviViewModel<UnitDetailState, UnitDetailIntent, UnitDetailEffect>(UnitDetailState()) {
    private val unitId: String = checkNotNull(savedStateHandle[UNIT_ID_ARG])

    init {
        load()
        viewModelScope.launch {
            favoritesRepository.savedIds.collect { ids -> setState { copy(savedIds = ids) } }
        }
        viewModelScope.launch {
            compareRepository.compareIds.collect { ids -> setState { copy(compareIds = ids) } }
        }
    }

    override fun onIntent(intent: UnitDetailIntent) {
        val unit = currentState.unit
        when (intent) {
            UnitDetailIntent.Retry -> load()

            is UnitDetailIntent.PhotoSelected -> setState { copy(photoIndex = intent.index) }

            UnitDetailIntent.SaveClicked -> unit?.let { toggleSaved(it.id) }

            UnitDetailIntent.CompareClicked -> unit?.let {
                viewModelScope.launch {
                    val added = compareRepository.toggleCompare(it.id)
                    if (!added) sendEffect(UnitDetailEffect.ShowToast(R.string.compare_max_reached))
                }
            }

            UnitDetailIntent.ShareClicked -> unit?.let {
                sendEffect(UnitDetailEffect.ShareUnit(it))
            }

            UnitDetailIntent.VerifyClicked ->
                sendEffect(UnitDetailEffect.OpenVerify(unit?.publicCode ?: unit?.id))

            UnitDetailIntent.BookViewingClicked ->
                unit?.let { sendEffect(UnitDetailEffect.OpenWhatsApp(it, viewing = true)) }

            UnitDetailIntent.WhatsAppClicked ->
                unit?.let { sendEffect(UnitDetailEffect.OpenWhatsApp(it, viewing = false)) }

            UnitDetailIntent.OwnUnitClicked -> sendEffect(UnitDetailEffect.OpenSell)

            UnitDetailIntent.OffersClicked -> sendEffect(UnitDetailEffect.OpenOffers)

            is UnitDetailIntent.SimilarUnitClicked ->
                sendEffect(UnitDetailEffect.OpenUnit(intent.unitId))

            is UnitDetailIntent.SimilarFavouriteClicked -> toggleSaved(intent.unitId)

            is UnitDetailIntent.SimilarCompareClicked -> viewModelScope.launch {
                val added = compareRepository.toggleCompare(intent.unitId)
                if (!added) sendEffect(UnitDetailEffect.ShowToast(R.string.compare_max_reached))
            }
        }
    }

    // The heart flips at once (the repository updates savedIds); signed out it opens Login instead.
    private fun toggleSaved(id: String) {
        viewModelScope.launch {
            favoritesRepository.toggle(id).onFailure { error ->
                if (error == DataError.Unauthorized) sendEffect(UnitDetailEffect.OpenLogin)
            }
        }
    }

    private fun load() {
        setState { copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = unitsRepository.getUnit(unitId)) {
                is ApiResult.Failure -> setState { copy(isLoading = false, error = result.error) }

                is ApiResult.Success -> {
                    setState { copy(isLoading = false, unit = result.data) }
                    // Similar units are extra: a failure just leaves the section out.
                    val similar = unitsRepository.getSimilarUnits(result.data.id)
                    if (similar is ApiResult.Success) {
                        setState { copy(similar = similar.data.filter { it.id != result.data.id }) }
                    }
                }
            }
        }
    }
}
