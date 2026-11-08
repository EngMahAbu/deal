package com.korashigroup.deal.feature.statement.ui

import com.korashigroup.deal.core.model.StatementAttachment
import com.korashigroup.deal.core.model.User
import com.korashigroup.deal.core.network.DataError
import kotlin.math.roundToLong

/**
 * MVI state for the Free Statement Request screen (web component I5/Hm/O5).
 */
data class StatementRequestState(
    val user: User? = null,
    val isSessionChecked: Boolean = false,
    val name: String = "",
    val phone: String = "",
    val developer: String = "",
    val compound: String = "",
    val contractPrice: Long? = null,
    val paidAmount: Long? = null,
    val hasLatePenalties: Boolean = false,
    val latePenaltiesAmount: Long? = null,
    val attachedFileName: String? = null,
    val attachment: StatementAttachment? = null,
    val isSubmitting: Boolean = false,
    val submissionSuccess: Boolean = false,
    val validationErrors: List<Int> = emptyList(),
    val submitError: DataError? = null
) {
    /**
     * Live estimator is valid when both contract price and paid amount are positive,
     * and paid amount does not exceed contract price.
     */
    val isEstimatorValid: Boolean
        get() {
            val contract = contractPrice ?: return false
            val paid = paidAmount ?: return false
            return contract > 0 && paid > 0 && paid <= contract
        }

    /**
     * Developer deduction on cancellation: 10% to 15% of total contract price.
     * Lower refund bound = Paid - 15% of Contract.
     */
    val cancelRefundMin: Long
        get() {
            val contract = contractPrice ?: return 0L
            val paid = paidAmount ?: return 0L
            val deductionMax = (contract * 0.15).roundToLong()
            return (paid - deductionMax).coerceAtLeast(0L)
        }

    /**
     * Developer deduction on cancellation: 10% to 15% of total contract price.
     * Upper refund bound = Paid - 10% of Contract.
     */
    val cancelRefundMax: Long
        get() {
            val contract = contractPrice ?: return 0L
            val paid = paidAmount ?: return 0L
            val deductionMin = (contract * 0.10).roundToLong()
            return (paid - deductionMin).coerceAtLeast(0L)
        }

    /**
     * Cash in hand through DEAL: full paid amount minus any arrears settled on transfer day.
     */
    val cashInHand: Long
        get() {
            val paid = paidAmount ?: return 0L
            val penalties = if (hasLatePenalties) (latePenaltiesAmount ?: 0L) else 0L
            return (paid - penalties).coerceAtLeast(0L)
        }
}

/**
 * User actions / intents for the Free Statement Request screen.
 */
sealed interface StatementRequestIntent {
    data class NameChanged(val value: String) : StatementRequestIntent
    data class PhoneChanged(val value: String) : StatementRequestIntent
    data class DeveloperChanged(val value: String) : StatementRequestIntent
    data class CompoundChanged(val value: String) : StatementRequestIntent
    data class ContractPriceChanged(val value: Long?) : StatementRequestIntent
    data class PaidAmountChanged(val value: Long?) : StatementRequestIntent
    data class PenaltiesToggled(val enabled: Boolean) : StatementRequestIntent
    data class LatePenaltiesAmountChanged(val value: Long?) : StatementRequestIntent
    data class FilePicked(val fileName: String, val mimeType: String, val bytes: ByteArray) :
        StatementRequestIntent
    data object FileCleared : StatementRequestIntent
    data object SubmitClicked : StatementRequestIntent
    data object LoginClicked : StatementRequestIntent
    data object ResetFormClicked : StatementRequestIntent
    data object WhatsAppClicked : StatementRequestIntent
    data object ListUnitClicked : StatementRequestIntent
    data object DismissError : StatementRequestIntent
}

/**
 * One-off navigation and UI side-effects for the Free Statement Request screen.
 */
sealed interface StatementRequestEffect {
    data object OpenLogin : StatementRequestEffect
    data object ShowSuccess : StatementRequestEffect
    data object ScrollToTop : StatementRequestEffect
    data class OpenWhatsApp(val url: String) : StatementRequestEffect
    data object OpenSellTab : StatementRequestEffect
    data class ShowToast(val messageRes: Int) : StatementRequestEffect
}
