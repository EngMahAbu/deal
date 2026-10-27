package com.korashigroup.deal.core.model

/**
 * Server-side filters of `GET /api/units`. Text values are the Arabic names from lookups, as the API expects.
 * The API ignores [query] today (doc 05, differences); it is kept so the call matches Swagger once that is fixed.
 */
data class UnitsQuery(
    val query: String? = null,
    val regionIds: List<Int> = emptyList(),
    val subAreaIds: List<Int> = emptyList(),
    val districtIds: List<Int> = emptyList(),
    val categories: List<String> = emptyList(),
    val types: List<String> = emptyList(),
    val developers: List<String> = emptyList(),
    val bedrooms: Int? = null,
    val areaMin: Double? = null,
    val areaMax: Double? = null,
    val priceMin: Long? = null,
    val priceMax: Long? = null,
    val maxCash: Long? = null,
    val delivery: List<String> = emptyList(),
    val finishing: List<String> = emptyList(),
    val frequency: List<String> = emptyList(),
    val discounted: Boolean = false,
    val negotiable: Boolean = false,
    val swappable: Boolean = false,
    val noTransferFee: Boolean = false,
    val noPenalties: Boolean = false,
    val featuredOnly: Boolean = false,
    val sort: UnitSort = UnitSort.NEWEST
)

/** Sort keys the website uses; the API honours all of them (checked live 2026-10-27). */
enum class UnitSort(val key: String) {
    NEWEST("newest"),
    DEALS("deals"),
    SAVINGS("savings"),
    CASH("cash"),
    MONTHLY("monthly"),
    DELIVERY("delivery"),
    POPULAR("popular"),
    AREA("area")
}
