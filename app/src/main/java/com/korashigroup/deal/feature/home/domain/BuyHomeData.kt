package com.korashigroup.deal.feature.home.domain

import com.korashigroup.deal.core.model.Budget
import com.korashigroup.deal.core.model.Category
import com.korashigroup.deal.core.model.LocalizedText
import com.korashigroup.deal.core.model.Region
import com.korashigroup.deal.core.model.SubArea
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.model.cashRequired
import com.korashigroup.deal.core.model.fitsBudget
import com.korashigroup.deal.core.model.hasSellerDiscount
import com.korashigroup.deal.core.model.sellerDiscount

// Home > Buy's data sections, following the website's Home (its JS `yw` for regions and `fw` for the budget and
// "Offers you shouldn't miss"; checked 2026-10-27).

/** One region in "Where are the deals now?". [minCash] and [maxDiscount] are 0 when it has no units. */
data class RegionDeals(val region: Region, val count: Int, val minCash: Long, val maxDiscount: Long)

fun regionDeals(units: List<UnitListing>, regions: List<Region>): List<RegionDeals> =
    regions.map { region ->
        val inRegion = units.filter { it.place.regionId == region.id }
        RegionDeals(
            region = region,
            count = inRegion.size,
            minCash = inRegion.minOfOrNull { it.cashRequired } ?: 0,
            maxDiscount = inRegion.maxOfOrNull { it.sellerDiscount } ?: 0
        )
    }

/** A choice in one of the offers dropdowns: [key] is the Arabic name the units carry. */
data class FilterOption(val key: String, val label: LocalizedText, val count: Int)

/** The four cascading dropdowns of "Offers you shouldn't miss"; null means "all". Keys are Arabic names. */
data class OffersFilter(
    val region: String? = null,
    val subArea: String? = null,
    val category: String? = null,
    val type: String? = null
)

/** One dropdown: its options with counts, and how many units "all" covers at that level. */
data class FilterChoices(val allCount: Int, val options: List<FilterOption>)

data class OffersView(
    val regions: FilterChoices = FilterChoices(0, emptyList()),
    val subAreas: FilterChoices = FilterChoices(0, emptyList()),
    val categories: FilterChoices = FilterChoices(0, emptyList()),
    val types: FilterChoices = FilterChoices(0, emptyList()),
    /** At most [OFFERS_SHOWN] units for the carousel. */
    val units: List<UnitListing> = emptyList()
)

const val OFFERS_SHOWN = 6

/** Units that fit the budget; the "N offers you shouldn't miss" count. */
fun budgetMatches(units: List<UnitListing>, budget: Budget): List<UnitListing> =
    units.filter { it.fitsBudget(budget) }

/** "Below what was paid": units whose owner gives a discount, biggest first. */
fun discountedUnits(units: List<UnitListing>): List<UnitListing> =
    units.filter { it.hasSellerDiscount }.sortedByDescending { it.sellerDiscount }

/**
 * The offers carousel: units in the budget (or all units when none fit), biggest owner discount first, narrowed by
 * region, then sub-area, then category, then type. Each dropdown counts the units left after the ones before it.
 *
 * @param regionSubAreas the chosen region's sub-areas from the locations API, or null to list the sub-areas the
 * units mention (the website does the same before the region is picked).
 */
fun offersView(
    units: List<UnitListing>,
    budget: Budget,
    filter: OffersFilter,
    regions: List<Region>,
    regionSubAreas: List<SubArea>?,
    categories: List<Category>
): OffersView {
    val inBudget = budgetMatches(units, budget)
    val pool = inBudget.ifEmpty { units }.sortedByDescending { it.sellerDiscount }

    val regionChoices = choices(pool, regions.map { it.name }) { it.place.region.ar }
    val byRegion = filter.region?.let { r -> pool.filter { it.place.region.ar == r } } ?: pool

    val subAreaLabels = regionSubAreas?.map { it.name }
        ?: byRegion.map { it.place.subArea }.filter { it.ar.isNotBlank() }.distinctBy { it.ar }
    val subAreaChoices = choices(byRegion, subAreaLabels) { it.place.subArea.ar }
    val bySubArea =
        filter.subArea?.let { s -> byRegion.filter { it.place.subArea.ar == s } } ?: byRegion

    // Like the website's `Km`: a unit without a category takes the one its type belongs to.
    val categoryOf = { unit: UnitListing ->
        unit.category.ifBlank {
            categories.firstOrNull { c ->
                c.types.any { it.ar == unit.type.ar }
            }?.name?.ar.orEmpty()
        }
    }
    val categoryChoices = choices(bySubArea, categories.map { it.name }, categoryOf)
    val byCategory =
        filter.category?.let { c -> bySubArea.filter { categoryOf(it) == c } } ?: bySubArea

    val typeLabels = filter.category
        ?.let { c -> categories.firstOrNull { it.name.ar == c }?.types }
        ?: categories.flatMap { it.types }.distinctBy { it.ar }
    val typeChoices = choices(byCategory, typeLabels) { it.type.ar }
    val byType = filter.type?.let { t -> byCategory.filter { it.type.ar == t } } ?: byCategory

    return OffersView(
        regions = regionChoices,
        subAreas = subAreaChoices,
        categories = categoryChoices,
        types = typeChoices,
        units = byType.take(OFFERS_SHOWN)
    )
}

private fun choices(
    units: List<UnitListing>,
    labels: List<LocalizedText>,
    key: (UnitListing) -> String
): FilterChoices {
    val counts = units.groupingBy(key).eachCount()
    return FilterChoices(
        allCount = units.size,
        options = labels.map { FilterOption(key = it.ar, label = it, count = counts[it.ar] ?: 0) }
    )
}
