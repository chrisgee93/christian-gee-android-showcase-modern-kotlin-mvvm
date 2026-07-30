package com.christiangee.showcase.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.christiangee.showcase.data.local.ProductLocalDataSource
import com.christiangee.showcase.data.mapper.toDomain
import com.christiangee.showcase.data.remote.ProductPagingSource
import com.christiangee.showcase.data.remote.ProductsApi
import com.christiangee.showcase.domain.model.Product
import com.christiangee.showcase.domain.model.ProductDetails
import com.christiangee.showcase.domain.repository.ProductsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ProductsRepositoryImpl @Inject constructor(
    private val productsApi: ProductsApi,
    private val localDataSource: ProductLocalDataSource
) : ProductsRepository {

    override suspend fun getProducts(): List<Product> {
        return try {
            val remoteProducts = productsApi
                .getProducts(limit = 100, skip = 0)
                .products
                .map { productDto -> productDto.toDomain() }
            
            localDataSource.saveProducts(remoteProducts)
            remoteProducts
        } catch (e: Exception) {
            localDataSource.getCachedProducts()
        }
    }

    override fun getPagedProducts(query: String): Flow<PagingData<Product>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                prefetchDistance = 5,
                enablePlaceholders = false,
                initialLoadSize = 20
            ),
            pagingSourceFactory = {
                ProductPagingSource(
                    productsApi = productsApi,
                    query = query.trim()
                )
            }
        ).flow
    }

    override suspend fun getProductDetails(productId: Int): ProductDetails {
        return productsApi.getProductById(productId).toDomain()
    }
}