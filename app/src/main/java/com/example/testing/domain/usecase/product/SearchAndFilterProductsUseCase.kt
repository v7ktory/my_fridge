package com.example.testing.domain.usecase.product

import com.example.testing.domain.model.Product
import com.example.testing.domain.model.ProductCategory
import com.example.testing.domain.model.ProductSortMode
import java.util.Locale
import javax.inject.Inject

class SearchAndFilterProductsUseCase @Inject constructor() {
    operator fun invoke(
        products: List<Product>,
        searchQuery: String,
        selectedCategory: ProductCategory?,
        sortMode: ProductSortMode
    ): List<Product> {
        val normalizedQuery = searchQuery.trim().lowercase(Locale.getDefault())
        val filtered = products.filter { product ->
            val matchesQuery = normalizedQuery.isBlank() ||
                product.name.lowercase(Locale.getDefault()).contains(normalizedQuery) ||
                product.note?.lowercase(Locale.getDefault())?.contains(normalizedQuery) == true
            val matchesCategory = selectedCategory == null || product.category == selectedCategory
            matchesQuery && matchesCategory
        }
        return when (sortMode) {
            ProductSortMode.EXPIRATION_DATE -> filtered.sortedBy { it.expirationDate }
            ProductSortMode.QUANTITY -> filtered.sortedWith(
                compareBy<Product> { it.quantity }.thenBy { it.name.lowercase(Locale.getDefault()) }
            )
            ProductSortMode.NAME -> filtered.sortedBy { it.name.lowercase(Locale.getDefault()) }
        }
    }
}
