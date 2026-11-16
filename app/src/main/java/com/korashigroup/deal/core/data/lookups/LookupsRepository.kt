package com.korashigroup.deal.core.data.lookups

import com.korashigroup.deal.core.model.Compound
import com.korashigroup.deal.core.model.Developer
import com.korashigroup.deal.core.model.District
import com.korashigroup.deal.core.model.Lookups
import com.korashigroup.deal.core.model.Region
import com.korashigroup.deal.core.model.SubArea
import com.korashigroup.deal.core.network.ApiResult

/** Read-only reference data. Successful results are cached for the app session. */
interface LookupsRepository {
    suspend fun getLookups(forceRefresh: Boolean = false): ApiResult<Lookups>

    suspend fun getRegions(): ApiResult<List<Region>>

    suspend fun getSubAreas(regionId: Int): ApiResult<List<SubArea>>

    suspend fun getDistricts(subAreaId: Int): ApiResult<List<District>>

    suspend fun getDevelopers(query: String? = null): ApiResult<List<Developer>>

    suspend fun getDeveloperCompounds(developerId: Int): ApiResult<List<Compound>>
}
