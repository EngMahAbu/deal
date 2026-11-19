package com.korashigroup.deal.feature.swap.data

import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.safeApiCall
import com.korashigroup.deal.core.util.formatNumber
import com.korashigroup.deal.feature.swap.domain.SwapRepository
import com.korashigroup.deal.feature.swap.domain.SwapRequest
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import retrofit2.Retrofit

class SwapRepositoryImpl @Inject constructor(private val api: SwapApi, private val json: Json) :
    SwapRepository {
    override suspend fun requestSwap(request: SwapRequest): ApiResult<Int> =
        safeApiCall(json) { api.requestSwap(request.toDto()).id }
}

// As the website sends it: amounts only when typed, and arrears as an Arabic note for staff.
private fun SwapRequest.toDto(): SwapRequestDto {
    val arrears = if (mine.hasArrears) mine.arrears else 0L
    return SwapRequestDto(
        targetUnitId = targetUnitId,
        name = name,
        phone = phone,
        myPaid = mine.paid.takeIf { it > 0 }?.toDouble(),
        myMonthly = mine.monthly.takeIf { it > 0 }?.toDouble(),
        myContractPrice = mine.price.takeIf { it > 0 }?.toDouble(),
        notes = if (arrears > 0) "متأخرات على وحدته: ${formatNumber(arrears)} ج.م" else null
    )
}

@Module
@InstallIn(SingletonComponent::class)
abstract class SwapModule {
    @Binds
    abstract fun bindSwapRepository(impl: SwapRepositoryImpl): SwapRepository

    companion object {
        @Provides
        @Singleton
        fun provideSwapApi(retrofit: Retrofit): SwapApi = retrofit.create(SwapApi::class.java)
    }
}
