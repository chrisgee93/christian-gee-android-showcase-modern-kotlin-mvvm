package com.christiangee.showcase.presentation.products

import com.christiangee.showcase.domain.model.Product

data class ProductsUiState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val isOfflineMode: Boolean = false,
    val isGridView: Boolean = true,
    val isLoggedOut: Boolean = false
)
