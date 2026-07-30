package com.christiangee.showcase.presentation.products

data class ProductsUiState(
    val searchQuery: String = "",
    val isGridView: Boolean = true,
    val isLoggedOut: Boolean = false
)
