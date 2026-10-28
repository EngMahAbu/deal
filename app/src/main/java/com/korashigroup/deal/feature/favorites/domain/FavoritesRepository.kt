package com.korashigroup.deal.feature.favorites.domain

import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.network.ApiResult

interface FavoritesRepository {
    suspend fun getSavedUnits(): ApiResult<List<UnitListing>>

    /** A live write: the unit leaves the user's saved list on every device. */
    suspend fun unsave(unitId: String): ApiResult<Unit>
}
