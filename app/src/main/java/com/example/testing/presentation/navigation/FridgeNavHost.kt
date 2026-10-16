package com.example.testing.presentation.navigation

import androidx.compose.runtime.Composable
import com.example.testing.presentation.screens.favorite_dishes.FavoriteDishesScreen
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.testing.presentation.screens.add_edit_product.AddEditProductScreen
import com.example.testing.presentation.screens.dish_suggestions.DishSuggestionsScreen
import com.example.testing.presentation.screens.product_details.ProductDetailsScreen
import com.example.testing.presentation.screens.products.ProductsScreen
import com.example.testing.presentation.screens.shopping_list.ShoppingListScreen

@Composable
fun FridgeNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.PRODUCTS
    ) {
        composable(AppRoutes.PRODUCTS) {
            ProductsScreen(
                onOpenProductDetails = { productId ->
                    navController.navigate(AppRoutes.productDetails(productId))
                },
                onOpenAddProduct = {
                    navController.navigate(AppRoutes.addEditProduct())
                },
                onOpenShoppingList = {
                    navController.navigate(AppRoutes.SHOPPING_LIST)
                },
                onOpenFavorites = { navController.navigate(AppRoutes.FAVORITE_DISHES) },
                onOpenDishSuggestions = {
                    navController.navigate(AppRoutes.DISH_SUGGESTIONS)
                }
            )
        }

        composable(
            route = AppRoutes.PRODUCT_DETAILS,
            arguments = listOf(navArgument("productId") { type = NavType.LongType })
        ) {
            ProductDetailsScreen(
                onBack = { navController.popBackStack() },
                onEditProduct = { productId ->
                    navController.navigate(AppRoutes.addEditProduct(productId))
                }
            )
        }

        composable(
            route = AppRoutes.ADD_EDIT_PRODUCT,
            arguments = listOf(
                navArgument("productId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) {
            AddEditProductScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(AppRoutes.SHOPPING_LIST) {
            ShoppingListScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(AppRoutes.FAVORITE_DISHES) {
            FavoriteDishesScreen(onBack = { navController.popBackStack() })
        }

        composable(AppRoutes.DISH_SUGGESTIONS) {
            DishSuggestionsScreen(
                onBack = { navController.popBackStack() },
                onOpenFavorites = { navController.navigate(AppRoutes.FAVORITE_DISHES) }
            )
        }
    }
}
