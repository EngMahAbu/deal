package com.korashigroup.deal.core.data.units

import com.korashigroup.deal.core.data.units.UnitsRepository.Companion.MAX_PAGE_SIZE
import com.korashigroup.deal.core.model.Paged
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.model.UnitSort
import com.korashigroup.deal.core.model.UnitsQuery
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.onSuccess
import com.korashigroup.deal.core.network.safeApiCall
import com.korashigroup.deal.core.network.toDomain
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

@Singleton
class UnitsRepositoryImpl @Inject constructor(private val api: UnitsApi, private val json: Json) :
    UnitsRepository {
    private val allUnitsMutex = Mutex()

    @Volatile
    private var allUnits: List<UnitListing>? = null

    override suspend fun getUnits(
        query: UnitsQuery,
        page: Int,
        pageSize: Int
    ): ApiResult<Paged<UnitListing>> = safeApiCall(json) {
        api.getUnitsPage(query, page, pageSize.coerceIn(1, MAX_PAGE_SIZE)).toDomain {
            it.toDomain()
        }
    }

    // Same request the website makes: newest first, the largest page the API allows, until hasNext is false.
    // The mutex lets Home and Search share one download.
    override suspend fun getAllUnits(forceRefresh: Boolean): ApiResult<List<UnitListing>> =
        allUnitsMutex.withLock {
            val cached = allUnits
            if (cached != null && !forceRefresh) return ApiResult.Success(cached)
            safeApiCall(json) {
                buildList {
                    var page = 1
                    do {
                        val response = api.getUnitsPage(
                            UnitsQuery(sort = UnitSort.NEWEST),
                            page,
                            MAX_PAGE_SIZE
                        )
                        response.items.mapTo(this) { it.toDomain() }
                        page++
                    } while (response.hasNext && page <= MAX_PAGES)
                }
            }.onSuccess { allUnits = it }
        }

    override suspend fun getUnit(idOrCode: String): ApiResult<UnitListing> =
        safeApiCall(json) { api.getUnit(idOrCode.trim()).toDomain() }

    override suspend fun getSimilarUnits(id: String, take: Int): ApiResult<List<UnitListing>> =
        safeApiCall(json) { api.getSimilarUnits(id, take).map { it.toDomain() } }

    private companion object {
        /** Guards against a server that never stops reporting hasNext (10,000 units at 100 per page). */
        const val MAX_PAGES = 100
    }
}
