package com.christiangee.showcase.presentation.productdetails

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.christiangee.showcase.R

@Composable
fun ProductDetailsRoute(
    productId: Int,
    onBackClick: () -> Unit,
    viewModel: ProductDetailsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(productId) {
        viewModel.loadProduct(productId)
    }

    ProductDetailsScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onRetry = { viewModel.loadProduct(productId) }
    )
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun ProductDetailsScreen(
    uiState: ProductDetailsUiState,
    onBackClick: () -> Unit,
    onRetry: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.product_details_title)) },
                navigationIcon = {
                    TextButton(onClick = onBackClick) {
                        Text(stringResource(R.string.common_back))
                    }
                }
            )
        }
    ) { paddingValues ->
        when {
            uiState.isLoading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(48.dp))
                }
            }

            uiState.errorMessage != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = uiState.errorMessage,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onRetry) {
                        Text(stringResource(R.string.common_retry))
                    }
                }
            }

            uiState.productDetails != null -> {
                val product = uiState.productDetails
                val scrollState = rememberScrollState()
                var contentVisible by remember(product.id) { mutableStateOf(false) }
                val imageHeight by animateDpAsState(
                    targetValue = if (contentVisible) 260.dp else 220.dp,
                    animationSpec = tween(durationMillis = 420),
                    label = "details_image_height"
                )

                LaunchedEffect(product.id) {
                    contentVisible = true
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp)
                        .verticalScroll(scrollState)
                ) {
                    AnimatedVisibility(
                        visible = contentVisible,
                        enter = fadeIn(animationSpec = tween(durationMillis = 280)) +
                            expandVertically(animationSpec = tween(durationMillis = 360)),
                        label = "details_image_reveal"
                    ) {
                        AsyncImage(
                            model = product.thumbnailUrl,
                            contentDescription = product.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(imageHeight)
                                .graphicsLayer {
                                    translationY = -(scrollState.value * 0.15f).coerceAtMost(40f)
                                },
                            contentScale = ContentScale.Crop
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    StaggeredReveal(
                        visible = contentVisible,
                        delayMillis = 40
                    ) {
                        Text(
                            text = product.title,
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    StaggeredReveal(
                        visible = contentVisible,
                        delayMillis = 90
                    ) {
                        Text(
                            text = product.description,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(16.dp))

                    val infoRows = listOf(
                        stringResource(R.string.product_details_label_price) to
                            stringResource(R.string.product_details_price_value, product.price),
                        stringResource(R.string.product_details_label_rating) to product.rating.toString(),
                        stringResource(R.string.product_details_label_stock) to product.stock.toString(),
                        stringResource(R.string.product_details_label_brand) to product.brand,
                        stringResource(R.string.product_details_label_category) to product.category,
                        stringResource(R.string.product_details_label_discount) to
                            stringResource(
                                R.string.product_details_discount_value,
                                product.discountPercentage
                            )
                    )

                    infoRows.forEachIndexed { index, (label, value) ->
                        StaggeredReveal(
                            visible = contentVisible,
                            delayMillis = 130 + (index * 45)
                        ) {
                            ProductInfoRow(
                                label = label,
                                value = value
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StaggeredReveal(
    visible: Boolean,
    delayMillis: Int,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(
            animationSpec = tween(
                durationMillis = 240,
                delayMillis = delayMillis
            )
        ) + slideInVertically(
            initialOffsetY = { height -> height / 4 },
            animationSpec = tween(
                durationMillis = 280,
                delayMillis = delayMillis
            )
        ),
        label = "details_staggered_reveal"
    ) {
        content()
    }
}

@Composable
private fun ProductInfoRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
