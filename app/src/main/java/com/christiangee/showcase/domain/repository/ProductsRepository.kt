package com.christiangee.showcase.domain.repository

import com.christiangee.showcase.domain.model.Product
import com.christiangee.showcase.domain.model.ProductDetails

interface ProductsRepository {
    suspend fun getProducts(): List<Product>
    suspend fun getProductDetails(productId: Int): ProductDetails
}