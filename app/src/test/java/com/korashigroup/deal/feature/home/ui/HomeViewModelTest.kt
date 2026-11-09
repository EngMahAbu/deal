package com.korashigroup.deal.feature.home.ui

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.korashigroup.deal.core.data.units.BuySearchRequests
import com.korashigroup.deal.core.model.Budget
import com.korashigroup.deal.core.model.BuySearch
import com.korashigroup.deal.core.model.DELIVERY_READY_NOW
import com.korashigroup.deal.core.model.LocalizedText
import com.korashigroup.deal.core.model.SubArea
import com.korashigroup.deal.core.model.UnitFilters
import com.korashigroup.deal.core.model.UnitSort
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.core.testing.FakeCompareRepository
import com.korashigroup.deal.core.testing.FakeFavoritesRepository
import com.korashigroup.deal.core.testing.FakeLookupsRepository
import com.korashigroup.deal.core.testing.FakeUnitsRepository
import com.korashigroup.deal.core.testing.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val units = FakeUnitsRepository()
    private val lookups = FakeLookupsRepository(
        subAreas = mapOf(1 to listOf(SubArea(1, LocalizedText("القاهرة الجديدة", "New Cairo"), 34)))
    )
    private val requests = BuySearchRequests()

    private fun viewModel(handle: SavedStateHandle = SavedStateHandle()) = HomeViewModel(
        handle,
        units,
        lookups,
        requests,
        FakeFavoritesRepository(),
        FakeCompareRepository()
    )

    private val HomeViewModel.buy get() = state.value.buy

    @Test
    fun `loads units and shows the iOS figures`() {
        val viewModel = viewModel()

        assertFalse(viewModel.buy.isLoading)
        assertNull(viewModel.buy.error)
        assertEquals(17, viewModel.buy.budgetMatches)
        assertEquals(13, viewModel.buy.discountedCount)
        assertEquals(35, viewModel.buy.regionDeals.first { it.region.id == 1 }.count)
        assertEquals(6, viewModel.buy.offers.units.size)
        assertEquals(17, viewModel.buy.inBudgetIds.size)
    }

    @Test
    fun `a failed load shows the error and retry loads again`() {
        units.failure = DataError.Network
        val viewModel = viewModel()
        assertEquals(DataError.Network, viewModel.buy.error)

        units.failure = null
        viewModel.onIntent(HomeIntent.Retry)

        assertNull(viewModel.buy.error)
        assertEquals(2, units.allUnitsCalls)
    }

    @Test
    fun `moving the budget sliders updates the matches`() {
        val viewModel = viewModel()

        viewModel.onIntent(HomeIntent.CashChanged(Budget.CashRange.last))
        viewModel.onIntent(HomeIntent.MonthlyChanged(Budget.MonthlyRange.last))
        val wide = viewModel.buy.budgetMatches
        viewModel.onIntent(HomeIntent.CashChanged(Budget.CashRange.first))

        assertTrue(wide > 17)
        assertTrue(viewModel.buy.budgetMatches < 17)
    }

    @Test
    fun `picking an offers region narrows the list and loads its sub-areas`() {
        val viewModel = viewModel()
        val cairo = viewModel.buy.offers.regions.options.first { it.label.en == "Cairo" }

        viewModel.onIntent(HomeIntent.OffersRegionPicked(cairo.key))

        assertEquals(cairo.key, viewModel.buy.offersFilter.region)
        assertTrue(viewModel.buy.offers.units.all { it.place.region.ar == cairo.key })
        assertEquals(listOf("New Cairo"), viewModel.buy.offers.subAreas.options.map { it.label.en })
    }

    @Test
    fun `quick search hands its filters to Buy`() = runTest {
        val viewModel = viewModel()
        viewModel.onIntent(HomeIntent.QueryChanged(" Palm "))
        viewModel.onIntent(HomeIntent.QuickRegionPicked(1))
        viewModel.onIntent(HomeIntent.QuickCategoryPicked("سكني"))
        // Only the moved slider limits the search; the untouched one means no limit, as on the website.
        viewModel.onIntent(HomeIntent.QuickMonthlyChanged(50_000))

        viewModel.effects.test {
            viewModel.onIntent(HomeIntent.SearchClicked)
            assertEquals(HomeEffect.OpenBuy, awaitItem())
        }
        assertEquals(
            BuySearch(
                UnitFilters(
                    query = "Palm",
                    regionIds = listOf(1),
                    categories = listOf("سكني")
                ),
                budget = Budget(Budget.CashRange.last, 50_000)
            ),
            requests.consume()
        )
        assertNull(requests.consume())
    }

    @Test
    fun `shortcuts open Buy with the website's searches`() = runTest {
        val viewModel = viewModel()
        val expected = listOf(
            HomeIntent.QuickChipClicked(QuickChip.TopDeals) to
                BuySearch(UnitFilters(discounted = true), UnitSort.DEALS),
            HomeIntent.QuickChipClicked(QuickChip.ReadyNow) to
                BuySearch(UnitFilters(delivery = listOf(DELIVERY_READY_NOW))),
            HomeIntent.QuickChipClicked(QuickChip.LowMonthly) to BuySearch(sort = UnitSort.MONTHLY),
            HomeIntent.RegionClicked(2) to BuySearch(UnitFilters(regionIds = listOf(2))),
            HomeIntent.DiscountedClicked to
                BuySearch(UnitFilters(discounted = true), UnitSort.DEALS),
            HomeIntent.ShowBudgetUnitsClicked to BuySearch(budget = Budget.Default),
            HomeIntent.SeeAllUnitsClicked to BuySearch()
        )

        viewModel.effects.test {
            expected.forEach { (intent, search) ->
                viewModel.onIntent(intent)
                assertEquals(HomeEffect.OpenBuy, awaitItem())
                assertEquals(search, requests.consume())
            }
        }
    }

    @Test
    fun `tab survives process death and buttons become navigation effects`() = runTest {
        val handle = SavedStateHandle()
        viewModel(handle).onIntent(HomeIntent.TabSelected(HomeTab.Swap))
        val viewModel = viewModel(handle)
        assertEquals(HomeTab.Swap, viewModel.state.value.tab)

        viewModel.effects.test {
            viewModel.onIntent(HomeIntent.UnitClicked("7"))
            viewModel.onIntent(HomeIntent.SellerRulesClicked)
            viewModel.onIntent(HomeIntent.BuyerRulesClicked)
            viewModel.onIntent(HomeIntent.VerifyUnitClicked)

            assertEquals(HomeEffect.OpenUnit("7"), awaitItem())
            assertEquals(HomeEffect.OpenSellerRules, awaitItem())
            assertEquals(HomeEffect.OpenBuyerRules, awaitItem())
            assertEquals(HomeEffect.OpenVerifyUnit, awaitItem())
        }
    }
}
