package com.korashigroup.deal.feature.home.ui

import com.korashigroup.deal.core.model.Budget
import com.korashigroup.deal.core.model.CancellationEstimate
import com.korashigroup.deal.core.model.Category
import com.korashigroup.deal.core.model.Region
import com.korashigroup.deal.core.model.SubArea
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.feature.home.domain.OffersFilter
import com.korashigroup.deal.feature.home.domain.OffersView
import com.korashigroup.deal.feature.home.domain.RegionDeals

/** The top tabs on Home (iOS app): each one swaps the whole Home content. */
enum class HomeTab { Buy, Sell, Swap }

data class HomeState(
    val tab: HomeTab = HomeTab.Buy,
    val buy: BuyHomeState = BuyHomeState(),
    /** Home > Sell: the cancellation calculator; the rest of the tab is static. */
    val sell: CancellationEstimate = CancellationEstimate.Default,
    /** Home > Swap: units whose owners accept a swap (loaded with Buy's units, so Buy's loading and error apply). */
    val swapUnits: List<UnitListing> = emptyList(),
    /** The user's saved unit ids, for the hearts on the unit cards. */
    val savedIds: Set<String> = emptySet(),
    /** Unit ids selected for comparison. */
    val compareIds: Set<String> = emptySet()
)

/** Home > Buy. The static sections need nothing here; the data sections read live units. */
data class BuyHomeState(
    val isLoading: Boolean = true,
    val error: DataError? = null,
    val regions: List<Region> = emptyList(),
    val categories: List<Category> = emptyList(),
    val quickSearch: QuickSearch = QuickSearch(),
    /** Sub-areas of the quick search's picked region, in the locations API's order, as on the website. */
    val quickSubAreas: List<SubArea> = emptyList(),
    val regionDeals: List<RegionDeals> = emptyList(),
    val budget: Budget = Budget.Default,
    val budgetMatches: Int = 0,
    val discountedCount: Int = 0,
    val offersFilter: OffersFilter = OffersFilter(),
    val offers: OffersView = OffersView(),
    /** Unit ids that fit [budget], for the cards' "In budget" tag. */
    val inBudgetIds: Set<String> = emptySet(),
    /** The open FAQ question's position, or null; one at a time, the first open at start, as on the website. */
    val faqExpanded: Int? = 0
)

/**
 * Home's quick search card. [cash] and [monthly] are its own sliders, null until moved: as on the website, only a
 * moved slider limits the search, and the other one then means "no limit".
 */
data class QuickSearch(
    val query: String = "",
    val regionId: Int? = null,
    /** A sub-area of [regionId], or null for all of them. */
    val subAreaId: Int? = null,
    val category: String? = null,
    /** A unit type of [category] (Arabic name), or null for all of them. */
    val type: String? = null,
    val cash: Long? = null,
    val monthly: Long? = null
) {
    /** The budget the search applies, or null when neither slider was moved. */
    val budget: Budget?
        get() = if (cash == null && monthly == null) {
            null
        } else {
            Budget(cash ?: Budget.CashRange.last, monthly ?: Budget.MonthlyRange.last)
        }
}

/** Shortcut chips under the quick search, as on the website. */
enum class QuickChip { TopDeals, ReadyNow, LowMonthly }

sealed interface HomeIntent {
    data class TabSelected(val tab: HomeTab) : HomeIntent

    data object Retry : HomeIntent

    data class QueryChanged(val query: String) : HomeIntent

    data class QuickRegionPicked(val regionId: Int?) : HomeIntent

    data class QuickSubAreaPicked(val subAreaId: Int?) : HomeIntent

    data class QuickCategoryPicked(val category: String?) : HomeIntent

    data class QuickTypePicked(val type: String?) : HomeIntent

    data class QuickCashChanged(val cash: Long) : HomeIntent

    data class QuickMonthlyChanged(val monthly: Long) : HomeIntent

    /** Opens a FAQ question, or closes it when it is already open. */
    data class FaqQuestionClicked(val index: Int) : HomeIntent

    data object SearchClicked : HomeIntent

    data class QuickChipClicked(val chip: QuickChip) : HomeIntent

    data class RegionClicked(val regionId: Int) : HomeIntent

    data class CashChanged(val cash: Long) : HomeIntent

    data class MonthlyChanged(val monthly: Long) : HomeIntent

    data object ShowBudgetUnitsClicked : HomeIntent

    data object DiscountedClicked : HomeIntent

    data class OffersRegionPicked(val region: String?) : HomeIntent

    data class OffersSubAreaPicked(val subArea: String?) : HomeIntent

    data class OffersCategoryPicked(val category: String?) : HomeIntent

    data class OffersTypePicked(val type: String?) : HomeIntent

    data object SeeAllUnitsClicked : HomeIntent

    data class UnitClicked(val unitId: String) : HomeIntent

    data class FavouriteClicked(val unitId: String) : HomeIntent

    data class CompareClicked(val unitId: String) : HomeIntent

    data object SeeAllDealsClicked : HomeIntent

    data object SellerRulesClicked : HomeIntent

    data object BuyerRulesClicked : HomeIntent

    data object VerifyUnitClicked : HomeIntent

    // Home > Sell
    data class SellContractChanged(val contract: Long) : HomeIntent

    data class SellPaidChanged(val paid: Long) : HomeIntent

    data object ListUnitClicked : HomeIntent

    data object StatementClicked : HomeIntent

    data object HotlineClicked : HomeIntent

    data object WhatsAppClicked : HomeIntent

    data object ShareEstimateClicked : HomeIntent

    // Home > Swap: "Try a swap" and "Start the swap"
    data object SwapClicked : HomeIntent
}

sealed interface HomeEffect {
    /** Switch to the Buy tab; any search is already left in `BuySearchRequests`. */
    data object OpenBuy : HomeEffect

    data class OpenUnit(val unitId: String) : HomeEffect

    data class ShowToast(val messageRes: Int) : HomeEffect

    /** A heart tapped while signed out. */
    data object OpenLogin : HomeEffect

    data object OpenSellerRules : HomeEffect

    data object OpenBuyerRules : HomeEffect

    data object OpenVerifyUnit : HomeEffect

    /** "List your unit" opens the bottom-nav Sell tab. */
    data object OpenSellTab : HomeEffect

    /** "Try a swap" / "Start the swap" open the bottom-nav Swap tab. */
    data object OpenSwapTab : HomeEffect

    /** "Free statement": the statement inquiry (M7), a placeholder for now. */
    data object OpenStatementRequest : HomeEffect

    data object DialHotline : HomeEffect

    data object OpenWhatsApp : HomeEffect

    /** "Send this to someone you trust": share the calculator's figures as text. */
    data class ShareEstimate(val estimate: CancellationEstimate) : HomeEffect
}
