package com.korashigroup.deal.feature.offers.domain

import com.korashigroup.deal.core.network.ApiResult
import java.time.Instant

/** Swagger's `OfferThreadStatus`; names from the website's bundle (2026-10-29). */
enum class OfferStatus(val code: Int) {
    AWAITING_SELLER(1),
    AWAITING_BUYER(2),
    AGREED(3),
    REJECTED(4),
    WITHDRAWN(5),
    EXPIRED(6),
    UNKNOWN(-1);

    companion object {
        fun from(code: Int) = entries.firstOrNull { it.code == code } ?: UNKNOWN
    }
}

/** Swagger's `OfferMoveType`, named from the website. */
enum class OfferMoveType(val code: Int) {
    OFFER(1),
    COUNTER(2),
    ACCEPT(3),
    REJECT(4),
    WITHDRAW(5),
    EXPIRE(6),
    UNKNOWN(-1);

    companion object {
        fun from(code: Int) = entries.firstOrNull { it.code == code } ?: UNKNOWN
    }
}

/** Swagger's `OfferActor`. The website names 1, 3 and 4; 2 is the seller by elimination. */
enum class OfferActor(val code: Int) {
    BUYER(1),
    SELLER(2),
    SYSTEM(3),
    STAFF(4),
    UNKNOWN(-1);

    companion object {
        fun from(code: Int) = entries.firstOrNull { it.code == code } ?: UNKNOWN
    }
}

/** What the server allows the user to do next (`actions`); the client never decides this itself. */
enum class OfferAction(val wire: String) {
    ACCEPT("accept"),
    COUNTER("counter"),
    RAISE("raise"),
    REJECT("reject"),
    WITHDRAW("withdraw");

    companion object {
        fun from(wire: String) = entries.firstOrNull { it.wire == wire }
    }
}

data class OfferMove(
    val type: OfferMoveType,
    val actor: OfferActor,
    val amount: Long?,
    val note: String?,
    val at: Instant?
)

/** One negotiation, as the Offers lists and its thread show it. */
data class OfferThread(
    val id: Int,
    val unitId: Int,
    val unitCode: String,
    val unitTitle: String,
    val unitImage: String?,
    /** The user is the buyer here; otherwise they own the unit. */
    val isBuyer: Boolean,
    /** "مشتري 1": how the seller sees this buyer. */
    val buyerLabel: String,
    val status: OfferStatus,
    val askingPrice: Long,
    val lastBuyerOffer: Long,
    val lastSellerCounter: Long?,
    val agreedPrice: Long?,
    val buyerFee: Long,
    val buyerMovesLeft: Int,
    val sellerMovesLeft: Int,
    val deadlineAt: Instant?,
    val closeReason: String?,
    val actions: Set<OfferAction>,
    val nextMin: Long?,
    val nextMax: Long?,
    /** Swagger's `OfferCashPlan` code, sent back unchanged with a raise or counter. */
    val cashPlan: Int,
    val moves: List<OfferMove>,
    val updatedAt: Instant?
) {
    val isOpen: Boolean get() = status == OfferStatus.AWAITING_SELLER ||
        status == OfferStatus.AWAITING_BUYER

    /** Waiting on the user, the website's `or`. */
    val isYourTurn: Boolean
        get() = if (isBuyer) {
            status == OfferStatus.AWAITING_BUYER
        } else {
            status ==
                OfferStatus.AWAITING_SELLER
        }

    /** The price the card shows: agreed, else the seller's counter while the buyer must answer, else the buyer's offer. */
    val shownPrice: Long
        get() = agreedPrice
            ?: lastSellerCounter?.takeIf { status == OfferStatus.AWAITING_BUYER }
            ?: lastBuyerOffer

    /** Counter (seller) or raise (buyer): the one move that needs an amount. */
    val amountAction: OfferAction?
        get() = when {
            OfferAction.COUNTER in actions -> OfferAction.COUNTER
            OfferAction.RAISE in actions -> OfferAction.RAISE
            else -> null
        }

    /** The amounts the price slider offers for [amountAction], inside the server's `nextMin`..`nextMax`. */
    val nextAmounts: List<Long>
        get() {
            val min = nextMin ?: return emptyList()
            val max = nextMax ?: return emptyList()
            return offerPriceSteps(min, max, NEXT_STEP)
        }

    /** The slider's starting amount: a seller starts at their highest, a buyer at their lowest. */
    val defaultNextAmount: Long?
        get() = if (amountAction ==
            OfferAction.COUNTER
        ) {
            nextAmounts.lastOrNull()
        } else {
            nextAmounts.firstOrNull()
        }

    private companion object {
        // The website's slider step for raises and counters (its `Qw`).
        const val NEXT_STEP = 10_000L
    }
}

private const val MAX_STEPS = 200
private const val SMALLEST_STEP = 100L
private const val STEP_FALLBACK_DIVISOR = 10L

/**
 * The website's `Wg`: round amounts between [min] and [max] on a grid of [step], falling back to a finer grid when
 * the range is narrower than one step, and thinned to about 200 so the slider stays usable.
 */
fun offerPriceSteps(min: Long, max: Long, step: Long): List<Long> {
    if (max < min) return emptyList()
    for (grid in listOf(step, step / STEP_FALLBACK_DIVISOR, SMALLEST_STEP)) {
        if (grid <= 0) continue
        val first = (min + grid - 1) / grid * grid
        val values = (first..max step grid).toList()
        if (values.isNotEmpty()) {
            val every = (values.size + MAX_STEPS - 1) / MAX_STEPS
            return if (every > 1) values.filterIndexed { i, _ -> i % every == 0 } else values
        }
    }
    return listOf(min)
}

interface OffersRepository {
    /** Offers the user made on other people's units. */
    suspend fun getMyOffers(): ApiResult<List<OfferThread>>

    /** Offers other people made on the user's units. */
    suspend fun getReceivedOffers(): ApiResult<List<OfferThread>>

    /** One move on a thread; [amount] only for raise and counter. Returns the thread after the move. */
    suspend fun act(
        thread: OfferThread,
        action: OfferAction,
        amount: Long? = null
    ): ApiResult<OfferThread>

    /** Whether the user can offer on a unit, and their open offer on it. Works signed out too. */
    suspend fun getUnitOffer(unitId: String): ApiResult<UnitOffer>

    /** A first offer on a unit, paid in full like the website. Returns the new thread. */
    suspend fun makeOffer(unitId: Int, amount: Long): ApiResult<OfferThread>
}
