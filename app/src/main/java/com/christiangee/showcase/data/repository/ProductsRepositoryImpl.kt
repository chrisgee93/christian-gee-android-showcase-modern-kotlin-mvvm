package com.christiangee.showcase.data.repository

import com.christiangee.showcase.data.local.ProductLocalDataSource
import com.christiangee.showcase.data.mapper.toDomain
import com.christiangee.showcase.data.remote.ProductsApi
import com.christiangee.showcase.domain.model.Product
import com.christiangee.showcase.domain.model.ProductDetails
import com.christiangee.showcase.domain.repository.ProductsRepository
import javax.inject.Inject

class ProductsRepositoryImpl @Inject constructor(
    private val productsApi: ProductsApi,
    private val localDataSource: ProductLocalDataSource
) : ProductsRepository {

    override suspend fun getProducts(): List<Product> {
        return try {
            val remoteProducts = productsApi
                .getProducts()
                .products
                .map { productDto -> productDto.toDomain() }
            
            localDataSource.saveProducts(remoteProducts)
            remoteProducts
        } catch (e: Exception) {
            localDataSource.getCachedProducts()
        }
    }

    override suspend fun getProductDetails(productId: Int): ProductDetails {
        return productsApi.getProductById(productId).toDomain()
    }
}