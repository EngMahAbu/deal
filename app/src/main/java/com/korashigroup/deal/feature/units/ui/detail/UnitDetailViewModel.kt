package com.korashigroup.deal.feature.units.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.R
import com.korashigroup.deal.core.data.compare.CompareRepository
import com.korashigroup.deal.core.data.favorites.FavoritesRepository
import com.korashigroup.deal.core.data.inquiries.InquiriesRepository
import com.korashigroup.deal.core.data.session.SessionRepository
import com.korashigroup.deal.core.data.units.UnitsRepository
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.model.ViewingInquiry
import com.korashigroup.deal.core.model.cashRequired
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.core.network.onFailure
import com.korashigroup.deal.core.ui.MviViewModel
import com.korashigroup.deal.core.util.MobileNumber
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.math.abs
import kotlinx.coroutines.launch

/** Key of `UnitDetailRoute.unitId` in the saved state: type-safe routes store arguments under their property names. */
internal const val UNIT_ID_ARG = "unitId"

/** One unit by id or public code, then its similar units from `GET /api/units/{id}/similar`. */
@HiltViewModel
class UnitDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val unitsRepository: UnitsRepository,
    private val favoritesRepository: FavoritesRepository,
    private val compareRepository: CompareRepository,
    private val sessionRepository: SessionRepository,
    private val inquiriesRepository: InquiriesRepository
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
        viewModelScope.launch {
            sessionRepository.currentUser.collect { user -> setState { copy(user = user) } }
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

            UnitDetailIntent.BookViewingClicked -> {
                val user = currentState.user
                if (user == null) {
                    sendEffect(UnitDetailEffect.OpenLogin)
                } else {
                    setState {
                        copy(
                            bookingForm = ViewingBookingForm(
                                name = user.fullName,
                                phone = user.phone
                            )
                        )
                    }
                }
            }

            UnitDetailIntent.BookingDismissed -> setState { copy(bookingForm = null) }

            is UnitDetailIntent.BookingNameChanged -> setState {
                copy(bookingForm = bookingForm?.copy(name = intent.value))
            }

            is UnitDetailIntent.BookingPhoneChanged -> {
                val normalized = MobileNumber.normalize(intent.value)
                setState {
                    copy(bookingForm = bookingForm?.copy(phone = normalized))
                }
            }

            is UnitDetailIntent.BookingNotesChanged -> setState {
                copy(bookingForm = bookingForm?.copy(notes = intent.value))
            }

            UnitDetailIntent.BookingSubmitClicked -> submitBooking()

            // Signed out it opens Login first, as the website does for this link.
            UnitDetailIntent.WhatsAppClicked -> when {
                currentState.user == null -> sendEffect(UnitDetailEffect.OpenLogin)
                unit != null -> sendEffect(UnitDetailEffect.OpenWhatsApp(unit, viewing = false))
            }

            UnitDetailIntent.OwnUnitClicked -> sendEffect(UnitDetailEffect.OpenSell)

            UnitDetailIntent.OffersClicked -> sendEffect(UnitDetailEffect.OpenOffers)

            UnitDetailIntent.CompareProjectClicked -> sendEffect(UnitDetailEffect.OpenCompare)

            UnitDetailIntent.BuyerRulesClicked -> sendEffect(UnitDetailEffect.OpenBuyerRules)

            is UnitDetailIntent.SimilarUnitClicked ->
                sendEffect(UnitDetailEffect.OpenUnit(intent.unitId))

            is UnitDetailIntent.SimilarFavouriteClicked -> toggleSaved(intent.unitId)

            is UnitDetailIntent.SimilarCompareClicked -> viewModelScope.launch {
                val added = compareRepository.toggleCompare(intent.unitId)
                if (!added) sendEffect(UnitDetailEffect.ShowToast(R.string.compare_max_reached))
            }
        }
    }

    private fun submitBooking() {
        val form = currentState.bookingForm ?: return
        val unit = currentState.unit ?: return
        if (form.isSubmitting) return

        if (form.nameMissing || form.phoneInvalid) {
            setState { copy(bookingForm = form.copy(showErrors = true)) }
            return
        }

        setState { copy(bookingForm = form.copy(isSubmitting = true, submitError = null)) }

        viewModelScope.launch {
            val inquiry = ViewingInquiry(
                unitId = unit.id,
                name = form.name.trim(),
                phone = form.phone.trim(),
                message = form.notes.trim().takeIf { it.isNotBlank() }
            )
            when (val result = inquiriesRepository.submitViewingInquiry(inquiry)) {
                is ApiResult.Success -> {
                    setState { copy(bookingForm = null) }
                    sendEffect(
                        UnitDetailEffect.OpenThanks(
                            inquiryId = result.data.id,
                            unitCode = unit.codeForDisplay
                        )
                    )
                }

                is ApiResult.Failure -> {
                    setState {
                        copy(
                            bookingForm = currentState.bookingForm?.copy(
                                isSubmitting = false,
                                submitError = result.error
                            )
                        )
                    }
                }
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
                    val unit = result.data
                    setState { copy(isLoading = false, unit = unit) }

                    // Match website: load all units to compute exact project units and client-side similar units
                    val allUnitsResult = unitsRepository.getAllUnits()
                    if (allUnitsResult is ApiResult.Success) {
                        val allUnits = allUnitsResult.data
                        val otherInProject = allUnits.filter { other ->
                            other.id != unit.id &&
                                (
                                    other.compound.ar.equals(unit.compound.ar, ignoreCase = true) ||
                                        other.compound.en.equals(
                                            unit.compound.en,
                                            ignoreCase = true
                                        )
                                    )
                        }
                        val cashList =
                            otherInProject.map { it.cashRequired } + unit.cashRequired
                        val lowestCash = cashList.minOrNull() ?: unit.cashRequired
                        val similar = rankSimilarUnits(unit, allUnits)
                        setState {
                            copy(
                                projectOtherUnitsCount = otherInProject.size,
                                projectLowestCash = lowestCash,
                                similar = similar
                            )
                        }
                    } else {
                        // Fallback to backend endpoint
                        val similar = unitsRepository.getSimilarUnits(unit.id)
                        if (similar is ApiResult.Success) {
                            setState { copy(similar = similar.data.filter { it.id != unit.id }) }
                        }
                    }
                }
            }
        }
    }

    private fun rankSimilarUnits(
        current: UnitListing,
        allUnits: List<UnitListing>,
        count: Int = 3
    ): List<UnitListing> = allUnits
        .filter { it.id != current.id }
        .sortedWith(
            compareByDescending<UnitListing> { other ->
                current.place.districtId != null &&
                    other.place.districtId == current.place.districtId
            }.thenByDescending { other ->
                current.place.subAreaId != null &&
                    other.place.subAreaId == current.place.subAreaId
            }.thenByDescending { other ->
                other.place.region.ar.equals(current.place.region.ar, ignoreCase = true) ||
                    other.place.region.en.equals(current.place.region.en, ignoreCase = true)
            }.thenBy { other ->
                abs(other.cashRequired - current.cashRequired)
            }
        )
        .take(count)
}
