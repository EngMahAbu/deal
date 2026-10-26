package com.korashigroup.deal.core.ui

import app.cash.turbine.test
import com.korashigroup.deal.core.testing.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MviViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private data class CounterState(val count: Int = 0)

    private sealed interface CounterIntent {
        data object Increment : CounterIntent

        data object Submit : CounterIntent
    }

    private sealed interface CounterEffect {
        data class Submitted(val count: Int) : CounterEffect
    }

    private class CounterViewModel :
        MviViewModel<CounterState, CounterIntent, CounterEffect>(CounterState()) {
        override fun onIntent(intent: CounterIntent) {
            when (intent) {
                CounterIntent.Increment -> setState { copy(count = count + 1) }
                CounterIntent.Submit -> sendEffect(CounterEffect.Submitted(currentState.count))
            }
        }
    }

    @Test
    fun `starts with the initial state`() {
        assertEquals(CounterState(0), CounterViewModel().state.value)
    }

    @Test
    fun `intents reduce the state`() = runTest {
        val viewModel = CounterViewModel()

        viewModel.state.test {
            assertEquals(CounterState(0), awaitItem())
            viewModel.onIntent(CounterIntent.Increment)
            assertEquals(CounterState(1), awaitItem())
            viewModel.onIntent(CounterIntent.Increment)
            assertEquals(CounterState(2), awaitItem())
        }
    }

    @Test
    fun `effects sent before anyone collects are delivered once`() = runTest {
        val viewModel = CounterViewModel()
        viewModel.onIntent(CounterIntent.Increment)
        viewModel.onIntent(CounterIntent.Submit)

        viewModel.effects.test {
            assertEquals(CounterEffect.Submitted(1), awaitItem())
            expectNoEvents()
        }
        // A second collector must not see the same effect again.
        viewModel.effects.test { expectNoEvents() }
    }
}
