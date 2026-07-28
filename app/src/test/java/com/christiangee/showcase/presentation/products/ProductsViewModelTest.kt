package com.christiangee.showcase.presentation.products

import android.content.Context
import com.christiangee.showcase.MainDispatcherRule
import com.christiangee.showcase.R
import com.christiangee.showcase.domain.model.Product
import com.christiangee.showcase.domain.usecase.GetProductsUseCase
import com.christiangee.showcase.domain.usecase.LogoutUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class ProductsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val getProductsUseCase = mockk<GetProductsUseCase>()
    private val logoutUseCase = mockk<LogoutUseCase>(relaxed = true)
    private val context = mockk<Context> {
        every { getString(R.string.products_error_load_products) } returns "Unable to load products. Please check your connection."
    }

    @Test
    fun `loads products successfully`() = runTest {
        val products = listOf(
            Product(
                id = 1,
                title = "Phone",
                thumbnailUrl = "https://example.com/phone.jpg"
            )
        )

        coEvery { getProductsUseCase() } returns products

        val viewModel = ProductsViewModel(getProductsUseCase, logoutUseCase, context)

        val state = viewModel.uiState.value

        assertEquals(products, state.products)
        assertFalse(state.isLoading)
        assertEquals(null, state.errorMessage)
    }

    @Test
    fun `shows an error when loading products fails`() = runTest {
        coEvery { getProductsUseCase() } throws IOException()

        val viewModel = ProductsViewModel(getProductsUseCase, logoutUseCase, context)

        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun `search filters products after debounce delay`() = runTest {
        // Use this test's virtual clock for the ViewModel's viewModelScope.
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))

        val products = listOf(
            Product(
                id = 1,
                title = "Phone",
                thumbnailUrl = "https://example.com/phone.jpg"
            ),
            Product(
                id = 2,
                title = "Laptop",
                thumbnailUrl = "https://example.com/laptop.jpg"
            )
        )

        coEvery { getProductsUseCase() } returns products

        val viewModel = ProductsViewModel(getProductsUseCase, logoutUseCase, context)

        // Finish the ViewModel's initial product load.
        testScheduler.advanceUntilIdle()

        viewModel.onSearchQueryChanged("phone")

        // The text field state changes immediately...
        assertEquals("phone", viewModel.uiState.value.searchQuery)

        // ...but the list is not filtered before 500 ms.
        advanceTimeBy(499)
        runCurrent()
        assertEquals(products, viewModel.uiState.value.products)

        // At 500 ms, the debounced query filters the list.
        advanceTimeBy(1)
        runCurrent()

        assertEquals(
            listOf(products.first()),
            viewModel.uiState.value.products
        )
    }

    @Test
    fun refreshRequestsProductsAgain() = runTest {
        val products = listOf(
            Product(
                id = 1,
                title = "Phone",
                thumbnailUrl = "https://example.com/phone.jpg"
            )
        )

        coEvery { getProductsUseCase() } returns products

        val viewModel = ProductsViewModel(getProductsUseCase, logoutUseCase, context)

        // Initial load from the ViewModel init block.
        coVerify(exactly = 1) {
            getProductsUseCase()
        }

        viewModel.refreshProducts()

        // Pull-to-refresh triggers another request.
        coVerify(exactly = 2) {
            getProductsUseCase()
        }
    }

    @Test
    fun `logout marks user as logged out`() = runTest {
        coEvery { getProductsUseCase() } returns emptyList()

        val viewModel = ProductsViewModel(getProductsUseCase, logoutUseCase, context)
        viewModel.logout()
        testScheduler.advanceUntilIdle()

        assertEquals(true, viewModel.uiState.value.isLoggedOut)
        coVerify(exactly = 1) { logoutUseCase() }
    }
}