package com.korashigroup.deal.feature.sell.ui.request

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.ui.MviViewModel
import com.korashigroup.deal.core.ui.messageRes
import com.korashigroup.deal.feature.sell.domain.SellRequestsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

/** Key of `SellRequestDetailRoute.code` in the saved state: type-safe routes store arguments by property name. */
internal const val SELL_REQUEST_CODE_ARG = "code"

/** One sent sell request, read-only for now: editing its parts comes with their screens. */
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
            SellRequestIntent.BackClicked -> sendEffect(SellRequestEffect.Close)
        }
    }

    private fun load() {
        setState { copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val result = repository.getRequest(code)) {
                is ApiResult.Success -> setState { copy(loading = false, request = result.data) }

                is ApiResult.Failure -> setState {
                    copy(loading = false, error = result.error.messageRes())
                }
            }
        }
    }
}
