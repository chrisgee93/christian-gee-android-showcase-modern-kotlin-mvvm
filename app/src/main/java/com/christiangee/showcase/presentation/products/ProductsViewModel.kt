package com.christiangee.showcase.presentation.products

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.christiangee.showcase.R
import com.christiangee.showcase.domain.model.Product
import com.christiangee.showcase.domain.usecase.GetProductsUseCase
import com.christiangee.showcase.domain.usecase.LogoutUseCase
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class)
@HiltViewModel
class ProductsViewModel @Inject constructor(
    private val getProductsUseCase: GetProductsUseCase,
    private val logoutUseCase: LogoutUseCase,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductsUiState())
    val uiState = _uiState.asStateFlow()

    private val searchQueries = MutableStateFlow("")
    private var allProducts: List<Product> = emptyList()

    init {
        observeSearchQueries()
        loadProducts()
    }

    private fun observeSearchQueries() {
        viewModelScope.launch {
            searchQueries
                .debounce(300)
                .distinctUntilChanged()
                .collect { query ->
                    _uiState.update {
                        it.copy(products = filterProducts(query))
                    }
                }
        }
    }

    private fun filterProducts(query: String): List<Product> {
        return if (query.isBlank()) {
            allProducts
        } else {
            allProducts.filter { product ->
                product.title.contains(query, ignoreCase = true)
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update {
            it.copy(searchQuery = query)
        }

        searchQueries.value = query
    }

    fun toggleViewMode() {
        _uiState.update {
            it.copy(isGridView = !it.isGridView)
        }
    }

    fun loadProducts(isRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !isRefresh,
                    isRefreshing = isRefresh,
                    errorMessage = null,
                    isOfflineMode = false
                )
            }

            try {
                allProducts = getProductsUseCase()

                _uiState.update {
                    it.copy(
                        products = filterProducts(it.searchQuery),
                        isLoading = false,
                        isRefreshing = false,
                        isOfflineMode = false
                    )
                }
            } catch (exception: Exception) {
                if (allProducts.isNotEmpty()) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            isOfflineMode = true,
                            errorMessage = null
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = context.getString(R.string.products_error_load_products)
                        )
                    }
                }
            }
        }
    }

    fun refreshProducts() {
        loadProducts(isRefresh = true)
    }

    fun logout() {
        viewModelScope.launch {
            logoutUseCase()
            _uiState.update {
                it.copy(isLoggedOut = true)
            }
        }
    }
}