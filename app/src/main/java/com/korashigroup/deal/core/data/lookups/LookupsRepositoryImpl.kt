package com.korashigroup.deal.core.data.lookups

import com.korashigroup.deal.core.model.Compound
import com.korashigroup.deal.core.model.Developer
import com.korashigroup.deal.core.model.District
import com.korashigroup.deal.core.model.Lookups
import com.korashigroup.deal.core.model.Region
import com.korashigroup.deal.core.model.SubArea
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.onSuccess
import com.korashigroup.deal.core.network.safeApiCall
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

/**
 * Reference data changes rarely, so successful responses are kept in memory for the session. Failures are not
 * cached; the next call tries the network again.
 */
@Singleton
class LookupsRepositoryImpl @Inject constructor(
    private val api: LookupsApi,
    private val json: Json
) : LookupsRepository {
    private val lookupsMutex = Mutex()

    @Volatile
    private var lookups: Lookups? = null

    @Volatile
    private var regions: List<Region>? = null
    private val subAreas = ConcurrentHashMap<Int, List<SubArea>>()
    private val districts = ConcurrentHashMap<Int, List<District>>()

    private val developersMutex = Mutex()

    @Volatile
    private var developers: List<Developer>? = null
    private val developerCompounds = ConcurrentHashMap<Int, List<Compound>>()

    // The mutex makes screens that open together share one request instead of each fetching the same data.
    override suspend fun getLookups(forceRefresh: Boolean): ApiResult<Lookups> =
        lookupsMutex.withLock {
            val cached = lookups
            if (cached != null && !forceRefresh) return ApiResult.Success(cached)
            safeApiCall(json) { api.getLookups().toDomain() }.onSuccess { lookups = it }
        }

    override suspend fun getRegions(): ApiResult<List<Region>> {
        regions?.let { return ApiResult.Success(it) }
        return safeApiCall(json) {
            api.getRegions().map { it.toRegion() }
        }.onSuccess { regions = it }
    }

    override suspend fun getSubAreas(regionId: Int): ApiResult<List<SubArea>> {
        subAreas[regionId]?.let { return ApiResult.Success(it) }
        return safeApiCall(json) { api.getSubAreas(regionId).map { it.toSubArea() } }
            .onSuccess { subAreas[regionId] = it }
    }

    override suspend fun getDistricts(subAreaId: Int): ApiResult<List<District>> {
        districts[subAreaId]?.let { return ApiResult.Success(it) }
        return safeApiCall(json) { api.getDistricts(subAreaId).map { it.toDistrict() } }
            .onSuccess { districts[subAreaId] = it }
    }

    override suspend fun getDevelopers(query: String?): ApiResult<List<Developer>> {
        if (query.isNullOrBlank()) {
            developersMutex.withLock {
                val cached = developers
                if (cached != null) return ApiResult.Success(cached)
                return safeApiCall(json) { api.getDevelopers().map { it.toDomain() } }
                    .onSuccess { developers = it }
            }
        }
        return safeApiCall(json) { api.getDevelopers(query).map { it.toDomain() } }
    }

    override suspend fun getDeveloperCompounds(developerId: Int): ApiResult<List<Compound>> {
        developerCompounds[developerId]?.let { return ApiResult.Success(it) }
        return safeApiCall(json) { api.getDeveloperCompounds(developerId).map { it.toDomain() } }
            .onSuccess { developerCompounds[developerId] = it }
    }
}
