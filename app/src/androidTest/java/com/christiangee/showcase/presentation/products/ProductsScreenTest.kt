package com.christiangee.showcase.presentation.products

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.christiangee.showcase.domain.model.Product
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProductsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun togglesProductLayoutBetweenGridAndList() {
        val products = listOf(
            Product(1, "Phone", "https://example.com/phone.jpg"),
            Product(2, "Laptop", "https://example.com/laptop.jpg")
        )

        var uiState by mutableStateOf(ProductsUiState())
        val productsFlow = flowOf(PagingData.from(products))

        composeTestRule.setContent {
            val pagingItems = productsFlow.collectAsLazyPagingItems()
            MaterialTheme {
                ProductsScreen(
                    uiState = uiState,
                    products = pagingItems,
                    onSearchQueryChanged = {},
                    onToggleViewMode = {
                        uiState = uiState.copy(isGridView = !uiState.isGridView)
                    },
                    onLogoutConfirmed = {},
                    onProductClick = {}
                )
            }
        }

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeTestRule.onNodeWithTag("product_card_1").fetchSemanticsNode()
                composeTestRule.onNodeWithTag("product_card_2").fetchSemanticsNode()
            }.isSuccess
        }

        // In grid view, the two cards are side-by-side.
        val firstCardGridBounds = composeTestRule
            .onNodeWithTag(
                "product_card_1"
            )
            .fetchSemanticsNode()
            .boundsInRoot

        val secondCardGridBounds = composeTestRule
            .onNodeWithTag(
                "product_card_2"
            )
            .fetchSemanticsNode()
            .boundsInRoot

        assertEquals(
            firstCardGridBounds.top,
            secondCardGridBounds.top,
            1f
        )

        composeTestRule
            .onNodeWithText("List view")
            .assertIsDisplayed()
            .performClick()

        composeTestRule.waitForIdle()

        // In list view, the second card is below the first.
        val firstCardListBounds = composeTestRule
            .onNodeWithTag("product_card_1")
            .fetchSemanticsNode()
            .boundsInRoot

        val secondCardListBounds = composeTestRule
            .onNodeWithTag("product_card_2")
            .fetchSemanticsNode()
            .boundsInRoot

        assertTrue(secondCardListBounds.top > firstCardListBounds.top)
    }
}