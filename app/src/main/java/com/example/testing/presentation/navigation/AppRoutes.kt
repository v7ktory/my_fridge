package com.example.testing.presentation.navigation

object AppRoutes {
    const val FAVORITE_DISHES = "favorite_dishes"
    const val PRODUCTS = "products"
    const val PRODUCT_DETAILS = "product_details/{productId}"
    const val ADD_EDIT_PRODUCT = "add_edit_product?productId={productId}"
    const val SHOPPING_LIST = "shopping_list"
    const val DISH_SUGGESTIONS = "dish_suggestions"

    fun productDetails(productId: Long): String = "product_details/$productId"

    fun addEditProduct(productId: Long? = null): String {
        return if (productId == null) {
            "add_edit_product"
        } else {
            "add_edit_product?productId=$productId"
        }
    }
}
