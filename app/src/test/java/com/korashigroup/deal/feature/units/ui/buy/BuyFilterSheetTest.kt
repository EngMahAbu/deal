package com.korashigroup.deal.feature.units.ui.buy

import com.korashigroup.deal.core.data.units.BuySearchRequests
import com.korashigroup.deal.core.model.Budget
import com.korashigroup.deal.core.testing.FakeCompareRepository
import com.korashigroup.deal.core.testing.FakeFavoritesRepository
import com.korashigroup.deal.core.testing.FakeInquiriesRepository
import com.korashigroup.deal.core.testing.FakeLookupsRepository
import com.korashigroup.deal.core.testing.FakeSessionRepository
import com.korashigroup.deal.core.testing.FakeUnitsRepository
import com.korashigroup.deal.core.testing.Fixtures
import com.korashigroup.deal.core.testing.MainDispatcherRule
import com.korashigroup.deal.feature.units.domain.ActiveFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class BuyFilterSheetTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    // Lazy, so the ViewModel loads after the rule has set the test Main dispatcher.
    private val viewModel by lazy {
        BuyViewModel(
            FakeUnitsRepository(),
            FakeLookupsRepository(),
            BuySearchRequests(),
            FakeFavoritesRepository(),
            FakeSessionRepository(),
            FakeInquiriesRepository(),
            FakeCompareRepository()
        )
    }
    private val state get() = viewModel.state.value
    private val sheet get() = requireNotNull(state.sheet)

    @Test
    fun `opens with the list's filters and the lookups choices`() {
        viewModel.onIntent(BuyIntent.NegotiableToggled)

        viewModel.onIntent(BuyIntent.FilterClicked)

        assertTrue(sheet.filters.negotiable)
        assertFalse(sheet.budgetOn)
        assertEquals(Budget.Default, sheet.budget)
        assertEquals(18, sheet.matchCount)
        assertEquals(Fixtures.lookups.regions, state.options.regions)
        assertEquals(Fixtures.units.size, state.options.developers.sumOf { it.count })
    }

    @Test
    fun `chips edit the draft and update the count, without touching the list`() {
        viewModel.onIntent(BuyIntent.FilterClicked)

        viewModel.onIntent(BuyIntent.SheetRegionToggled(1))
        assertEquals(35, sheet.matchCount)
        viewModel.onIntent(BuyIntent.SheetCategoryToggled("سكني"))
        viewModel.onIntent(BuyIntent.SheetRegionToggled(1))
        assertEquals(41, sheet.matchCount)

        assertEquals(55, state.results.size)
        assertTrue(state.activeFilters.isEmpty())
    }

    @Test
    fun `show units applies the draft and closes the sheet`() {
        viewModel.onIntent(BuyIntent.FilterClicked)
        viewModel.onIntent(BuyIntent.SheetTypeToggled("شقة"))

        viewModel.onIntent(BuyIntent.SheetApplied)

        assertNull(state.sheet)
        assertEquals(14, state.results.size)
        assertEquals(listOf("شقة"), state.filters.types)
        assertEquals(1, state.activeFilters.size)
    }

    @Test
    fun `closing drops the draft`() {
        viewModel.onIntent(BuyIntent.FilterClicked)
        viewModel.onIntent(BuyIntent.SheetRegionToggled(2))

        viewModel.onIntent(BuyIntent.SheetDismissed)

        assertNull(state.sheet)
        assertEquals(55, state.results.size)
    }

    @Test
    fun `budget switch filters by the sliders and survives off and on`() {
        viewModel.onIntent(BuyIntent.FilterClicked)
        viewModel.onIntent(BuyIntent.SheetBudgetToggled(true))
        assertEquals(17, sheet.matchCount)

        viewModel.onIntent(BuyIntent.SheetCashChanged(Budget.CashRange.last))
        viewModel.onIntent(BuyIntent.SheetApplied)
        val budget = Budget(Budget.CashRange.last, Budget.Default.monthly)
        assertEquals(listOf(ActiveFilter.InBudget(budget)), state.activeFilters)

        viewModel.onIntent(BuyIntent.RemoveFilter(ActiveFilter.InBudget(budget)))
        viewModel.onIntent(BuyIntent.FilterClicked)
        assertFalse(sheet.budgetOn)
        assertEquals(budget, sheet.budget)
    }

    @Test
    fun `developer search narrows the list and a developer filters the units`() {
        viewModel.onIntent(BuyIntent.FilterClicked)
        val palmHills = state.options.developers.first { "Palm Hills" in it.name.ar }.name.ar

        viewModel.onIntent(BuyIntent.SheetDeveloperQueryChanged("palm"))
        viewModel.onIntent(BuyIntent.SheetDeveloperToggled(palmHills))

        assertEquals("palm", sheet.developerQuery)
        assertEquals(Fixtures.units.count { it.developer.ar == palmHills }, sheet.matchCount)
    }

    @Test
    fun `developer rows tick several at a time and a second tap unticks`() {
        viewModel.onIntent(BuyIntent.FilterClicked)
        val (first, second) = state.options.developers.take(2).map { it.name.ar }

        viewModel.onIntent(BuyIntent.SheetDeveloperToggled(first))
        viewModel.onIntent(BuyIntent.SheetDeveloperToggled(second))
        assertEquals(listOf(first, second), sheet.filters.developers)

        viewModel.onIntent(BuyIntent.SheetDeveloperToggled(second))
        assertEquals(listOf(first), sheet.filters.developers)
    }

    @Test
    fun `location chips filter by sub-area id`() {
        viewModel.onIntent(BuyIntent.FilterClicked)
        val id = Fixtures.units.firstNotNullOf { it.place.subAreaId }

        viewModel.onIntent(BuyIntent.SheetSubAreaToggled(id))

        assertEquals(Fixtures.units.count { it.place.subAreaId == id }, sheet.matchCount)
    }

    @Test
    fun `clear all empties the draft only`() {
        viewModel.onIntent(BuyIntent.NegotiableToggled)
        viewModel.onIntent(BuyIntent.FilterClicked)
        viewModel.onIntent(BuyIntent.SheetBudgetToggled(true))
        assertTrue(sheet.hasFilters)

        viewModel.onIntent(BuyIntent.SheetCleared)

        assertFalse(sheet.filters.negotiable)
        assertFalse(sheet.budgetOn)
        assertFalse(sheet.hasFilters)
        assertEquals(55, sheet.matchCount)
        assertEquals(18, state.results.size)
    }
}
