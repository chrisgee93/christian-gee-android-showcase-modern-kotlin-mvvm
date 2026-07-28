package com.christiangee.showcase.presentation.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.navigation.NavBackStackEntry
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
        startDestination = AppRoutes.LOGIN,
        enterTransition = {
            when (targetState.baseRoute()) {
                AppRoutes.PRODUCTS,
                AppRoutes.PRODUCT_DETAILS -> {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(280)
                    ) + fadeIn(animationSpec = tween(220))
                }

                else -> fadeIn(animationSpec = tween(220))
            }
        },
        exitTransition = {
            when (targetState.baseRoute()) {
                AppRoutes.LOGIN -> {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(220)
                    ) + fadeOut(animationSpec = tween(150))
                }

                else -> {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(220)
                    ) + fadeOut(animationSpec = tween(150))
                }
            }
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(260)
            ) + fadeIn(animationSpec = tween(200))
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(220)
            ) + fadeOut(animationSpec = tween(140))
        }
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

private fun NavBackStackEntry.baseRoute(): String? {
    return destination.route?.substringBefore("/")?.substringBefore("?")
}