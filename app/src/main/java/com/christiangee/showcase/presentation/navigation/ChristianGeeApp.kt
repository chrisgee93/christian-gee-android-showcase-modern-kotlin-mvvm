package com.christiangee.showcase.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.christiangee.showcase.presentation.login.LoginRoute
import com.christiangee.showcase.presentation.products.ProductsRoute
import com.christiangee.showcase.presentation.productdetails.ProductDetailsRoute

object AppRoutes {
    const val LOGIN = "login"
    const val PRODUCTS = "products"
    const val PRODUCT_DETAILS = "productDetails"
    const val PRODUCT_ID_ARG = "productId"
    const val PRODUCT_DETAILS_PATH = "$PRODUCT_DETAILS/{$PRODUCT_ID_ARG}"

    fun productDetailsRoute(productId: Int): String {
        return "$PRODUCT_DETAILS/$productId"
    }
}

@Composable
fun ChristianGeeApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.LOGIN
    ) {
        composable(AppRoutes.LOGIN) {
            LoginRoute(
                onLoginSuccess = {
                    navController.navigate(AppRoutes.PRODUCTS) {
                        popUpTo(AppRoutes.LOGIN) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(AppRoutes.PRODUCTS) {
            ProductsRoute(
                onProductClick = { productId ->
                    navController.navigate(
                        AppRoutes.productDetailsRoute(productId)
                    )
                },
                onLogout = {
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(navController.graph.id) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(
            route = AppRoutes.PRODUCT_DETAILS_PATH,
            arguments = listOf(
                navArgument(AppRoutes.PRODUCT_ID_ARG) {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val productId = backStackEntry.arguments
                ?.getInt(AppRoutes.PRODUCT_ID_ARG) ?: -1

            ProductDetailsRoute(
                productId = productId,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}