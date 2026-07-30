package com.christiangee.showcase.presentation.products

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import coil3.compose.AsyncImage
import com.christiangee.showcase.R
import com.christiangee.showcase.domain.model.Product
import kotlinx.coroutines.delay

@Composable
fun ProductsRoute(
    onProductClick: (Int) -> Unit,
    onLogout: () -> Unit,
    viewModel: ProductsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pagedProducts = viewModel.pagedProducts.collectAsLazyPagingItems()

    LaunchedEffect(uiState.isLoggedOut) {
        if (uiState.isLoggedOut) {
            onLogout()
        }
    }

    ProductsScreen(
        uiState = uiState,
        products = pagedProducts,
        onSearchQueryChanged = viewModel::onSearchQueryChanged,
        onToggleViewMode = viewModel::toggleViewMode,
        onLogoutConfirmed = viewModel::logout,
        onProductClick = onProductClick
    )
}

@Composable
fun ProductsScreen(
    uiState: ProductsUiState,
    products: LazyPagingItems<Product>,
    onSearchQueryChanged: (String) -> Unit,
    onToggleViewMode: () -> Unit,
    onLogoutConfirmed: () -> Unit,
    onProductClick: (Int) -> Unit
) {
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }
    val logoutA11yDescription = stringResource(R.string.products_a11y_logout_button)
    val toggleLayoutA11yDescription = if (uiState.isGridView) {
        stringResource(R.string.products_a11y_toggle_layout_to_list)
    } else {
        stringResource(R.string.products_a11y_toggle_layout_to_grid)
    }
    val loadingProductsA11yDescription = stringResource(R.string.products_a11y_loading_products)
    val logoutButtonInteractionSource = remember { MutableInteractionSource() }
    val toggleViewButtonInteractionSource = remember { MutableInteractionSource() }
    val isLogoutButtonPressed by logoutButtonInteractionSource.collectIsPressedAsState()
    val isToggleViewButtonPressed by toggleViewButtonInteractionSource.collectIsPressedAsState()
    val logoutButtonScale by animateFloatAsState(
        targetValue = if (isLogoutButtonPressed) 0.97f else 1f,
        animationSpec = tween(durationMillis = 90),
        label = "logout_button_scale"
    )
    val toggleViewButtonScale by animateFloatAsState(
        targetValue = if (isToggleViewButtonPressed) 0.97f else 1f,
        animationSpec = tween(durationMillis = 90),
        label = "toggle_view_button_scale"
    )

    val refreshState = products.loadState.refresh
    val isInitialLoading = refreshState is LoadState.Loading && products.itemCount == 0
    val isInitialError = refreshState is LoadState.Error && products.itemCount == 0
    val isOfflineMode = refreshState is LoadState.Error && products.itemCount > 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.products_title),
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineMedium
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(
                    onClick = { showLogoutDialog = true },
                    interactionSource = logoutButtonInteractionSource,
                    modifier = Modifier.graphicsLayer {
                        scaleX = logoutButtonScale
                        scaleY = logoutButtonScale
                    }.semantics {
                        contentDescription = logoutA11yDescription
                    }
                ) {
                    Text(stringResource(R.string.products_logout))
                }

                FilledTonalButton(
                    onClick = onToggleViewMode,
                    interactionSource = toggleViewButtonInteractionSource,
                    modifier = Modifier.graphicsLayer {
                        scaleX = toggleViewButtonScale
                        scaleY = toggleViewButtonScale
                    }.semantics {
                        contentDescription = toggleLayoutA11yDescription
                    }
                ) {
                    Text(
                        text = if (uiState.isGridView) {
                            stringResource(R.string.products_list_view)
                        } else {
                            stringResource(R.string.products_grid_view)
                        }
                    )
                }
            }
        }

        if (showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { showLogoutDialog = false },
                title = { Text(stringResource(R.string.products_logout_title)) },
                text = { Text(stringResource(R.string.products_logout_confirm_message)) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showLogoutDialog = false
                            onLogoutConfirmed()
                        }
                    ) {
                        Text(stringResource(R.string.products_logout_confirm_button))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showLogoutDialog = false }) {
                        Text(stringResource(R.string.common_cancel))
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.products_search_products)) },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (isOfflineMode) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.products_offline_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.products_offline_cached_data),
                        style = MaterialTheme.typography.bodySmall,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when {
                isInitialLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(48.dp)
                            .align(Alignment.Center)
                            .semantics {
                                contentDescription = loadingProductsA11yDescription
                            }
                    )
                }

                isInitialError -> {
                    ErrorContent(
                        message = refreshState.error.localizedMessage
                            ?: stringResource(R.string.products_error_load_products),
                        onRetry = { products.retry() },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                products.itemCount == 0 -> {
                    Text(
                        text = stringResource(R.string.products_empty_state),
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    AnimatedContent(
                        targetState = uiState.isGridView,
                        transitionSpec = {
                            (
                                fadeIn(animationSpec = tween(220)) +
                                    scaleIn(
                                        initialScale = 0.98f,
                                        animationSpec = tween(220)
                                    )
                                ).togetherWith(
                                fadeOut(animationSpec = tween(120)) +
                                    scaleOut(
                                        targetScale = 0.98f,
                                        animationSpec = tween(120)
                                    )
                            )
                        },
                        label = "product_layout_transition"
                    ) { gridView ->
                        ProductsGrid(
                            products = products,
                            onRefresh = { products.refresh() },
                            isGridView = gridView,
                            onProductClick = onProductClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorContent(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = onRetry) {
            Text(stringResource(R.string.common_retry))
        }
    }
}

@Composable
private fun ProductsGrid(
    products: LazyPagingItems<Product>,
    onRefresh: () -> Unit,
    isGridView: Boolean,
    onProductClick: (Int) -> Unit
) {
    val gridState = rememberLazyGridState()
    val animatedProductIds = remember { mutableStateMapOf<Int, Boolean>() }
    val loadingMoreProductsA11yDescription =
        stringResource(R.string.products_a11y_loading_more_products)
    val refreshState = products.loadState.refresh
    var isPullRefreshInProgress by remember { mutableStateOf(false) }
    val isAtAbsoluteTop = gridState.firstVisibleItemIndex == 0 &&
        gridState.firstVisibleItemScrollOffset == 0

    LaunchedEffect(refreshState) {
        if (refreshState !is LoadState.Loading) {
            isPullRefreshInProgress = false
        }
    }

    PullToRefreshBox(
        isRefreshing = isPullRefreshInProgress,
        onRefresh = {
            if (isAtAbsoluteTop) {
                isPullRefreshInProgress = true
                onRefresh()
            }
        },
        modifier = Modifier.fillMaxSize()
    ) {
        val spanCount = if (isGridView) 2 else 1

        LazyVerticalGrid(
            columns = GridCells.Fixed(spanCount),
            state = gridState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                count = products.itemCount,
                key = products.itemKey { product -> product.id }
            ) { index ->
                val product = products[index] ?: return@items

                AnimatedProductCard(
                    index = index,
                    shouldAnimate = animatedProductIds[product.id] != true,
                    product = product,
                    isGridView = isGridView,
                    onProductClick = onProductClick,
                    onAnimationCompleted = {
                        animatedProductIds[product.id] = true
                    }
                )
            }

            if (products.loadState.append is LoadState.Loading) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(28.dp)
                                .semantics {
                                    contentDescription = loadingMoreProductsA11yDescription
                                }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedProductCard(
    index: Int,
    shouldAnimate: Boolean,
    product: Product,
    isGridView: Boolean,
    onProductClick: (Int) -> Unit,
    onAnimationCompleted: () -> Unit
) {
    if (!shouldAnimate) {
        ProductCard(
            product = product,
            isGridView = isGridView,
            onProductClick = onProductClick
        )
        return
    }

    var isVisible by remember(product.id) { mutableStateOf(false) }
    val entranceDelayMillis = index.coerceAtMost(10) * 35

    LaunchedEffect(product.id) {
        delay(entranceDelayMillis.toLong())
        isVisible = true
        onAnimationCompleted()
    }

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(animationSpec = tween(durationMillis = 260, delayMillis = entranceDelayMillis)) +
            slideInVertically(
                initialOffsetY = { height -> height / 5 },
                animationSpec = tween(durationMillis = 260, delayMillis = entranceDelayMillis)
            ) +
            scaleIn(
                initialScale = 0.96f,
                animationSpec = tween(durationMillis = 260, delayMillis = entranceDelayMillis)
            ),
        label = "product_card_entrance"
    ) {
        ProductCard(
            product = product,
            isGridView = isGridView,
            onProductClick = onProductClick
        )
    }
}

@Composable
private fun ProductCard(
    product: Product,
    isGridView: Boolean,
    onProductClick: (Int) -> Unit
) {
    val cardInteractionSource = remember { MutableInteractionSource() }
    val isCardPressed by cardInteractionSource.collectIsPressedAsState()
    val cardScale by animateFloatAsState(
        targetValue = if (isCardPressed) 0.98f else 1f,
        animationSpec = tween(durationMillis = 90),
        label = "product_card_scale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}")
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            }
            .clickable(
                interactionSource = cardInteractionSource,
                indication = LocalIndication.current,
                role = Role.Button,
                onClickLabel = stringResource(R.string.products_a11y_open_product, product.title)
            ) {
                onProductClick(product.id)
            }
    ) {
        if (isGridView) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                AsyncImage(
                    model = product.thumbnailUrl,
                    contentDescription = product.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = product.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = product.thumbnailUrl,
                    contentDescription = product.title,
                    modifier = Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = product.title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
