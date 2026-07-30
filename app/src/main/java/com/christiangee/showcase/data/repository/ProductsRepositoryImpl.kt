package com.christiangee.showcase.data.repository

import androidx.paging.Pager
import androidx.paging.ExperimentalPagingApi
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.christiangee.showcase.data.local.AppDatabase
import com.christiangee.showcase.data.local.ProductDao
import com.christiangee.showcase.data.local.ProductLocalDataSource
import com.christiangee.showcase.data.mapper.toDomain
import com.christiangee.showcase.data.remote.ProductPagingSource
import com.christiangee.showcase.data.remote.ProductRemoteMediator
import com.christiangee.showcase.data.remote.ProductsApi
import com.christiangee.showcase.domain.model.Product
import com.christiangee.showcase.domain.model.ProductDetails
import com.christiangee.showcase.domain.repository.ProductsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ProductsRepositoryImpl @Inject constructor(
    private val productsApi: ProductsApi,
    private val localDataSource: ProductLocalDataSource,
    private val productDao: ProductDao,
    private val appDatabase: AppDatabase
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

    @OptIn(ExperimentalPagingApi::class)
    override fun getPagedProducts(query: String): Flow<PagingData<Product>> {
        val normalizedQuery = query.trim()
        val pagingConfig = PagingConfig(
            pageSize = 20,
            prefetchDistance = 5,
            enablePlaceholders = false,
            initialLoadSize = 20
        )

        return if (normalizedQuery.isBlank()) {
            Pager(
                config = pagingConfig,
                remoteMediator = ProductRemoteMediator(
                    productsApi = productsApi,
                    appDatabase = appDatabase,
                    pageSize = pagingConfig.pageSize
                ),
                pagingSourceFactory = {
                    productDao.getPagedProducts(normalizedQuery)
                }
            ).flow.map { pagingData ->
                pagingData.map { entity -> entity.toDomain() }
            }
        } else {
            Pager(
                config = pagingConfig,
                pagingSourceFactory = {
                    ProductPagingSource(
                        productsApi = productsApi,
                        query = normalizedQuery
                    )
                }
            ).flow
        }
    }

    override suspend fun getProductDetails(productId: Int): ProductDetails {
        return productsApi.getProductById(productId).toDomain()
    }
}