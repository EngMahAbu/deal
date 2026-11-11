package com.korashigroup.deal.feature.sell.ui.request

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.R
import com.korashigroup.deal.core.model.SellRequestFigures
import com.korashigroup.deal.core.model.SellRequestPart
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.ui.MviViewModel
import com.korashigroup.deal.core.ui.messageRes
import com.korashigroup.deal.core.util.SupportContacts
import com.korashigroup.deal.feature.sell.domain.SellRequestFormData
import com.korashigroup.deal.feature.sell.domain.SellRequestsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

/** Key of `SellRequestDetailRoute.code` in the saved state: type-safe routes store arguments by property name. */
internal const val SELL_REQUEST_CODE_ARG = "code"

@HiltViewModel
class SellRequestViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: SellRequestsRepository
) : MviViewModel<SellRequestState, SellRequestIntent, SellRequestEffect>(SellRequestState()) {
    private val code: String = savedStateHandle.get<String>(SELL_REQUEST_CODE_ARG).orEmpty()

    init {
        load()
    }

    override fun onIntent(intent: SellRequestIntent) {
        when (intent) {
            SellRequestIntent.Retry -> if (!currentState.loading) load()

            SellRequestIntent.BackClicked -> {
                if (currentState.activeWizardStep != null) {
                    setState { copy(activeWizardStep = null, validationErrors = emptyList()) }
                } else {
                    sendEffect(SellRequestEffect.Close)
                }
            }

            is SellRequestIntent.AdvisorClicked -> {
                val url = SupportContacts.whatsAppUrl("About my request $code")
                sendEffect(SellRequestEffect.OpenWhatsApp(url))
            }

            is SellRequestIntent.OpenStep -> {
                val form = currentState.editingForm ?: currentState.request?.form
                    ?: SellRequestFormData()
                setState {
                    copy(
                        editingForm = form,
                        activeWizardStep = intent.step,
                        validationErrors = emptyList()
                    )
                }
            }

            SellRequestIntent.ContinueClicked -> {
                val req = currentState.request
                val form = currentState.editingForm ?: req?.form ?: SellRequestFormData()
                val figures = req?.figures
                val firstIncomplete = when {
                    figures == null -> 0
                    !figures.isDone(SellRequestPart.Specs) -> 0
                    !figures.isDone(SellRequestPart.Installments) -> 1
                    !figures.isDone(SellRequestPart.Dues) -> 2
                    !figures.isDone(SellRequestPart.Docs) -> 4
                    else -> 0
                }
                setState {
                    copy(
                        editingForm = form,
                        activeWizardStep = firstIncomplete,
                        validationErrors = emptyList()
                    )
                }
            }

            SellRequestIntent.CloseWizard -> {
                setState { copy(activeWizardStep = null, validationErrors = emptyList()) }
            }

            is SellRequestIntent.WizardStepClicked -> {
                val current = currentState.activeWizardStep ?: 0
                if (intent.step < current) {
                    setState {
                        copy(activeWizardStep = intent.step, validationErrors = emptyList())
                    }
                } else if (intent.step > current) {
                    val errors = validateStep(current, currentState.editingForm)
                    if (errors.isNotEmpty()) {
                        setState { copy(validationErrors = errors) }
                    } else {
                        setState {
                            copy(activeWizardStep = intent.step, validationErrors = emptyList())
                        }
                    }
                }
            }

            is SellRequestIntent.UpdateForm -> {
                val currentForm = currentState.editingForm ?: currentState.request?.form
                    ?: SellRequestFormData()
                val newForm = intent.transform(currentForm)
                setState { copy(editingForm = newForm) }
            }

            is SellRequestIntent.SaveStep -> {
                val current = currentState.activeWizardStep ?: 0
                val form = currentState.editingForm ?: currentState.request?.form
                    ?: SellRequestFormData()
                val errors = validateStep(current, form)
                if (errors.isNotEmpty()) {
                    setState { copy(validationErrors = errors) }
                    return
                }
                var updatedForm = form
                if (current == 2) {
                    updatedForm = updatedForm.copy(duesConfirmed = true)
                }

                val currentReq = currentState.request
                val updatedReq = if (currentReq != null) {
                    val newFigures = SellRequestFigures(
                        contractPrice = updatedForm.contractPrice,
                        paid = updatedForm.paidAmount,
                        hasFines = updatedForm.hasLatePenalties,
                        fines = updatedForm.latePenaltiesAmount,
                        deductFines = updatedForm.deductPenaltiesFromPrice,
                        discountOn = updatedForm.willingToDiscount,
                        discount = updatedForm.discountAmount,
                        areaM2 = updatedForm.areaM2,
                        finishing = updatedForm.finishing.ifBlank { null },
                        deliveryStatus = updatedForm.deliveryStatus.ifBlank { null },
                        installmentValue = updatedForm.installmentValue,
                        installmentFrequency = updatedForm.installmentFrequency.ifBlank {
                            null
                        },
                        duesConfirmed = updatedForm.duesConfirmed,
                        hasContractDocument = currentReq.figures.hasContractDocument
                    )
                    currentReq.copy(
                        figures = newFigures,
                        form = updatedForm,
                        stage = newFigures.stage(currentReq.stage.name),
                        negotiable = updatedForm.negotiable,
                        swap = updatedForm.eligibleForSwap
                    )
                } else {
                    null
                }

                if (intent.targetStep != null) {
                    setState {
                        copy(
                            request = updatedReq ?: request,
                            editingForm = updatedForm,
                            activeWizardStep = intent.targetStep,
                            validationErrors = emptyList()
                        )
                    }
                } else {
                    setState {
                        copy(
                            request = updatedReq ?: request,
                            editingForm = updatedForm,
                            activeWizardStep = null,
                            validationErrors = emptyList()
                        )
                    }
                }
            }

            SellRequestIntent.AddPhotoClicked -> {}

            is SellRequestIntent.PhotoAdded -> {
                val req = currentState.request ?: return
                if (req.photos.size < 12) {
                    val updatedPhotos = req.photos + intent.uri
                    val updatedReq = req.copy(photos = updatedPhotos)
                    setState { copy(request = updatedReq) }
                }
            }

            is SellRequestIntent.PhotoRemoved -> {
                val req = currentState.request ?: return
                if (intent.index in req.photos.indices) {
                    val updatedPhotos = req.photos.toMutableList().apply { removeAt(intent.index) }
                    val updatedReq = req.copy(photos = updatedPhotos)
                    setState { copy(request = updatedReq) }
                }
            }
        }
    }

    private fun validateStep(step: Int, form: SellRequestFormData?): List<Int> {
        if (form == null) return emptyList()
        val errors = mutableListOf<Int>()
        when (step) {
            0 -> {
                if (form.areaM2 <= 0.0) errors.add(R.string.wizard_size)
                if (form.finishing.isBlank()) errors.add(R.string.wizard_finishing)
                if (form.deliveryStatus.isBlank()) errors.add(R.string.wizard_delivery)
            }

            1 -> {
                val balance = (form.contractPrice - form.paidAmount).coerceAtLeast(0)
                if (balance > 0) {
                    if (form.installmentValue <= 0L) errors.add(R.string.wizard_installment_amount)
                    if (form.installmentFrequency.isBlank()) errors.add(R.string.wizard_paid_every)
                }
            }

            2 -> {
                if (form.hasLatePenalties && form.latePenaltiesAmount <= 0L) {
                    errors.add(R.string.wizard_overdue_amount)
                }
            }

            3 -> {
                if (form.willingToDiscount && form.discountAmount <= 0L) {
                    errors.add(R.string.wizard_discount_amount)
                }
            }
        }
        return errors
    }

    private fun load() {
        setState { copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val result = repository.getRequest(code)) {
                is ApiResult.Success -> setState {
                    copy(
                        loading = false,
                        request = result.data,
                        editingForm = result.data.form
                    )
                }

                is ApiResult.Failure -> setState {
                    copy(loading = false, error = result.error.messageRes())
                }
            }
        }
    }
}
