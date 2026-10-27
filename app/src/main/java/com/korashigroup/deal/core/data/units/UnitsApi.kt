package com.korashigroup.deal.core.data.units

import com.korashigroup.deal.core.network.PagedDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** Public unit endpoints (doc 05, "Units, lookups, locations"). Null parameters are left out of the URL. */
interface UnitsApi {
    @Suppress("LongParameterList")
    @GET("api/units")
    suspend fun getUnits(
        @Query("Query") query: String? = null,
        @Query("RegionIds") regionIds: List<Int>? = null,
        @Query("SubAreaIds") subAreaIds: List<Int>? = null,
        @Query("DistrictIds") districtIds: List<Int>? = null,
        @Query("Categories") categories: List<String>? = null,
        @Query("Types") types: List<String>? = null,
        @Query("Developers") developers: List<String>? = null,
        @Query("Bedrooms") bedrooms: Int? = null,
        @Query("AreaMin") areaMin: Double? = null,
        @Query("AreaMax") areaMax: Double? = null,
        @Query("PriceMin") priceMin: Long? = null,
        @Query("PriceMax") priceMax: Long? = null,
        @Query("MaxCash") maxCash: Long? = null,
        @Query("Delivery") delivery: List<String>? = null,
        @Query("Finishing") finishing: List<String>? = null,
        @Query("Frequency") frequency: List<String>? = null,
        @Query("Discounted") discounted: Boolean? = null,
        @Query("Negotiable") negotiable: Boolean? = null,
        @Query("Swappable") swappable: Boolean? = null,
        @Query("NoTransferFee") noTransferFee: Boolean? = null,
        @Query("NoPenalties") noPenalties: Boolean? = null,
        @Query("FeaturedOnly") featuredOnly: Boolean? = null,
        @Query("Sort") sort: String? = null,
        @Query("Page") page: Int? = null,
        @Query("PageSize") pageSize: Int? = null
    ): PagedDto<UnitDto>

    @GET("api/units/{idOrCode}")
    suspend fun getUnit(@Path("idOrCode") idOrCode: String): UnitDto

    @GET("api/units/{id}/similar")
    suspend fun getSimilarUnits(@Path("id") id: String, @Query("take") take: Int): List<UnitDto>
}
