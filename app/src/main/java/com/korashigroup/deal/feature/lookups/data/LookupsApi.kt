package com.korashigroup.deal.feature.lookups.data

import retrofit2.http.GET
import retrofit2.http.Path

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
}
