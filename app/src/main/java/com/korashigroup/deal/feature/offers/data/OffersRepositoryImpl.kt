package com.korashigroup.deal.feature.offers.data

import com.korashigroup.deal.BuildConfig
import com.korashigroup.deal.core.network.safeApiCall
import com.korashigroup.deal.core.util.parseServerInstant
import com.korashigroup.deal.feature.offers.domain.OfferAction
import com.korashigroup.deal.feature.offers.domain.OfferActor
import com.korashigroup.deal.feature.offers.domain.OfferMove
import com.korashigroup.deal.feature.offers.domain.OfferMoveType
import com.korashigroup.deal.feature.offers.domain.OfferStatus
import com.korashigroup.deal.feature.offers.domain.OfferThread
import com.korashigroup.deal.feature.offers.domain.OffersRepository
import com.korashigroup.deal.feature.offers.domain.UnitOffer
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

    override suspend fun act(thread: OfferThread, action: OfferAction, amount: Long?) =
        safeApiCall(json) {
            val dto = if (amount == null) {
                api.act(thread.id, action.wire)
            } else {
                api.actWithAmount(
                    thread.id,
                    action.wire,
                    OfferAmountRequest(amount.toDouble(), thread.cashPlan)
                )
            }
            dto.toDomain()
        }

    override suspend fun getUnitOffer(unitId: String) =
        safeApiCall(json) { api.unitOffer(unitId).toDomain() }

    override suspend fun makeOffer(unitId: Int, amount: Long) = safeApiCall(json) {
        api.createOffer(CreateOfferRequest(unitId, amount.toDouble(), CASH_PLAN_FULL)).toDomain()
    }
}

// The website always offers "full" (OfferCashPlan 1); it never asks for a plan.
private const val CASH_PLAN_FULL = 1

internal fun UnitOfferStateDto.toDomain() = UnitOffer(
    negotiable = negotiable,
    isOwner = isOwner,
    canOffer = canOffer,
    reason = reason?.takeIf { it.isNotBlank() },
    askingPrice = askingPrice.roundToLong(),
    floorPrice = floorPrice.roundToLong(),
    maxOffer = maxOffer.roundToLong(),
    step = step.roundToLong(),
    buyerFeePercent = buyerFeePercent,
    openThreadsOnUnit = openThreadsOnUnit,
    thread = thread?.toDomain()
)

internal fun OfferThreadDto.toDomain() = OfferThread(
    id = id,
    unitId = unitId,
    unitCode = unitCode.orEmpty(),
    unitTitle = unitTitle.orEmpty(),
    unitImage = unitImage?.takeIf { it.isNotBlank() }?.let(::absoluteUrl),
    isBuyer = role == "buyer",
    buyerLabel = buyerLabel.orEmpty(),
    status = OfferStatus.from(status),
    askingPrice = askingPrice.roundToLong(),
    lastBuyerOffer = lastBuyerOffer.roundToLong(),
    lastSellerCounter = lastSellerCounter?.roundToLong(),
    agreedPrice = agreedPrice?.roundToLong(),
    buyerFee = buyerFee.roundToLong(),
    buyerMovesLeft = buyerMovesLeft,
    sellerMovesLeft = sellerMovesLeft,
    deadlineAt = parseServerInstant(deadlineAt),
    closeReason = closeReason?.takeIf { it.isNotBlank() },
    actions = actions.orEmpty().mapNotNull(OfferAction::from).toSet(),
    nextMin = nextMin?.roundToLong(),
    nextMax = nextMax?.roundToLong(),
    cashPlan = cashPlan,
    moves = moves.orEmpty().map {
        OfferMove(
            type = OfferMoveType.from(it.type),
            actor = OfferActor.from(it.actor),
            amount = it.amount?.roundToLong(),
            note = it.note?.takeIf { note -> note.isNotBlank() },
            at = parseServerInstant(it.at)
        )
    },
    updatedAt = parseServerInstant(updatedAt) ?: parseServerInstant(createdAt)
)

// Unit images come as site paths ("/uploads/…"), as the website loads them from its own host.
private fun absoluteUrl(path: String): String =
    if (path.startsWith("/")) BuildConfig.API_BASE_URL.trimEnd('/') + path else path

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
