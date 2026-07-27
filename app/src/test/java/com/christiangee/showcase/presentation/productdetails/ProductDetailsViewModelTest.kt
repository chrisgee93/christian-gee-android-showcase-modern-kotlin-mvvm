package com.christiangee.showcase.presentation.productdetails

import android.content.Context
import com.christiangee.showcase.MainDispatcherRule
import com.christiangee.showcase.R
import com.christiangee.showcase.domain.model.ProductDetails
import com.christiangee.showcase.domain.usecase.GetProductDetailsUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class ProductDetailsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val getProductDetailsUseCase = mockk<GetProductDetailsUseCase>()
    private val context = mockk<Context> {
        every { getString(R.string.product_details_error_invalid) } returns "Invalid product selected."
        every { getString(R.string.product_details_error_load) } returns "Unable to load product details."
    }

    @Test
    fun `loads product details successfully`() = kotlinx.coroutines.test.runTest {
        val details = ProductDetails(
            id = 1,
            title = "Phone",
            description = "A premium smartphone",
            category = "smartphones",
            brand = "ExampleBrand",
            price = 999.99,
            discountPercentage = 10.0,
            rating = 4.8,
            stock = 17,
            thumbnailUrl = "https://example.com/phone.jpg",
            imageUrls = listOf("https://example.com/phone-1.jpg")
        )
        coEvery { getProductDetailsUseCase(1) } returns details

        val viewModel = ProductDetailsViewModel(getProductDetailsUseCase, context)
        viewModel.loadProduct(1)

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(details, state.productDetails)
        assertEquals(null, state.errorMessage)
    }

    @Test
    fun `shows error when loading product details fails`() = kotlinx.coroutines.test.runTest {
        coEvery { getProductDetailsUseCase(1) } throws IOException()

        val viewModel = ProductDetailsViewModel(getProductDetailsUseCase, context)
        viewModel.loadProduct(1)

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNotNull(state.errorMessage)
    }
}
