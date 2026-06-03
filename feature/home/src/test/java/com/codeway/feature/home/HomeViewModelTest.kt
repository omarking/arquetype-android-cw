package com.codeway.feature.home

import com.codeway.core.common.test.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `initial state should start loading`() = runTest {
        val viewModel = HomeViewModel()
        assertTrue(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `after loading should have items`() = runTest {
        val viewModel = HomeViewModel()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.items.isNotEmpty())
        assertEquals(10, state.items.size)
    }

    @Test
    fun `refresh should toggle isRefreshing`() = runTest {
        val viewModel = HomeViewModel()
        advanceUntilIdle()

        viewModel.onEvent(HomeEvent.Refresh)
        assertTrue(viewModel.uiState.value.isRefreshing)

        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isRefreshing)
    }

    @Test
    fun `items should have correct format`() = runTest {
        val viewModel = HomeViewModel()
        advanceUntilIdle()

        val firstItem = viewModel.uiState.value.items.first()
        assertEquals("0", firstItem.id)
        assertEquals("Elemento 1", firstItem.title)
        assertTrue(firstItem.subtitle.contains("Descripción"))
    }
}
