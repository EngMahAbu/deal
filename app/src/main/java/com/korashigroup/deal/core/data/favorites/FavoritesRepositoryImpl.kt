package com.korashigroup.deal.core.data.favorites

import com.korashigroup.deal.core.data.session.SessionRepository
import com.korashigroup.deal.core.data.units.toDomain
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.core.network.onFailure
import com.korashigroup.deal.core.network.onSuccess
import com.korashigroup.deal.core.network.safeApiCall
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.serialization.json.Json

@Singleton
class FavoritesRepositoryImpl @Inject constructor(
    private val api: FavoritesApi,
    private val sessionRepository: SessionRepository,
    private val json: Json
) : FavoritesRepository {
    private val ids = MutableStateFlow<Set<String>>(emptySet())

    // Follows the session: signing out empties the hearts, signing in (or a new screen) loads them.
    @OptIn(ExperimentalCoroutinesApi::class)
    override val savedIds: Flow<Set<String>> = sessionRepository.currentUser
        .map { it?.id }
        .distinctUntilChanged()
        .flatMapLatest { userId ->
            if (userId == null) {
                ids.value = emptySet()
                flowOf(emptySet())
            } else {
                flow {
                    safeApiCall(json) { api.myFavoriteIds() }
                        .onSuccess { list -> ids.value = list.mapTo(HashSet()) { it.toString() } }
                    emitAll(ids)
                }
            }
        }

    override suspend fun getSavedUnits() = safeApiCall(json) {
        api.myFavoriteUnits().map { it.toDomain() }
    }.onSuccess { units -> ids.value = units.mapTo(HashSet()) { it.id } }

    override suspend fun toggle(unitId: String): ApiResult<Unit> {
        if (sessionRepository.currentUser.first() ==
            null
        ) {
            return ApiResult.Failure(DataError.Unauthorized)
        }
        // Unit ids are strings in the domain model but integers on these endpoints.
        val id = unitId.toIntOrNull() ?: return ApiResult.Failure(DataError.NotFound())
        val save = unitId !in ids.value
        ids.update { if (save) it + unitId else it - unitId }
        return safeApiCall(json) {
            if (save) api.addFavorite(id) else api.removeFavorite(id)
        }.onFailure { ids.update { if (save) it - unitId else it + unitId } }
    }
}
