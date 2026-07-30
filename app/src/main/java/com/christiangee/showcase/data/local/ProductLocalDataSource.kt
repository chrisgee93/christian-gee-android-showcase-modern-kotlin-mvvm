package com.christiangee.showcase.data.local

import com.christiangee.showcase.domain.model.Product
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ProductLocalDataSource @Inject constructor(
    private val productDao: ProductDao
) {
    suspend fun saveProducts(products: List<Product>) {
        withContext(Dispatchers.IO) {
            val entities = products.mapIndexed { index, product ->
                ProductEntity(
                    id = product.id,
                    title = product.title,
                    thumbnailUrl = product.thumbnailUrl,
                    remoteIndex = index
                )
            }
            productDao.insertProducts(entities)
        }
    }

    suspend fun getCachedProducts(): List<Product> {
        return withContext(Dispatchers.IO) {
            productDao.getAllProducts().first().map { entity ->
                Product(
                    id = entity.id,
                    title = entity.title,
                    thumbnailUrl = entity.thumbnailUrl
                )
            }
        }
    }

    suspend fun clearCache() {
        withContext(Dispatchers.IO) {
            productDao.clearProducts()
        }
    }
}
