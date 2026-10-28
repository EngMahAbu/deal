package com.korashigroup.deal.feature.favorites.data

import com.korashigroup.deal.core.data.units.toDomain
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.core.network.safeApiCall
import com.korashigroup.deal.feature.favorites.domain.FavoritesRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import retrofit2.Retrofit

class FavoritesRepositoryImpl @Inject constructor(
    private val api: FavoritesApi,
    private val json: Json
) : FavoritesRepository {
    override suspend fun getSavedUnits() = safeApiCall(json) {
        api.myFavoriteUnits().map { it.toDomain() }
    }

    // Unit ids are strings in the domain model but integers on this endpoint.
    override suspend fun unsave(unitId: String): ApiResult<Unit> {
        val id = unitId.toIntOrNull() ?: return ApiResult.Failure(DataError.NotFound())
        return safeApiCall(json) { api.removeFavorite(id) }
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class FavoritesModule {
    @Binds
    abstract fun bindFavoritesRepository(impl: FavoritesRepositoryImpl): FavoritesRepository

    companion object {
        @Provides
        @Singleton
        fun provideFavoritesApi(retrofit: Retrofit): FavoritesApi =
            retrofit.create(FavoritesApi::class.java)
    }
}
