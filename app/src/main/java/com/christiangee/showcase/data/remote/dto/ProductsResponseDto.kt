package com.christiangee.showcase.data.remote.dto

data class ProductsResponseDto(
    val products: List<ProductDto>,
    val total: Int = 0,
    val skip: Int = 0,
    val limit: Int = 0
)
