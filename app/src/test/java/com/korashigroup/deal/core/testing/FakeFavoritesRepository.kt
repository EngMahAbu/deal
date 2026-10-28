package com.korashigroup.deal.core.testing

import com.korashigroup.deal.core.data.favorites.FavoritesRepository
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.network.ApiResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** Saved units kept in memory: toggling flips [savedIds] and never calls the API. */
class FakeFavoritesRepository(saved: List<UnitListing> = emptyList()) : FavoritesRepository {
    private val units = saved.associateBy { it.id }
    override val savedIds = MutableStateFlow(units.keys)

    override suspend fun getSavedUnits(): ApiResult<List<UnitListing>> =
        ApiResult.Success(savedIds.value.mapNotNull { units[it] })

    override suspend fun toggle(unitId: String): ApiResult<Unit> {
        savedIds.update { if (unitId in it) it - unitId else it + unitId }
        return ApiResult.Success(Unit)
    }
}
