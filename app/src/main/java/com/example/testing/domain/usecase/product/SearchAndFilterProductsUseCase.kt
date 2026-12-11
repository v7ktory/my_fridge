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
        val locale = Locale.getDefault()
        val normalizedQuery = searchQuery.trim().lowercase(locale)
        val filtered = products.filter { product ->
            val matchesCategory = selectedCategory == null || product.category == selectedCategory
            matchesCategory && product.matchesQuery(normalizedQuery, locale)
        }
        return when (sortMode) {
            ProductSortMode.EXPIRATION_DATE -> filtered.sortedBy { it.expirationDate }
            ProductSortMode.QUANTITY -> filtered.sortedWith(
                compareBy<Product> { it.quantity }.thenBy { it.name.lowercase(locale) }
            )
            ProductSortMode.NAME -> filtered.sortedBy { it.name.lowercase(locale) }
        }
    }

    private fun Product.matchesQuery(query: String, locale: Locale): Boolean =
        query.isBlank() ||
            name.lowercase(locale).contains(query) ||
            note?.lowercase(locale)?.contains(query) == true
}
