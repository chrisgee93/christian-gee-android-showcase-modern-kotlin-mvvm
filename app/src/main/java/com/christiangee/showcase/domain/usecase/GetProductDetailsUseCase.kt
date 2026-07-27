package com.christiangee.showcase.domain.usecase

import com.christiangee.showcase.domain.model.ProductDetails
import com.christiangee.showcase.domain.repository.ProductsRepository
import javax.inject.Inject

class GetProductDetailsUseCase @Inject constructor(
    private val productsRepository: ProductsRepository
) {
    suspend operator fun invoke(productId: Int): ProductDetails {
        return productsRepository.getProductDetails(productId)
    }
}
