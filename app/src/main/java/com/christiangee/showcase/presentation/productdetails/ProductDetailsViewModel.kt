package com.christiangee.showcase.presentation.productdetails

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.christiangee.showcase.R
import com.christiangee.showcase.domain.usecase.GetProductDetailsUseCase
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductDetailsViewModel @Inject constructor(
    private val getProductDetailsUseCase: GetProductDetailsUseCase,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductDetailsUiState())
    val uiState = _uiState.asStateFlow()

    private var loadedProductId: Int? = null

    fun loadProduct(productId: Int) {
        if (productId <= 0) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = context.getString(R.string.product_details_error_invalid)
                )
            }
            return
        }

        if (loadedProductId == productId) return
        loadedProductId = productId

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                val details = getProductDetailsUseCase(productId)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        productDetails = details
                    )
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = context.getString(R.string.product_details_error_load)
                    )
                }
            }
        }
    }
}
