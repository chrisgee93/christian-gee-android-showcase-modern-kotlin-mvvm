package com.christiangee.showcase.domain.usecase

import com.christiangee.showcase.domain.model.Product
import com.christiangee.showcase.domain.repository.ProductsRepository
import javax.inject.Inject

class GetProductsUseCase @Inject constructor(
    private val productsRepository: ProductsRepository
) {
    suspend operator fun invoke(): List<Product> {
        return productsRepository.getProducts()
    }
}