package com.korashigroup.deal.feature.sell.ui.request

import androidx.annotation.StringRes
import com.korashigroup.deal.feature.sell.domain.SellRequestDetail
import com.korashigroup.deal.feature.sell.domain.SellRequestFormData

data class SellRequestState(
    val loading: Boolean = true,
    val request: SellRequestDetail? = null,
    /** Why the request could not be loaded; with [request] null the page shows it with Retry. */
    @StringRes val error: Int? = null,
    /** When not null, the multi-step unit details wizard is open at this step index (0..4). */
    val activeWizardStep: Int? = null,
    /** Form data being edited in the wizard. */
    val editingForm: SellRequestFormData? = null,
    /** Missing required field labels for the current step. */
    val validationErrors: List<Int> = emptyList(),
    val saving: Boolean = false
)

sealed interface SellRequestIntent {
    data object Retry : SellRequestIntent
    data object BackClicked : SellRequestIntent
    data object AdvisorClicked : SellRequestIntent
    data class OpenStep(val step: Int) : SellRequestIntent
    data object ContinueClicked : SellRequestIntent
    data object CloseWizard : SellRequestIntent
    data class WizardStepClicked(val step: Int) : SellRequestIntent
    data class UpdateForm(val transform: (SellRequestFormData) -> SellRequestFormData) :
        SellRequestIntent
    data class SaveStep(val targetStep: Int?) : SellRequestIntent
    data object AddPhotoClicked : SellRequestIntent
    data class PhotoAdded(val uri: String) : SellRequestIntent
    data class PhotoRemoved(val index: Int) : SellRequestIntent
}

sealed interface SellRequestEffect {
    data object Close : SellRequestEffect
    data class OpenWhatsApp(val url: String) : SellRequestEffect
}
