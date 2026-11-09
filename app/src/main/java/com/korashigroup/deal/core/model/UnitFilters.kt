package com.korashigroup.deal.core.model

// The website filters and sorts the full unit list on the client (its JS `Uw`, `qw` and `s0`, checked
// 2026-10-27). The app does the same (owner decision), so every screen shows the units the website shows for the
// same filters. Text values are the Arabic names the API sends.

/** Filters of the Buy screen; empty lists and false flags mean "any". */
data class UnitFilters(
    val query: String = "",
    val regionIds: List<Int> = emptyList(),
    val subAreaIds: List<Int> = emptyList(),
    /** Sub-areas by their Arabic name, as the filter sheet lists them (lookups `subAreas`). */
    val subAreas: List<String> = emptyList(),
    val districtIds: List<Int> = emptyList(),
    val categories: List<String> = emptyList(),
    val types: List<String> = emptyList(),
    val developers: List<String> = emptyList(),
    /** 5 means "5 or more", as on the website. */
    val bedrooms: Int? = null,
    val areaMin: Double? = null,
    val areaMax: Double? = null,
    /** Bounds on the original contract price. */
    val priceMin: Long? = null,
    val priceMax: Long? = null,
    val delivery: List<String> = emptyList(),
    val finishing: List<String> = emptyList(),
    val frequency: List<String> = emptyList(),
    val discounted: Boolean = false,
    val negotiable: Boolean = false,
    val swappable: Boolean = false,
    val views: List<String> = emptyList(),
    val noTransferFee: Boolean = false,
    val noPenalties: Boolean = false,
    /** Home's "Max monthly" field: the monthly installment must not exceed it. */
    val maxMonthly: Long? = null
)

/** The website's view choices: [key] is what a unit lists in its views, [ar] the Arabic name. */
enum class UnitView(val key: String, val ar: String) {
    OPEN("open", "فيو مفتوح"),
    WATER("water", "مسطحات مائية"),
    LANDSCAPE("landscape", "لاند سكيب"),
    STREET("street", "على شارع"),
    SEA("sea", "فيو بحر"),
    CLUBHOUSE("clubhouse", "كلوب هاوس");

    companion object {
        fun fromKey(key: String): UnitView? = entries.firstOrNull { it.key == key }
    }
}

/** The website's delivery choices, as the API's statuses: ready now, each year to 2035, then 2036 and later. */
val DeliveryChoices: List<String> =
    listOf(DELIVERY_READY_NOW) + (2026..2035).map { "استلام $it" } + "استلام 2036+"

/** What the buyer can pay: cash now and a monthly installment. */
data class Budget(val cash: Long, val monthly: Long) {
    companion object {
        // The website's slider ranges and starting values.
        val CashRange = 250_000L..20_000_000L
        const val CASH_STEP = 50_000L
        val MonthlyRange = 5_000L..500_000L
        const val MONTHLY_STEP = 5_000L
        val Default = Budget(cash = 2_500_000, monthly = 55_000)
    }
}

/** The website's "fits your budget": cash required and monthly installment both within it. */
fun UnitListing.fitsBudget(budget: Budget): Boolean =
    cashRequired <= budget.cash && monthlyInstallment <= budget.monthly

/** Delivery status the website treats as "ready now", and the transfer-fee policy it treats as "no fee". */
const val DELIVERY_READY_NOW = "استلام فوري"
private const val TRANSFER_FEE_EXEMPT = "معفي من رسوم التنازل"
private const val BEDROOMS_OR_MORE = 5
private const val UNKNOWN_DELIVERY_YEAR = 9999

fun UnitListing.matches(f: UnitFilters): Boolean {
    val text = f.query.trim().lowercase()
    return (f.regionIds.isEmpty() || (place.regionId ?: 0) in f.regionIds) &&
        (f.subAreaIds.isEmpty() || (place.subAreaId ?: 0) in f.subAreaIds) &&
        (f.subAreas.isEmpty() || place.subArea.ar in f.subAreas) &&
        (f.districtIds.isEmpty() || (place.districtId ?: 0) in f.districtIds) &&
        (f.categories.isEmpty() || category in f.categories) &&
        (f.types.isEmpty() || type.ar in f.types) &&
        (f.developers.isEmpty() || developer.ar in f.developers) &&
        matchesBedrooms(f.bedrooms) &&
        (f.areaMin == null || specs.areaM2 >= f.areaMin) &&
        (f.areaMax == null || specs.areaM2 <= f.areaMax) &&
        (f.priceMin == null || price.originalContract >= f.priceMin) &&
        (f.priceMax == null || price.originalContract <= f.priceMax) &&
        (f.delivery.isEmpty() || delivery.status.ar in f.delivery) &&
        (f.finishing.isEmpty() || specs.finishing.ar in f.finishing) &&
        (f.frequency.isEmpty() || installments.frequency in f.frequency) &&
        (!f.discounted || hasSellerDiscount) &&
        (!f.negotiable || terms.negotiable) &&
        (!f.swappable || terms.eligibleForSwap) &&
        (f.views.isEmpty() || f.views.any { it in specs.views }) &&
        (!f.noTransferFee || terms.transferFeePolicy.ar == TRANSFER_FEE_EXEMPT) &&
        (!f.noPenalties || !terms.hasLatePenalties) &&
        (f.maxMonthly == null || monthlyInstallment <= f.maxMonthly) &&
        (text.isEmpty() || searchText().contains(text))
}

private fun UnitListing.matchesBedrooms(bedrooms: Int?): Boolean = when {
    bedrooms == null -> true
    bedrooms >= BEDROOMS_OR_MORE -> specs.bedrooms >= BEDROOMS_OR_MORE
    else -> specs.bedrooms == bedrooms
}

// The fields the website's free-text search looks in.
private fun UnitListing.searchText(): String = listOf(
    compound.ar,
    compound.en,
    developer.ar,
    developer.en,
    place.location.ar,
    place.location.en,
    place.subArea.ar,
    place.subArea.en,
    place.district.ar,
    place.district.en,
    verification.code.orEmpty()
).joinToString(" ").lowercase()

/** Delivery year for sorting: ready now first, then by the year in the status, unknown last. */
private val UnitListing.deliveryRank: Int
    get() = if (delivery.status.ar == DELIVERY_READY_NOW) {
        0
    } else {
        delivery.status.ar.filter(Char::isDigit).toIntOrNull()?.takeIf { it > 0 }
            ?: UNKNOWN_DELIVERY_YEAR
    }

/** The website's sort orders; [UnitSort.NEWEST] keeps the API's order (newest first). The sort is stable. */
fun List<UnitListing>.sortedFor(sort: UnitSort): List<UnitListing> = when (sort) {
    UnitSort.NEWEST -> this
    UnitSort.DEALS -> sortedByDescending { it.sellerDiscount }
    UnitSort.SAVINGS -> sortedByDescending { it.savingsPercent }
    UnitSort.CASH -> sortedBy { it.cashRequired }
    UnitSort.MONTHLY -> sortedBy { it.monthlyInstallment }
    UnitSort.DELIVERY -> sortedBy { it.deliveryRank }
    UnitSort.POPULAR -> sortedByDescending { it.viewsCount }
    UnitSort.AREA -> sortedByDescending { it.specs.areaM2 }
}

fun List<UnitListing>.filterAndSort(
    filters: UnitFilters,
    sort: UnitSort = UnitSort.NEWEST
): List<UnitListing> = filter { it.matches(filters) }.sortedFor(sort)
