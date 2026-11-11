package com.korashigroup.deal.feature.units.ui.buy

import app.cash.turbine.test
import com.korashigroup.deal.core.data.units.BuySearchRequests
import com.korashigroup.deal.core.model.Budget
import com.korashigroup.deal.core.model.BuySearch
import com.korashigroup.deal.core.model.UnitFilters
import com.korashigroup.deal.core.model.UnitSort
import com.korashigroup.deal.core.model.cashRequired
import com.korashigroup.deal.core.model.fitsBudget
import com.korashigroup.deal.core.model.monthlyInstallment
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.core.testing.FakeCompareRepository
import com.korashigroup.deal.core.testing.FakeFavoritesRepository
import com.korashigroup.deal.core.testing.FakeInquiriesRepository
import com.korashigroup.deal.core.testing.FakeLookupsRepository
import com.korashigroup.deal.core.testing.FakeSessionRepository
import com.korashigroup.deal.core.testing.FakeUnitsRepository
import com.korashigroup.deal.core.testing.MainDispatcherRule
import com.korashigroup.deal.feature.units.domain.ActiveFilter
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class BuyViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val units = FakeUnitsRepository()
    private val requests = BuySearchRequests()

    private fun viewModel() = BuyViewModel(
        units,
        FakeLookupsRepository(),
        requests,
        FakeFavoritesRepository(),
        FakeSessionRepository(),
        FakeInquiriesRepository(),
        FakeCompareRepository()
    )

    @Test
    fun `shows every unit, the first page of 20, and the deals count`() {
        val state = viewModel().state.value

        assertFalse(state.isLoading)
        assertEquals(55, state.results.size)
        assertEquals(BUY_PAGE_SIZE, state.shown)
        assertEquals(13, state.discountedCount)
        assertTrue(state.activeFilters.isEmpty())
    }

    @Test
    fun `load more adds a page until all are shown`() {
        val viewModel = viewModel()

        viewModel.onIntent(BuyIntent.LoadMore)
        assertEquals(40, viewModel.state.value.shown)
        viewModel.onIntent(BuyIntent.LoadMore)
        viewModel.onIntent(BuyIntent.LoadMore)
        assertEquals(55, viewModel.state.value.shown)
    }

    @Test
    fun `deals and negotiable chips match the iOS counts`() {
        val viewModel = viewModel()

        viewModel.onIntent(BuyIntent.DealsToggled)
        assertEquals(13, viewModel.state.value.results.size)
        assertEquals(listOf(ActiveFilter.Discounted), viewModel.state.value.activeFilters)

        viewModel.onIntent(BuyIntent.NegotiableToggled)
        assertEquals(4, viewModel.state.value.results.size)
        assertEquals(
            listOf(ActiveFilter.Discounted, ActiveFilter.Negotiable),
            viewModel.state.value.activeFilters
        )

        viewModel.onIntent(BuyIntent.DealsToggled)
        assertEquals(18, viewModel.state.value.results.size)
        assertEquals(listOf(ActiveFilter.Negotiable), viewModel.state.value.activeFilters)
    }

    @Test
    fun `removing a pill and clear all undo filters`() {
        val viewModel = viewModel()
        viewModel.onIntent(BuyIntent.NegotiableToggled)
        viewModel.onIntent(BuyIntent.QueryChanged("palm"))

        viewModel.onIntent(BuyIntent.RemoveFilter(ActiveFilter.Negotiable))
        assertFalse(viewModel.state.value.filters.negotiable)

        viewModel.onIntent(BuyIntent.ClearAll)
        assertEquals("", viewModel.state.value.query)
        assertEquals(55, viewModel.state.value.results.size)
    }

    @Test
    fun `a search from Home replaces the current one`() {
        val viewModel = viewModel()
        viewModel.onIntent(BuyIntent.NegotiableToggled)

        requests.request(
            BuySearch(UnitFilters(query = "palm", regionIds = listOf(1)), UnitSort.CASH)
        )

        val state = viewModel.state.value
        assertEquals("palm", state.query)
        assertEquals(listOf(1), state.filters.regionIds)
        assertFalse(state.filters.negotiable)
        assertEquals(UnitSort.CASH, state.sort)
        assertTrue(state.results.all { it.place.regionId == 1 })
        assertEquals(state.results.sortedBy { it.cashRequired }, state.results)
        assertNull(requests.pending.value)
    }

    @Test
    fun `a budget from Home keeps only units that fit and shows a pill`() {
        val viewModel = viewModel()

        requests.request(BuySearch(budget = Budget.Default))

        val state = viewModel.state.value
        assertEquals(17, state.results.size)
        assertTrue(state.results.all { it.fitsBudget(Budget.Default) })
        assertEquals(listOf(ActiveFilter.InBudget(Budget.Default)), state.activeFilters)

        viewModel.onIntent(BuyIntent.RemoveFilter(ActiveFilter.InBudget(Budget.Default)))
        assertEquals(55, viewModel.state.value.results.size)
    }

    @Test
    fun `max monthly from the quick search filters by monthly installment`() {
        val viewModel = viewModel()

        requests.request(BuySearch(UnitFilters(maxMonthly = 30_000)))

        assertTrue(viewModel.state.value.results.all { it.monthlyInstallment <= 30_000 })
        assertEquals(listOf(ActiveFilter.MaxMonthly(30_000)), viewModel.state.value.activeFilters)
    }

    @Test
    fun `failure shows the error and retry recovers`() {
        units.failure = DataError.Network
        val viewModel = viewModel()
        assertEquals(DataError.Network, viewModel.state.value.error)

        units.failure = null
        viewModel.onIntent(BuyIntent.Retry)

        assertNull(viewModel.state.value.error)
        assertEquals(55, viewModel.state.value.results.size)
    }

    @Test
    fun `clicks become navigation effects`() = runTest {
        val viewModel = viewModel()

        viewModel.effects.test {
            viewModel.onIntent(BuyIntent.UnitClicked("1"))
            viewModel.onIntent(BuyIntent.SellClicked)

            assertEquals(BuyEffect.OpenUnit("1"), awaitItem())
            assertEquals(BuyEffect.OpenSell, awaitItem())
        }
    }
}
