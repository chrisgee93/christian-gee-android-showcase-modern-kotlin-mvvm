package com.christiangee.showcase.domain.usecase

import androidx.paging.PagingData
import com.christiangee.showcase.domain.model.Product
import com.christiangee.showcase.domain.repository.ProductsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPagedProductsUseCase @Inject constructor(
    private val productsRepository: ProductsRepository
) {
    operator fun invoke(query: String): Flow<PagingData<Product>> {
        return productsRepository.getPagedProducts(query)
    }
}
