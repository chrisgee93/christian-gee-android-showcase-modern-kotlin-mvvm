package com.christiangee.showcase.data.remote

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.christiangee.showcase.data.local.AppDatabase
import com.christiangee.showcase.data.local.ProductEntity
import com.christiangee.showcase.data.local.ProductRemoteKey

private const val FIRST_SKIP = 0
private const val DEFAULT_QUERY = ""

@OptIn(ExperimentalPagingApi::class)
class ProductRemoteMediator(
    private val productsApi: ProductsApi,
    private val appDatabase: AppDatabase,
    private val pageSize: Int
) : RemoteMediator<Int, ProductEntity>() {

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, ProductEntity>
    ): MediatorResult {
        val skip = when (loadType) {
            LoadType.REFRESH -> FIRST_SKIP
            LoadType.PREPEND -> return MediatorResult.Success(endOfPaginationReached = true)
            LoadType.APPEND -> {
                val remoteKey = appDatabase.productRemoteKeyDao().getRemoteKey(DEFAULT_QUERY)
                remoteKey?.nextSkip ?: return MediatorResult.Success(endOfPaginationReached = true)
            }
        }

        return try {
            val response = productsApi.getProducts(
                limit = pageSize,
                skip = skip
            )
            val products = response.products
            val nextSkip = if (skip + products.size >= response.total) null else skip + products.size
            val mappedEntities = products.mapIndexed { index, productDto ->
                ProductEntity(
                    id = productDto.id,
                    title = productDto.title,
                    thumbnailUrl = productDto.thumbnail,
                    remoteIndex = skip + index
                )
            }

            appDatabase.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    appDatabase.productDao().clearProducts()
                    appDatabase.productRemoteKeyDao().deleteRemoteKey(DEFAULT_QUERY)
                }
                appDatabase.productDao().insertProducts(mappedEntities)
                appDatabase.productRemoteKeyDao().upsertRemoteKey(
                    ProductRemoteKey(
                        query = DEFAULT_QUERY,
                        nextSkip = nextSkip
                    )
                )
            }

            MediatorResult.Success(endOfPaginationReached = nextSkip == null)
        } catch (exception: Exception) {
            MediatorResult.Error(exception)
        }
    }
}
