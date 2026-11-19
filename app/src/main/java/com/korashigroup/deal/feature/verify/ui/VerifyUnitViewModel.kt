package com.korashigroup.deal.feature.verify.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.core.data.verify.VerifyRepository
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.ui.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

private const val VERIFY_CODE_ARG = "code"

private val WHITESPACE = Regex("\\s+")

/** The website's code cleanup: trimmed, upper case, no spaces inside. */
private fun normalizeCode(raw: String): String = raw.trim().uppercase().replace(WHITESPACE, "")

@HiltViewModel
class VerifyUnitViewModel @Inject constructor(
    private val verifyRepository: VerifyRepository,
    savedStateHandle: SavedStateHandle
) : MviViewModel<VerifyUnitState, VerifyUnitIntent, VerifyUnitEffect>(
    VerifyUnitState(
        query = savedStateHandle.get<String>(VERIFY_CODE_ARG)?.let(::normalizeCode).orEmpty()
    )
) {
    init {
        val initialCode = currentState.query
        if (initialCode.isNotBlank()) {
            verify(initialCode)
        }
    }

    override fun onIntent(intent: VerifyUnitIntent) {
        when (intent) {
            is VerifyUnitIntent.QueryChanged -> {
                setState { copy(query = intent.query.trimStart().uppercase()) }
            }

            // Like the website, an empty code does nothing.
            VerifyUnitIntent.VerifyClicked -> {
                val code = normalizeCode(currentState.query)
                if (code.isNotBlank()) verify(code)
            }

            is VerifyUnitIntent.UnitClicked -> {
                sendEffect(VerifyUnitEffect.OpenUnit(intent.unitId))
            }

            VerifyUnitIntent.ContactSupportClicked -> {
                val code = currentState.result?.code ?: normalizeCode(currentState.query)
                sendEffect(VerifyUnitEffect.ReportOnWhatsApp(code))
            }
        }
    }

    private fun verify(code: String) {
        if (currentState.isLoading) return
        setState { copy(isLoading = true, result = null, error = null) }
        viewModelScope.launch {
            when (val res = verifyRepository.verifyUnit(code)) {
                is ApiResult.Success -> {
                    setState { copy(isLoading = false, result = res.data) }
                }

                is ApiResult.Failure -> {
                    setState { copy(isLoading = false, error = res.error) }
                }
            }
        }
    }
}
