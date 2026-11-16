package com.korashigroup.deal.feature.profile.data

import com.korashigroup.deal.core.model.SellRequestStage
import com.korashigroup.deal.core.network.safeApiCall
import com.korashigroup.deal.feature.profile.domain.AccountRepository
import com.korashigroup.deal.feature.profile.domain.AccountSummary
import com.korashigroup.deal.feature.profile.domain.TrackedSellRequest
import com.korashigroup.deal.feature.sell.data.SellApi
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.json.Json
import retrofit2.Retrofit

class AccountRepositoryImpl @Inject constructor(
    private val api: AccountApi,
    private val sellApi: SellApi,
    private val json: Json
) : AccountRepository {
    // Both lists load in parallel; any failure fails the whole summary so the tiles never show half the data.
    override suspend fun getSummary() = safeApiCall(json) {
        coroutineScope {
            val requests = async { api.mySellRequests() }
            val saved = async { api.myFavoriteIds() }
            AccountSummary(
                sellRequests = requests.await().map { it.toDomain() },
                savedCount = saved.await().size
            )
        }
    }

    override suspend fun trackRequest(code: String) = safeApiCall(json) {
        val dto = sellApi.track(code)
        TrackedSellRequest(
            code = dto.code ?: code,
            stage = parseStage(dto.stage),
            compound = dto.compound.orEmpty(),
            developer = dto.developer.orEmpty(),
            updatedAt = dto.updatedAt ?: dto.createdAt
        )
    }

    private fun parseStage(raw: String?): SellRequestStage = when (raw?.trim()?.lowercase()) {
        "closed" -> SellRequestStage.Closed
        "reviewing", "in_review", "inreview" -> SellRequestStage.Reviewing
        "listed" -> SellRequestStage.Listed
        "matched", "buyer_found", "buyerfound" -> SellRequestStage.Matched
        "transferred", "paid_out", "paidout" -> SellRequestStage.Transferred
        else -> SellRequestStage.Received
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class AccountModule {
    @Binds
    abstract fun bindAccountRepository(impl: AccountRepositoryImpl): AccountRepository

    companion object {
        @Provides
        @Singleton
        fun provideAccountApi(retrofit: Retrofit): AccountApi =
            retrofit.create(AccountApi::class.java)
    }
}
