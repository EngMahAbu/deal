package com.korashigroup.deal.feature.home.ui

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.korashigroup.deal.core.testing.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `starts on Buy and switches tabs`() {
        val viewModel = HomeViewModel(SavedStateHandle())
        assertEquals(HomeTab.Buy, viewModel.state.value.tab)

        viewModel.onIntent(HomeIntent.TabSelected(HomeTab.Sell))

        assertEquals(HomeTab.Sell, viewModel.state.value.tab)
    }

    @Test
    fun `the selected tab survives process death`() {
        val handle = SavedStateHandle()
        HomeViewModel(handle).onIntent(HomeIntent.TabSelected(HomeTab.Swap))

        assertEquals(HomeTab.Swap, HomeViewModel(handle).state.value.tab)
    }

    @Test
    fun `buttons become navigation effects`() = runTest {
        val viewModel = HomeViewModel(SavedStateHandle())

        viewModel.effects.test {
            viewModel.onIntent(HomeIntent.SeeAllDealsClicked)
            viewModel.onIntent(HomeIntent.SellerRulesClicked)
            viewModel.onIntent(HomeIntent.BuyerRulesClicked)
            viewModel.onIntent(HomeIntent.VerifyUnitClicked)

            assertEquals(HomeEffect.OpenBuy, awaitItem())
            assertEquals(HomeEffect.OpenSellerRules, awaitItem())
            assertEquals(HomeEffect.OpenBuyerRules, awaitItem())
            assertEquals(HomeEffect.OpenVerifyUnit, awaitItem())
        }
    }
}
