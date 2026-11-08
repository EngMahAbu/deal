package com.korashigroup.deal.feature.statement.ui

import android.net.Uri
import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.R
import com.korashigroup.deal.core.data.inquiries.InquiriesRepository
import com.korashigroup.deal.core.data.session.SessionRepository
import com.korashigroup.deal.core.model.StatementAttachment
import com.korashigroup.deal.core.model.StatementInquiry
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.ui.MviViewModel
import com.korashigroup.deal.core.util.MobileNumber
import com.korashigroup.deal.core.util.SupportContacts
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class StatementRequestViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val inquiriesRepository: InquiriesRepository
) : MviViewModel<StatementRequestState, StatementRequestIntent, StatementRequestEffect>(
    StatementRequestState()
) {

    init {
        viewModelScope.launch {
            sessionRepository.currentUser.collect { user ->
                setState {
                    copy(
                        user = user,
                        isSessionChecked = true,
                        name = if (name.isBlank() && user != null) user.fullName else name,
                        phone = if (phone.isBlank() && user != null) user.phone else phone
                    )
                }
            }
        }
    }

    override fun onIntent(intent: StatementRequestIntent) {
        when (intent) {
            is StatementRequestIntent.NameChanged -> {
                setState {
                    copy(
                        name = intent.value,
                        validationErrors = validationErrors - R.string.statement_error_name
                    )
                }
            }

            is StatementRequestIntent.PhoneChanged -> {
                val normalized = MobileNumber.normalize(intent.value)
                setState {
                    copy(
                        phone = normalized,
                        validationErrors = validationErrors - R.string.statement_error_phone
                    )
                }
            }

            is StatementRequestIntent.DeveloperChanged -> {
                setState {
                    copy(
                        developer = intent.value,
                        validationErrors = validationErrors - R.string.statement_error_developer
                    )
                }
            }

            is StatementRequestIntent.CompoundChanged -> {
                setState { copy(compound = intent.value) }
            }

            is StatementRequestIntent.ContractPriceChanged -> {
                setState {
                    copy(
                        contractPrice = intent.value,
                        validationErrors = validationErrors - R.string.statement_error_price -
                            R.string.statement_error_paid_exceeds_price
                    )
                }
            }

            is StatementRequestIntent.PaidAmountChanged -> {
                setState {
                    copy(
                        paidAmount = intent.value,
                        validationErrors = validationErrors - R.string.statement_error_paid -
                            R.string.statement_error_paid_exceeds_price
                    )
                }
            }

            is StatementRequestIntent.PenaltiesToggled -> {
                setState {
                    copy(
                        hasLatePenalties = intent.enabled,
                        latePenaltiesAmount = if (intent.enabled) latePenaltiesAmount else null
                    )
                }
            }

            is StatementRequestIntent.LatePenaltiesAmountChanged -> {
                setState { copy(latePenaltiesAmount = intent.value) }
            }

            is StatementRequestIntent.FilePicked -> {
                val attachment = StatementAttachment(
                    fileName = intent.fileName,
                    mimeType = intent.mimeType,
                    bytes = intent.bytes
                )
                setState {
                    copy(
                        attachedFileName = intent.fileName,
                        attachment = attachment
                    )
                }
            }

            StatementRequestIntent.FileCleared -> {
                setState {
                    copy(
                        attachedFileName = null,
                        attachment = null
                    )
                }
            }

            StatementRequestIntent.LoginClicked -> {
                sendEffect(StatementRequestEffect.OpenLogin)
            }

            StatementRequestIntent.SubmitClicked -> {
                submitForm()
            }

            StatementRequestIntent.ResetFormClicked -> {
                val currentUser = currentState.user
                setState {
                    StatementRequestState(
                        user = currentUser,
                        isSessionChecked = true,
                        name = currentUser?.fullName.orEmpty(),
                        phone = currentUser?.phone.orEmpty()
                    )
                }
            }

            StatementRequestIntent.WhatsAppClicked -> {
                val prefill = "مرحباً، محتاج كشف حساب واستشارة لوحدتي"
                val encoded = Uri.encode(prefill)
                val url = "${SupportContacts.WHATSAPP_URL}?text=$encoded"
                sendEffect(StatementRequestEffect.OpenWhatsApp(url))
            }

            StatementRequestIntent.ListUnitClicked -> {
                sendEffect(StatementRequestEffect.OpenSellTab)
            }

            StatementRequestIntent.DismissError -> {
                setState { copy(submitError = null, validationErrors = emptyList()) }
            }
        }
    }

    private fun submitForm() {
        val state = currentState
        if (state.user == null) {
            sendEffect(StatementRequestEffect.OpenLogin)
            return
        }

        val errors = mutableListOf<Int>()
        if (state.name.trim().length < 2) {
            errors.add(R.string.statement_error_name)
        }
        if (!MobileNumber.isValid(state.phone)) {
            errors.add(R.string.statement_error_phone)
        }
        if (state.developer.trim().isBlank()) {
            errors.add(R.string.statement_error_developer)
        }
        val contract = state.contractPrice
        if (contract == null || contract <= 0L) {
            errors.add(R.string.statement_error_price)
        }
        val paid = state.paidAmount
        if (paid == null || paid <= 0L) {
            errors.add(R.string.statement_error_paid)
        } else if (contract != null && contract > 0L && paid > contract) {
            errors.add(R.string.statement_error_paid_exceeds_price)
        }

        if (errors.isNotEmpty()) {
            setState { copy(validationErrors = errors) }
            sendEffect(StatementRequestEffect.ScrollToTop)
            return
        }

        setState {
            copy(
                isSubmitting = true,
                submitError = null,
                validationErrors = emptyList()
            )
        }

        val inquiry = StatementInquiry(
            name = state.name.trim(),
            phone = state.phone,
            developer = state.developer.trim(),
            compound = state.compound.trim().takeIf { it.isNotBlank() },
            contractPrice = (contract ?: 0L).toDouble(),
            paidAmount = (paid ?: 0L).toDouble(),
            hasLatePenalties = state.hasLatePenalties,
            latePenaltiesAmount = if (state.hasLatePenalties) {
                state.latePenaltiesAmount?.toDouble()
            } else {
                null
            },
            attachment = state.attachment
        )

        viewModelScope.launch {
            when (val result = inquiriesRepository.submitStatementInquiry(inquiry)) {
                is ApiResult.Success -> {
                    setState {
                        copy(
                            isSubmitting = false,
                            submissionSuccess = true
                        )
                    }
                    sendEffect(StatementRequestEffect.ShowSuccess)
                    sendEffect(StatementRequestEffect.ScrollToTop)
                }

                is ApiResult.Failure -> {
                    setState {
                        copy(
                            isSubmitting = false,
                            submitError = result.error
                        )
                    }
                }
            }
        }
    }
}
