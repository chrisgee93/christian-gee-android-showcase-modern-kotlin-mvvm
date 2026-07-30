package com.christiangee.showcase.domain.repository

import androidx.paging.PagingData
import com.christiangee.showcase.domain.model.Product
import com.christiangee.showcase.domain.model.ProductDetails
import kotlinx.coroutines.flow.Flow

interface ProductsRepository {
    suspend fun getProducts(): List<Product>
    fun getPagedProducts(query: String): Flow<PagingData<Product>>
    suspend fun getProductDetails(productId: Int): ProductDetails
}