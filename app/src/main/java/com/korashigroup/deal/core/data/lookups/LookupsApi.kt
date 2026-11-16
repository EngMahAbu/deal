package com.korashigroup.deal.core.data.lookups

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** Public, read-only reference data (doc 05, "Units, lookups, locations"). */
interface LookupsApi {
    @GET("api/lookups")
    suspend fun getLookups(): LookupsDto

    @GET("api/locations/regions")
    suspend fun getRegions(): List<LocationDto>

    @GET("api/locations/regions/{id}/sub-areas")
    suspend fun getSubAreas(@Path("id") regionId: Int): List<LocationDto>

    @GET("api/locations/sub-areas/{id}/districts")
    suspend fun getDistricts(@Path("id") subAreaId: Int): List<LocationDto>

    @GET("api/developers")
    suspend fun getDevelopers(@Query("q") query: String? = null): List<DeveloperDto>

    @GET("api/developers/{developerId}/compounds")
    suspend fun getDeveloperCompounds(@Path("developerId") developerId: Int): List<CompoundDto>
}
