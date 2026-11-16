package com.korashigroup.deal.feature.units.domain

import com.korashigroup.deal.core.model.Budget
import com.korashigroup.deal.core.model.LocalizedText
import com.korashigroup.deal.core.model.Lookups
import com.korashigroup.deal.core.model.UnitFilters
import com.korashigroup.deal.core.model.UnitListing

/**
 * One removable pill under Buy's search ("Negotiable ×"), as on the website. Names come from lookups where the
 * filter holds an id or an Arabic key. The "Deals" chip ([UnitFilters.discounted]) has no pill: it has its own
 * toggle, as in the iOS app.
 */
sealed interface ActiveFilter {
    data class Region(val id: Int, val name: LocalizedText) : ActiveFilter

    data class SubArea(val id: Int, val name: LocalizedText) : ActiveFilter

    data class SubAreaName(val name: String) : ActiveFilter

    data class District(val id: Int) : ActiveFilter

    data class Category(val key: String, val name: LocalizedText) : ActiveFilter

    data class Type(val key: String, val name: LocalizedText) : ActiveFilter

    data class Developer(val name: String) : ActiveFilter

    data class Bedrooms(val count: Int) : ActiveFilter

    data class Area(val min: Double?, val max: Double?) : ActiveFilter

    data class Price(val min: Long?, val max: Long?) : ActiveFilter

    data class Delivery(val key: String, val name: LocalizedText) : ActiveFilter

    data class Finishing(val key: String, val name: LocalizedText) : ActiveFilter

    data class Frequency(val name: String) : ActiveFilter

    data class View(val name: String) : ActiveFilter

    data object Discounted : ActiveFilter

    data object Negotiable : ActiveFilter

    data object Swappable : ActiveFilter

    data object NoTransferFee : ActiveFilter

    data object NoPenalties : ActiveFilter

    data class MaxMonthly(val amount: Long) : ActiveFilter

    data class InBudget(val budget: Budget) : ActiveFilter
}

/** The pills for [filters] and an applied [budget], in the website's order. */
// Sub-area names come from the units themselves; the lookups bundle has no sub-area ids.
fun activeFilters(
    filters: UnitFilters,
    budget: Budget?,
    lookups: Lookups?,
    units: List<UnitListing>
): List<ActiveFilter> = buildList {
    budget?.let { add(ActiveFilter.InBudget(it)) }
    filters.regionIds.forEach { id ->
        add(
            ActiveFilter.Region(
                id,
                lookups?.regions?.firstOrNull { it.id == id }?.name ?: idName(id)
            )
        )
    }
    filters.subAreaIds.forEach { id ->
        val name = units.firstOrNull { it.place.subAreaId == id }?.place?.subArea
        add(ActiveFilter.SubArea(id, name ?: idName(id)))
    }
    filters.subAreas.forEach { add(ActiveFilter.SubAreaName(it)) }
    filters.districtIds.forEach { add(ActiveFilter.District(it)) }
    filters.categories.forEach { key ->
        add(
            ActiveFilter.Category(
                key,
                lookups?.categories?.firstOrNull { it.name.ar == key }?.name ?: arabic(key)
            )
        )
    }
    filters.types.forEach { key ->
        val name = lookups?.categories?.flatMap { it.types }?.firstOrNull { it.ar == key }
        add(ActiveFilter.Type(key, name ?: arabic(key)))
    }
    filters.developers.forEach { add(ActiveFilter.Developer(it)) }
    filters.bedrooms?.let { add(ActiveFilter.Bedrooms(it)) }
    if (filters.areaMin != null ||
        filters.areaMax != null
    ) {
        add(ActiveFilter.Area(filters.areaMin, filters.areaMax))
    }
    if (filters.priceMin != null ||
        filters.priceMax != null
    ) {
        add(ActiveFilter.Price(filters.priceMin, filters.priceMax))
    }
    filters.delivery.forEach { key ->
        add(
            ActiveFilter.Delivery(
                key,
                lookups?.deliveryStatuses?.firstOrNull { it.ar == key } ?: arabic(key)
            )
        )
    }
    filters.finishing.forEach { key ->
        add(
            ActiveFilter.Finishing(
                key,
                lookups?.finishings?.firstOrNull { it.ar == key } ?: arabic(key)
            )
        )
    }
    filters.frequency.forEach { add(ActiveFilter.Frequency(it)) }
    filters.views.forEach { add(ActiveFilter.View(it)) }
    if (filters.discounted) add(ActiveFilter.Discounted)
    if (filters.negotiable) add(ActiveFilter.Negotiable)
    if (filters.swappable) add(ActiveFilter.Swappable)
    if (filters.noTransferFee) add(ActiveFilter.NoTransferFee)
    if (filters.noPenalties) add(ActiveFilter.NoPenalties)
    filters.maxMonthly?.let { add(ActiveFilter.MaxMonthly(it)) }
}

private fun arabic(text: String) = LocalizedText(text, "")

// Fallback when no unit carries the place any more.
private fun idName(id: Int) = LocalizedText(id.toString(), "")

/** [this] without [filter]; removing [ActiveFilter.InBudget] is handled by the caller, which owns the budget. */
fun UnitFilters.without(filter: ActiveFilter): UnitFilters = when (filter) {
    is ActiveFilter.Region -> copy(regionIds = regionIds - filter.id)
    is ActiveFilter.SubArea -> copy(subAreaIds = subAreaIds - filter.id)
    is ActiveFilter.SubAreaName -> copy(subAreas = subAreas - filter.name)
    is ActiveFilter.District -> copy(districtIds = districtIds - filter.id)
    is ActiveFilter.Category -> copy(categories = categories - filter.key)
    is ActiveFilter.Type -> copy(types = types - filter.key)
    is ActiveFilter.Developer -> copy(developers = developers - filter.name)
    is ActiveFilter.Bedrooms -> copy(bedrooms = null)
    is ActiveFilter.Area -> copy(areaMin = null, areaMax = null)
    is ActiveFilter.Price -> copy(priceMin = null, priceMax = null)
    is ActiveFilter.Delivery -> copy(delivery = delivery - filter.key)
    is ActiveFilter.Finishing -> copy(finishing = finishing - filter.key)
    is ActiveFilter.Frequency -> copy(frequency = frequency - filter.name)
    is ActiveFilter.View -> copy(views = views - filter.name)
    ActiveFilter.Discounted -> copy(discounted = false)
    ActiveFilter.Negotiable -> copy(negotiable = false)
    ActiveFilter.Swappable -> copy(swappable = false)
    ActiveFilter.NoTransferFee -> copy(noTransferFee = false)
    ActiveFilter.NoPenalties -> copy(noPenalties = false)
    is ActiveFilter.MaxMonthly -> copy(maxMonthly = null)
    is ActiveFilter.InBudget -> this
}
