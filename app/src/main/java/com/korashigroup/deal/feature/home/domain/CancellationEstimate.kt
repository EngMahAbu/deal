package com.korashigroup.deal.feature.home.domain

import kotlin.math.roundToLong

// The website's seller calculator (its `vw`, checked 2026-10-27): the developer keeps 10–15% of the whole contract
// on cancellation, capped at what was paid, and refunds the rest in instalments.
private const val CANCEL_LOSS_LOW = 0.10
private const val CANCEL_LOSS_HIGH = 0.15
private const val PERCENT = 100

/** What cancelling with the developer costs, compared with selling through DEAL for everything paid. */
data class CancellationEstimate(val contract: Long, val paid: Long) {
    val lossLow: Long = (contract * CANCEL_LOSS_LOW).roundToLong().coerceAtMost(paid)
    val lossHigh: Long = (contract * CANCEL_LOSS_HIGH).roundToLong().coerceAtMost(paid)

    /** "If you cancel": the refund range, lowest first. */
    val refundLow: Long get() = paid - lossHigh
    val refundHigh: Long get() = paid - lossLow

    /** The losses as a share of what was paid, rounded as the website does. */
    val lossPercentLow: Int get() = percentOfPaid(lossLow)
    val lossPercentHigh: Int get() = percentOfPaid(lossHigh)

    private fun percentOfPaid(amount: Long): Int =
        if (paid == 0L) 0 else (amount * PERCENT.toDouble() / paid).roundToLong().toInt()

    companion object {
        // The website's slider ranges, steps and starting values.
        val ContractRange = 1_000_000L..400_000_000L
        const val CONTRACT_STEP = 100_000L
        const val PAID_MIN = 100_000L
        const val PAID_STEP = 50_000L
        val Default = CancellationEstimate(contract = 6_000_000, paid = 1_500_000)
    }
}
