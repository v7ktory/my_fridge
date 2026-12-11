package com.example.testing.domain

import com.example.testing.domain.model.Product
import com.example.testing.domain.model.ProductCategory
import com.example.testing.domain.model.ProductSortMode
import com.example.testing.domain.usecase.product.SearchAndFilterProductsUseCase
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchAndFilterProductsUseCaseTest {
    private val search = SearchAndFilterProductsUseCase()
    private val milk = product(1, "Молоко", ProductCategory.DAIRY, 2.0, 300)
    private val apple = product(2, "Яблоко", ProductCategory.FRUITS, 1.0, 100)
    private val kefir = product(3, "Кефир", ProductCategory.DAIRY, 1.0, 200)
    private val products = listOf(milk, apple, kefir)

    @Test
    fun searchTrimsQueryAndIgnoresCase() {
        assertEquals(
            listOf(milk),
            search(products, "  мОЛО  ", null, ProductSortMode.NAME)
        )
    }

    @Test
    fun categoryAndQueryMustBothMatch() {
        assertEquals(
            listOf(milk),
            search(products, "О", ProductCategory.DAIRY, ProductSortMode.NAME)
        )
    }

    @Test
    fun blankQueryIncludesAllProductsInExpirationOrder() {
        assertEquals(
            listOf(apple, kefir, milk),
            search(products, "  ", null, ProductSortMode.EXPIRATION_DATE)
        )
    }

    @Test
    fun quantitySortUsesNameToBreakTies() {
        assertEquals(
            listOf(kefir, apple, milk),
            search(products, "", null, ProductSortMode.QUANTITY)
        )
    }

    @Test
    fun nameSortIgnoresCaseWithoutChangingInputOrder() {
        val lowerCaseMilk = milk.copy(name = "молоко")
        val input = listOf(apple, lowerCaseMilk, kefir)
        assertEquals(
            listOf(kefir, lowerCaseMilk, apple),
            search(input, "", null, ProductSortMode.NAME)
        )
        assertEquals(listOf(apple, lowerCaseMilk, kefir), input)
    }

    private fun product(
        id: Long,
        name: String,
        category: ProductCategory,
        quantity: Double,
        expirationDate: Long
    ) = Product(id, name, category, quantity, "шт", 0, expirationDate)
}
