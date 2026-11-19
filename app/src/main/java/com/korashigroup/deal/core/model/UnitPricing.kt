package com.korashigroup.deal.core.model

import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.roundToLong

// Figures the website derives from a unit (its JS helpers jt, Ye, va, pi, mt, fi; checked 2026-10-27). They live
// here so every screen shows the same numbers as the website.

/** Buyer's fee on the contract price, from the website's settings. */
const val BUYER_FEE_PERCENT = 1.25

/** Standard deposit percent paid at promise of sale (the website lowered it from 10 on 2026-11-09). */
const val DEPOSIT_PERCENT = 2.5

/** The seller's discount on the paid cash; never negative. */
val UnitListing.sellerDiscount: Long get() = max(0L, terms.discountAmount)

val UnitListing.hasSellerDiscount: Boolean get() = sellerDiscount > 0

/** Cash the buyer pays the owner now: what the owner paid, minus their discount. */
val UnitListing.cashRequired: Long get() = max(0L, price.paidCash - sellerDiscount)

/** The discount as a share of the paid cash, 0 without a discount. */
val UnitListing.discountPercent: Int
    get() = if (hasSellerDiscount && price.paidCash > 0) {
        (sellerDiscount * 100.0 / price.paidCash).roundToInt()
    } else {
        0
    }

val UnitListing.buyerFee: Long
    get() = (price.originalContract * BUYER_FEE_PERCENT / 100).roundToLong()

/** Saving against the developer's price today, after the seller discount and the buyer's fee. */
val UnitListing.savings: Long
    get() = max(0L, price.currentMarket - price.originalContract + sellerDiscount - buyerFee)

/** [savings] as a share of today's developer price, as on the card's "−49%" chip. */
val UnitListing.savingsPercent: Int
    get() = if (price.currentMarket > 0) (savings * 100.0 / price.currentMarket).roundToInt() else 0

/** Months covered by one installment, by the Arabic frequency name; the website assumes quarterly when unknown. */
private val monthsPerInstallment =
    mapOf("شهري" to 1, "ربع سنوي" to 3, "نصف سنوي" to 6, "سنوي" to 12)

val UnitListing.monthlyInstallment: Long
    get() {
        val months = monthsPerInstallment[installments.frequency] ?: 3
        return (installments.value.toDouble() / months).roundToLong()
    }

/**
 * Months of installments left, like the website's `yr`: the remaining count (or remaining / installment) times the
 * months per installment, else the plan's period in months. Zero when unknown.
 */
val UnitListing.remainingInstallmentMonths: Int
    get() {
        val count = installments.remainingCount?.takeIf { it > 0 }
            ?: if (installments.value > 0) {
                (price.remaining.toDouble() / installments.value).roundToInt()
            } else {
                0
            }
        return if (count > 0) {
            count * (monthsPerInstallment[installments.frequency] ?: 3)
        } else {
            (installments.periodYears * 12).roundToInt()
        }
    }

/** The website's "Ready now" delivery status. */
val UnitListing.isReadyNow: Boolean get() = delivery.status.ar == "استلام فوري"
