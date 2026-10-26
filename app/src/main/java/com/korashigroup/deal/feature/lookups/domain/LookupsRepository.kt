package com.korashigroup.deal.feature.lookups.domain

import com.korashigroup.deal.core.network.ApiResult

/** Read-only reference data. Successful results are cached for the app session. */
interface LookupsRepository {
    suspend fun getLookups(forceRefresh: Boolean = false): ApiResult<Lookups>

    suspend fun getRegions(): ApiResult<List<Region>>

    suspend fun getSubAreas(regionId: Int): ApiResult<List<SubArea>>

    suspend fun getDistricts(subAreaId: Int): ApiResult<List<District>>
}
