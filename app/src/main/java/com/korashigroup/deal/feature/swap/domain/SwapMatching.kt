package com.korashigroup.deal.feature.swap.domain

import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.model.buyerFee
import com.korashigroup.deal.core.model.cashRequired
import com.korashigroup.deal.core.model.monthlyInstallment
import kotlin.math.abs
import kotlin.math.max

// The website's swap page (its JS `$w`, checked 2026-10-28): it filters and sorts the swappable units on the client
// from what the user says about their own unit. 0 means "not entered", as on the website.

/** The user's own unit, as typed in "Your unit". */
data class MyUnit(
    val paid: Long = 0,
    val monthly: Long = 0,
    val price: Long = 0,
    val hasArrears: Boolean = false,
    val arrears: Long = 0
) {
    /** Arrears are settled from the user's unit's money on transfer day, so they lower what the user brings. */
    val netPaid: Long get() = max(0L, paid - if (hasArrears) arrears else 0L)
}

/** "Any home" (residential types only, the website's default), "Any type", or one type by its Arabic name. */
sealed interface SwapTypeFilter {
    data object AnyHome : SwapTypeFilter

    data object AnyType : SwapTypeFilter

    data class Type(val ar: String) : SwapTypeFilter
}

/** "What do you want instead?". */
data class SwapWish(
    val lowerMonthly: Boolean = true,
    val regionId: Int? = null,
    val type: SwapTypeFilter = SwapTypeFilter.AnyHome
)

/**
 * A swappable unit with what swapping into it means for the user: [difference] is positive when the user pays it,
 * negative when the user gets it, and null until "Paid so far" is in; [monthlyChange] is null until the monthly is in.
 */
data class SwapMatch(val unit: UnitListing, val difference: Long?, val monthlyChange: Long?)

/** What the user pays (positive) or gets (negative): the unit's cash now plus its buyer's fee, less what they bring. */
fun UnitListing.swapDifference(mine: MyUnit): Long = cashRequired + buyerFee - mine.netPaid

/** The website's "lower monthly" filter is active only once the user's monthly is in. */
fun SwapWish.filtersByMonthly(mine: MyUnit): Boolean = lowerMonthly && mine.monthly > 0

/**
 * Units whose owners want to swap that fit [wish]: with "lower monthly" on, sorted from the lowest monthly;
 * otherwise, once "Paid so far" is in, the smallest difference first; otherwise in the API's order.
 *
 * @param residentialTypes Arabic names of the residential types (lookups), for "Any home".
 */
fun swapMatches(
    units: List<UnitListing>,
    mine: MyUnit,
    wish: SwapWish,
    residentialTypes: Set<String>
): List<SwapMatch> {
    val byMonthly = wish.filtersByMonthly(mine)
    val found = units
        .filter { it.terms.eligibleForSwap }
        .filter { wish.regionId == null || it.place.regionId == wish.regionId }
        .filter { it.matchesType(wish.type, residentialTypes) }
        .filter { !byMonthly || it.monthlyInstallment < mine.monthly }
    val sorted = when {
        byMonthly -> found.sortedBy { it.monthlyInstallment }
        mine.paid > 0 -> found.sortedBy { abs(it.swapDifference(mine)) }
        else -> found
    }
    return sorted.map { unit ->
        SwapMatch(
            unit = unit,
            difference = if (mine.paid > 0) unit.swapDifference(mine) else null,
            monthlyChange = if (mine.monthly > 0) unit.monthlyInstallment - mine.monthly else null
        )
    }
}

// A unit without a type counts as residential, as on the website.
private fun UnitListing.matchesType(
    filter: SwapTypeFilter,
    residentialTypes: Set<String>
): Boolean = when (filter) {
    SwapTypeFilter.AnyHome -> category == "سكني" || type.ar.isBlank() || type.ar in residentialTypes
    SwapTypeFilter.AnyType -> true
    is SwapTypeFilter.Type -> type.ar == filter.ar
}
