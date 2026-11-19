package com.korashigroup.deal.feature.verify.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.R
import com.korashigroup.deal.core.data.verify.VerifyRepository
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.ui.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

private const val VERIFY_CODE_ARG = "code"

@HiltViewModel
class VerifyUnitViewModel @Inject constructor(
    private val verifyRepository: VerifyRepository,
    savedStateHandle: SavedStateHandle
) : MviViewModel<VerifyUnitState, VerifyUnitIntent, VerifyUnitEffect>(
    VerifyUnitState(
        query = savedStateHandle.get<String>(VERIFY_CODE_ARG)?.trim()?.uppercase().orEmpty()
    )
) {
    init {
        val initialCode = savedStateHandle.get<String>(VERIFY_CODE_ARG)?.trim()?.uppercase()
        if (!initialCode.isNullOrBlank()) {
            verify(initialCode)
        }
    }

    override fun onIntent(intent: VerifyUnitIntent) {
        when (intent) {
            is VerifyUnitIntent.QueryChanged -> {
                val cleaned = intent.query.trimStart().uppercase()
                setState {
                    copy(
                        query = cleaned,
                        emptyQueryError = false,
                        error = null
                    )
                }
            }

            VerifyUnitIntent.VerifyClicked -> {
                val code = currentState.query.trim()
                if (code.isBlank()) {
                    setState { copy(emptyQueryError = true) }
                    sendEffect(VerifyUnitEffect.ShowToast(R.string.verify_unit_error_empty_code))
                } else {
                    verify(code)
                }
            }

            VerifyUnitIntent.ClearClicked -> {
                setState {
                    copy(
                        query = "",
                        result = null,
                        error = null,
                        emptyQueryError = false
                    )
                }
            }

            is VerifyUnitIntent.UnitClicked -> {
                sendEffect(VerifyUnitEffect.OpenUnit(intent.unitId))
            }

            VerifyUnitIntent.ContactSupportClicked -> {
                val code = currentState.result?.code ?: currentState.query.trim()
                sendEffect(VerifyUnitEffect.ReportOnWhatsApp(code))
            }

            VerifyUnitIntent.Retry -> {
                val code = currentState.query.trim()
                if (code.isNotBlank()) {
                    verify(code)
                }
            }
        }
    }

    private fun verify(code: String) {
        if (currentState.isLoading) return
        setState { copy(isLoading = true, error = null, emptyQueryError = false) }
        viewModelScope.launch {
            when (val res = verifyRepository.verifyUnit(code)) {
                is ApiResult.Success -> {
                    setState {
                        copy(
                            isLoading = false,
                            result = res.data,
                            error = null
                        )
                    }
                }

                is ApiResult.Failure -> {
                    setState {
                        copy(
                            isLoading = false,
                            error = res.error
                        )
                    }
                }
            }
        }
    }
}
