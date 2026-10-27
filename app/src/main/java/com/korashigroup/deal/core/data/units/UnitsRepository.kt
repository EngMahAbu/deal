package com.korashigroup.deal.core.data.units

import com.korashigroup.deal.core.model.Paged
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.model.UnitsQuery
import com.korashigroup.deal.core.network.ApiResult

/** Read-only access to published units. */
interface UnitsRepository {
    /** One page of server-filtered units. The API caps [pageSize] at [MAX_PAGE_SIZE]. */
    suspend fun getUnits(
        query: UnitsQuery = UnitsQuery(),
        page: Int = 1,
        pageSize: Int = DEFAULT_PAGE_SIZE
    ): ApiResult<Paged<UnitListing>>

    /**
     * Every published unit, newest first, cached for the session. The website filters and sorts this full list
     * on the client, so screens that must match it use this instead of [getUnits].
     */
    suspend fun getAllUnits(forceRefresh: Boolean = false): ApiResult<List<UnitListing>>

    /** By numeric id or public code (e.g. "WHD-10001"). */
    suspend fun getUnit(idOrCode: String): ApiResult<UnitListing>

    suspend fun getSimilarUnits(
        id: String,
        take: Int = DEFAULT_SIMILAR_COUNT
    ): ApiResult<List<UnitListing>>

    companion object {
        const val DEFAULT_PAGE_SIZE = 25
        const val MAX_PAGE_SIZE = 100
        const val DEFAULT_SIMILAR_COUNT = 4
    }
}
