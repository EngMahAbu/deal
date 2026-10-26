package com.korashigroup.deal.feature.lookups.ui

import app.cash.turbine.test
import com.korashigroup.deal.core.model.LocalizedText
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.core.testing.MainDispatcherRule
import com.korashigroup.deal.feature.lookups.domain.Category
import com.korashigroup.deal.feature.lookups.domain.Lookups
import com.korashigroup.deal.feature.lookups.domain.LookupsRepository
import com.korashigroup.deal.feature.lookups.domain.Region
import com.korashigroup.deal.feature.lookups.domain.SubArea
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class LookupsViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<LookupsRepository>()

    private val cairo = Region(1, LocalizedText("قاهرة", "Cairo"))
    private val residential = Category(LocalizedText("سكني", "Residential"), emptyList())
    private val lookups = Lookups(
        regions = listOf(cairo),
        categories = listOf(residential),
        deliveryStatuses = emptyList(),
        finishings = emptyList(),
        frequencies = emptyList(),
        developers = emptyList(),
        subAreaNames = emptyList()
    )
    private val newCairo = SubArea(1, LocalizedText("القاهرة الجديدة", "New Cairo"), 34)

    @Test
    fun `loads lookups on start`() {
        coEvery { repository.getLookups(any()) } returns ApiResult.Success(lookups)

        val state = LookupsViewModel(repository).state.value

        assertEquals(
            LookupsState(
                isLoading = false,
                regions = listOf(cairo),
                categories = listOf(residential)
            ),
            state
        )
    }

    @Test
    fun `shows the error and retry loads again`() {
        coEvery { repository.getLookups(any()) } returnsMany listOf(
            ApiResult.Failure(DataError.Network),
            ApiResult.Success(lookups)
        )
        val viewModel = LookupsViewModel(repository)
        assertEquals(
            LookupsState(isLoading = false, error = DataError.Network),
            viewModel.state.value
        )

        viewModel.onIntent(LookupsIntent.Retry)

        assertNull(viewModel.state.value.error)
        assertEquals(listOf(cairo), viewModel.state.value.regions)
    }

    @Test
    fun `clicking a region loads its sub-areas and clicking again collapses it`() {
        coEvery { repository.getLookups(any()) } returns ApiResult.Success(lookups)
        coEvery { repository.getSubAreas(1) } returns ApiResult.Success(listOf(newCairo))
        val viewModel = LookupsViewModel(repository)

        viewModel.onIntent(LookupsIntent.RegionClicked(1))
        assertEquals(1, viewModel.state.value.expandedRegionId)
        assertEquals(listOf(newCairo), viewModel.state.value.subAreas)

        viewModel.onIntent(LookupsIntent.RegionClicked(1))
        assertNull(viewModel.state.value.expandedRegionId)
        assertEquals(emptyList<SubArea>(), viewModel.state.value.subAreas)
        coVerify(exactly = 1) { repository.getSubAreas(1) }
    }

    @Test
    fun `sub-area failure collapses the region and shows an error once`() = runTest {
        coEvery { repository.getLookups(any()) } returns ApiResult.Success(lookups)
        coEvery { repository.getSubAreas(1) } returns ApiResult.Failure(DataError.Network)
        val viewModel = LookupsViewModel(repository)

        viewModel.onIntent(LookupsIntent.RegionClicked(1))

        assertNull(viewModel.state.value.expandedRegionId)
        viewModel.effects.test {
            assertEquals(LookupsEffect.ShowError(DataError.Network), awaitItem())
            expectNoEvents()
        }
    }
}
