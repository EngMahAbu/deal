package com.korashigroup.deal.feature.sell.domain

import com.korashigroup.deal.core.model.CancellationEstimate

/**
 * "What you'll get back", by the website's rules (its `Km`): what was paid, less the seller's discount and the
 * arrears, never below zero; and next to it, what cancelling with the developer could cost instead.
 */
data class SellPayout(
    val net: Long,
    val discount: Long,
    val fines: Long,
    val cancellation: CancellationEstimate
) {
    companion object {
        /** null until there is a contract price and an amount paid that does not exceed it, as on the website. */
        fun of(contract: Long?, paid: Long?, discount: Long?, fines: Long?): SellPayout? {
            if (contract == null || paid == null || paid <= 0 || paid > contract) return null
            val discountTaken = discount ?: 0
            val finesTaken = fines ?: 0
            return SellPayout(
                net = (paid - discountTaken - finesTaken).coerceAtLeast(0),
                discount = discountTaken,
                fines = finesTaken,
                cancellation = CancellationEstimate(contract = contract, paid = paid)
            )
        }
    }
}
