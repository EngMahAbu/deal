package com.korashigroup.deal.feature.favorites.data

import com.korashigroup.deal.core.data.units.UnitDto
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Path

/** The signed-in user's saved units (doc 05, favourites). */
interface FavoritesApi {
    @GET("api/me/favorites/units")
    suspend fun myFavoriteUnits(): List<UnitDto>

    @DELETE("api/me/favorites/{unitId}")
    suspend fun removeFavorite(@Path("unitId") unitId: Int)
}
