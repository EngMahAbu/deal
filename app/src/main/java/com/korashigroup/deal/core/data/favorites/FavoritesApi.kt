package com.korashigroup.deal.core.data.favorites

import com.korashigroup.deal.core.data.units.UnitDto
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

/** The signed-in user's saved units (doc 05, favourites). PUT and DELETE are live writes. */
interface FavoritesApi {
    @GET("api/me/favorites")
    suspend fun myFavoriteIds(): List<Int>

    @GET("api/me/favorites/units")
    suspend fun myFavoriteUnits(): List<UnitDto>

    @PUT("api/me/favorites/{unitId}")
    suspend fun addFavorite(@Path("unitId") unitId: Int)

    @DELETE("api/me/favorites/{unitId}")
    suspend fun removeFavorite(@Path("unitId") unitId: Int)
}
