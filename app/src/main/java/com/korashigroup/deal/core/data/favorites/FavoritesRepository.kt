package com.korashigroup.deal.core.data.favorites

import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.network.ApiResult
import kotlinx.coroutines.flow.Flow

/** Saved units, shared by every screen that shows a heart. Signed out there are none (offline saving comes later). */
interface FavoritesRepository {
    /**
     * Ids of the signed-in user's saved units; empty when signed out. Each new collector reloads them from the
     * server, so a screen that opens shows hearts saved on other devices.
     */
    val savedIds: Flow<Set<String>>

    suspend fun getSavedUnits(): ApiResult<List<UnitListing>>

    /**
     * Saves [unitId] if it isn't saved, unsaves it if it is: a live write. [savedIds] changes at once and goes back
     * if the server refuses. Fails with `Unauthorized` when signed out, so the screen can open Login.
     */
    suspend fun toggle(unitId: String): ApiResult<Unit>
}
