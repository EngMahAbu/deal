package com.korashigroup.deal.core.data.units

import com.korashigroup.deal.core.model.BuySearch
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate

/**
 * Hands a search from another screen to the Buy tab. Buy is a bottom-bar tab, so its route takes no arguments;
 * the caller leaves the search here, switches to Buy, and Buy takes it once.
 */
@Singleton
class BuySearchRequests @Inject constructor() {
    private val _pending = MutableStateFlow<BuySearch?>(null)
    val pending: StateFlow<BuySearch?> = _pending.asStateFlow()

    fun request(search: BuySearch) {
        _pending.value = search
    }

    /** Returns the pending search and clears it, so it is applied only once. */
    fun consume(): BuySearch? = _pending.getAndUpdate { null }
}
