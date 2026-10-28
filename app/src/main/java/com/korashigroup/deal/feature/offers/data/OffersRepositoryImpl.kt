package com.korashigroup.deal.feature.offers.data

import com.korashigroup.deal.core.network.safeApiCall
import com.korashigroup.deal.feature.offers.domain.OfferSummary
import com.korashigroup.deal.feature.offers.domain.OffersRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToLong
import kotlinx.serialization.json.Json
import retrofit2.Retrofit

class OffersRepositoryImpl @Inject constructor(private val api: OffersApi, private val json: Json) :
    OffersRepository {
    override suspend fun getMyOffers() = safeApiCall(json) { api.myOffers().map { it.toDomain() } }

    override suspend fun getReceivedOffers() =
        safeApiCall(json) { api.receivedOffers().map { it.toDomain() } }
}

internal fun OfferThreadDto.toDomain() = OfferSummary(
    id = id,
    unitTitle = unitTitle.orEmpty(),
    unitCode = unitCode.orEmpty(),
    agreedAmount = agreedPrice?.roundToLong(),
    buyerOffer = lastBuyerOffer.roundToLong()
)

@Module
@InstallIn(SingletonComponent::class)
abstract class OffersModule {
    @Binds
    abstract fun bindOffersRepository(impl: OffersRepositoryImpl): OffersRepository

    companion object {
        @Provides
        @Singleton
        fun provideOffersApi(retrofit: Retrofit): OffersApi = retrofit.create(OffersApi::class.java)
    }
}
