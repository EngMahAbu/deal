package com.korashigroup.deal.core.model

/** A search to run on the Buy screen, e.g. from Home's quick search, a region or the budget picker. */
data class BuySearch(
    val filters: UnitFilters = UnitFilters(),
    val sort: UnitSort = UnitSort.NEWEST,
    /** Only units that fit this budget, as when Home's budget picker opens Buy. */
    val budget: Budget? = null
)
