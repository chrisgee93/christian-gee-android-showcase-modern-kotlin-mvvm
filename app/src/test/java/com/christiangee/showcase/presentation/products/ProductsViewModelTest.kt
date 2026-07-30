package com.christiangee.showcase.presentation.products

import com.christiangee.showcase.MainDispatcherRule
import com.christiangee.showcase.domain.model.Product
import com.christiangee.showcase.domain.usecase.GetPagedProductsUseCase
import com.christiangee.showcase.domain.usecase.LogoutUseCase
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import androidx.paging.PagingData

@OptIn(ExperimentalCoroutinesApi::class)
class ProductsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val getPagedProductsUseCase = mockk<GetPagedProductsUseCase>()
    private val logoutUseCase = mockk<LogoutUseCase>(relaxed = true)

    @Test
    fun `search query updates immediately`() = runTest {
        every { getPagedProductsUseCase(any()) } returns flowOf(PagingData.empty<Product>())

        val viewModel = ProductsViewModel(getPagedProductsUseCase, logoutUseCase)
        viewModel.onSearchQueryChanged("phone")

        assertEquals("phone", viewModel.uiState.value.searchQuery)
    }

    @Test
    fun `search requests paged results after debounce delay`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        every { getPagedProductsUseCase(any()) } returns flowOf(PagingData.empty<Product>())

        val viewModel = ProductsViewModel(getPagedProductsUseCase, logoutUseCase)
        val collectJob = launch { viewModel.pagedProducts.collect { } }
        viewModel.onSearchQueryChanged("phone")

        advanceTimeBy(499)
        runCurrent()
        verify(exactly = 0) { getPagedProductsUseCase("phone") }

        advanceTimeBy(1)
        runCurrent()
        verify(exactly = 1) { getPagedProductsUseCase("phone") }
        collectJob.cancel()
    }

    @Test
    fun `toggle view mode flips grid state`() = runTest {
        every { getPagedProductsUseCase(any()) } returns flowOf(PagingData.empty<Product>())
        val viewModel = ProductsViewModel(getPagedProductsUseCase, logoutUseCase)

        assertEquals(true, viewModel.uiState.value.isGridView)
        viewModel.toggleViewMode()
        assertEquals(false, viewModel.uiState.value.isGridView)
    }

    @Test
    fun `logout marks user as logged out`() = runTest {
        every { getPagedProductsUseCase(any()) } returns flowOf(PagingData.empty<Product>())

        val viewModel = ProductsViewModel(getPagedProductsUseCase, logoutUseCase)
        viewModel.logout()
        testScheduler.advanceUntilIdle()

        assertEquals(true, viewModel.uiState.value.isLoggedOut)
        coVerify(exactly = 1) { logoutUseCase() }
    }
}
