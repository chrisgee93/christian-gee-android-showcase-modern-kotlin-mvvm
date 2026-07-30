package com.christiangee.showcase.data.remote

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.christiangee.showcase.data.mapper.toDomain
import com.christiangee.showcase.domain.model.Product

private const val PRODUCTS_STARTING_SKIP = 0

class ProductPagingSource(
    private val productsApi: ProductsApi,
    private val query: String
) : PagingSource<Int, Product>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Product> {
        val skip = params.key ?: PRODUCTS_STARTING_SKIP
        val loadSize = params.loadSize

        return try {
            val response = if (query.isBlank()) {
                productsApi.getProducts(
                    limit = loadSize,
                    skip = skip
                )
            } else {
                productsApi.searchProducts(
                    query = query,
                    limit = loadSize,
                    skip = skip
                )
            }

            val mappedProducts = response.products.map { dto -> dto.toDomain() }
            val nextSkip = skip + mappedProducts.size
            val hasMoreItems = nextSkip < response.total

            LoadResult.Page(
                data = mappedProducts,
                prevKey = if (skip == PRODUCTS_STARTING_SKIP) null else (skip - loadSize).coerceAtLeast(0),
                nextKey = if (hasMoreItems) nextSkip else null
            )
        } catch (exception: Exception) {
            LoadResult.Error(exception)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Product>): Int? {
        val anchorPosition = state.anchorPosition ?: return null
        val anchorPage = state.closestPageToPosition(anchorPosition) ?: return null

        return anchorPage.prevKey?.plus(state.config.pageSize)
            ?: anchorPage.nextKey?.minus(state.config.pageSize)
    }
}
