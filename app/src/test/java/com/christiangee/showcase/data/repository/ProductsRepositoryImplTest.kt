package com.christiangee.showcase.data.repository

import com.christiangee.showcase.data.local.AppDatabase
import com.christiangee.showcase.data.local.ProductDao
import com.christiangee.showcase.data.local.ProductLocalDataSource
import com.christiangee.showcase.data.remote.ProductsApi
import com.christiangee.showcase.data.remote.dto.ProductDto
import com.christiangee.showcase.data.remote.dto.ProductDetailsDto
import com.christiangee.showcase.data.remote.dto.ProductsResponseDto
import com.christiangee.showcase.domain.model.Product
import com.christiangee.showcase.domain.model.ProductDetails
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class ProductsRepositoryImplTest {

    private val productsApi = mockk<ProductsApi>()
    private val localDataSource = mockk<ProductLocalDataSource>(relaxed = true)
    private val productDao = mockk<ProductDao>(relaxed = true)
    private val appDatabase = mockk<AppDatabase>(relaxed = true)

    private val repository = ProductsRepositoryImpl(
        productsApi = productsApi,
        localDataSource = localDataSource,
        productDao = productDao,
        appDatabase = appDatabase
    )

    @Test
    fun `returns remote products and caches them when api succeeds`() = kotlinx.coroutines.test.runTest {
        val response = ProductsResponseDto(
            products = listOf(
                ProductDto(
                    id = 1,
                    title = "Phone",
                    thumbnail = "https://example.com/phone.jpg"
                )
            )
        )
        val expected = listOf(
            Product(
                id = 1,
                title = "Phone",
                thumbnailUrl = "https://example.com/phone.jpg"
            )
        )
        coEvery { productsApi.getProducts(any(), any(), any()) } returns response

        val result = repository.getProducts()

        assertEquals(expected, result)
        coVerify(exactly = 1) { localDataSource.saveProducts(expected) }
        coVerify(exactly = 0) { localDataSource.getCachedProducts() }
    }

    @Test
    fun `returns cached products when api fails`() = kotlinx.coroutines.test.runTest {
        val cachedProducts = listOf(
            Product(
                id = 2,
                title = "Laptop",
                thumbnailUrl = "https://example.com/laptop.jpg"
            )
        )
        coEvery { productsApi.getProducts(any(), any(), any()) } throws IOException("offline")
        coEvery { localDataSource.getCachedProducts() } returns cachedProducts

        val result = repository.getProducts()

        assertEquals(cachedProducts, result)
        coVerify(exactly = 1) { localDataSource.getCachedProducts() }
        coVerify(exactly = 0) { localDataSource.saveProducts(any()) }
    }

    @Test
    fun `returns empty list when api fails and cache is empty`() = kotlinx.coroutines.test.runTest {
        coEvery { productsApi.getProducts(any(), any(), any()) } throws IOException("offline")
        coEvery { localDataSource.getCachedProducts() } returns emptyList()

        val result = repository.getProducts()

        assertEquals(emptyList<Product>(), result)
        coVerify(exactly = 1) { localDataSource.getCachedProducts() }
    }

    @Test
    fun `returns mapped product details`() = kotlinx.coroutines.test.runTest {
        val dto = ProductDetailsDto(
            id = 1,
            title = "Phone",
            description = "A premium smartphone",
            category = "smartphones",
            brand = "ExampleBrand",
            price = 999.99,
            discountPercentage = 10.0,
            rating = 4.8,
            stock = 17,
            thumbnail = "https://example.com/phone.jpg",
            images = listOf("https://example.com/phone-1.jpg")
        )
        val expected = ProductDetails(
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
        coEvery { productsApi.getProductById(1) } returns dto

        val result = repository.getProductDetails(1)

        assertEquals(expected, result)
    }
}
