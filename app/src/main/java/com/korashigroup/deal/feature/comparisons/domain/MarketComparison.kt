package com.korashigroup.deal.feature.comparisons.domain

import androidx.annotation.StringRes
import com.korashigroup.deal.R
import com.korashigroup.deal.core.model.DELIVERY_READY_NOW
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.model.cashRequired
import com.korashigroup.deal.core.model.savings

/** Units each ready-made comparison puts side by side (the website's `qt`). */
const val COMPARISON_SIZE = 4

// A comparison needs at least two units; with fewer, the website shows the first units of the list instead.
private const val MIN_UNITS = 2

private const val SPACIOUS_AREA_M2 = 180.0

private val SPACIOUS_TYPES = setOf("تاون هاوس", "توين هاوس", "دوبلكس", "بنتهاوس", "فيلا")

private val READY_SOON = setOf(DELIVERY_READY_NOW, "استلام 2026")

// The website matches its own region names ("قاهرة"/"جيزة"), which every Greater Cairo unit has, so its New Cairo
// and West Cairo sets both end up as "the first four units". These words pick units that are really there.
private val NEW_CAIRO_WORDS =
    listOf("التجمع", "القاهرة الجديدة", "مستقبل", "New Cairo", "Settlement", "Mostakbal")
private val WEST_CAIRO_WORDS = listOf("زايد", "أكتوبر", "Zayed", "October")

/** The six ready-made comparisons, in the website's order (its `g5` / `Q5` page). */
enum class MarketComparison(
    val emoji: String,
    @StringRes val titleRes: Int,
    @StringRes val tagRes: Int,
    @StringRes val subtitleRes: Int
) {
    TopSavings(
        emoji = "🔥",
        titleRes = R.string.comparisons_top_savings,
        tagRes = R.string.comparisons_top_savings_tag,
        subtitleRes = R.string.comparisons_top_savings_subtitle
    ),
    NewCairo(
        emoji = "📍",
        titleRes = R.string.comparisons_new_cairo,
        tagRes = R.string.comparisons_new_cairo_tag,
        subtitleRes = R.string.comparisons_new_cairo_subtitle
    ),
    WestCairo(
        emoji = "🏢",
        titleRes = R.string.comparisons_west_cairo,
        tagRes = R.string.comparisons_west_cairo_tag,
        subtitleRes = R.string.comparisons_west_cairo_subtitle
    ),
    ReadySoon(
        emoji = "⚡",
        titleRes = R.string.comparisons_ready_soon,
        tagRes = R.string.comparisons_ready_soon_tag,
        subtitleRes = R.string.comparisons_ready_soon_subtitle
    ),
    LowCash(
        emoji = "💰",
        titleRes = R.string.comparisons_low_cash,
        tagRes = R.string.comparisons_low_cash_tag,
        subtitleRes = R.string.comparisons_low_cash_subtitle
    ),
    Spacious(
        emoji = "🏡",
        titleRes = R.string.comparisons_spacious,
        tagRes = R.string.comparisons_spacious_tag,
        subtitleRes = R.string.comparisons_spacious_subtitle
    )
}

/** The units [this] comparison shows, picked from the full list with the website's rules. */
fun MarketComparison.pick(units: List<UnitListing>): List<UnitListing> {
    val picked = when (this) {
        MarketComparison.TopSavings -> units.sortedByDescending { it.savings }

        MarketComparison.NewCairo -> units.filter { it.mentionsAny(NEW_CAIRO_WORDS) }

        MarketComparison.WestCairo -> units.filter { it.mentionsAny(WEST_CAIRO_WORDS) }

        MarketComparison.ReadySoon -> units.filter { it.delivery.status.ar in READY_SOON }

        MarketComparison.LowCash -> units.sortedBy { it.cashRequired }

        MarketComparison.Spacious -> units.filter {
            it.type.ar in SPACIOUS_TYPES || it.specs.areaM2 >= SPACIOUS_AREA_M2
        }
    }.take(COMPARISON_SIZE)
    return if (picked.size >= MIN_UNITS) picked else units.take(COMPARISON_SIZE)
}

/**
 * Position of the one unit with the best score, for the "Best" pill. Null with fewer than two units or when the
 * best score is shared, as on the website.
 */
fun bestIndex(scores: List<Long>, higherIsBetter: Boolean): Int? {
    if (scores.size < MIN_UNITS) return null
    val best = if (higherIsBetter) scores.max() else scores.min()
    return if (scores.count { it == best } == 1) scores.indexOf(best) else null
}

private fun UnitListing.mentionsAny(words: List<String>): Boolean {
    val text = listOf(
        place.location.ar,
        place.location.en,
        place.subArea.ar,
        place.subArea.en,
        place.district.ar,
        place.district.en,
        compound.ar,
        compound.en
    ).joinToString(" ")
    return words.any { text.contains(it, ignoreCase = true) }
}
