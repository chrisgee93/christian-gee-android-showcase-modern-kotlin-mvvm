package com.christiangee.showcase.presentation.productdetails

import com.christiangee.showcase.domain.model.ProductDetails

data class ProductDetailsUiState(
    val isLoading: Boolean = false,
    val productDetails: ProductDetails? = null,
    val errorMessage: String? = null
)
