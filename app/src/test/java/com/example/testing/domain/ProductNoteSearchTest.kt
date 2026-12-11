package com.example.testing.domain

import com.example.testing.domain.model.Product
import com.example.testing.domain.model.ProductCategory
import com.example.testing.domain.model.ProductSortMode
import com.example.testing.domain.usecase.product.SearchAndFilterProductsUseCase
import org.junit.Assert.assertEquals
import org.junit.Test

class ProductNoteSearchTest {
    private val search = SearchAndFilterProductsUseCase()
    private val carrots = Product(
        id = 1,
        name = "Морковь",
        category = ProductCategory.VEGETABLES,
        quantity = 2.0,
        unit = "шт",
        purchaseDate = 0,
        expirationDate = 200,
        note = "Для супа"
    )

    @Test
    fun findsProductByNoteIgnoringQueryCaseAndOuterSpaces() {
        assertEquals(
            listOf(carrots),
            search(listOf(carrots), "  ДЛЯ СУПА  ", null, ProductSortMode.NAME)
        )
    }

    @Test
    fun noteMatchesRespectCategoryAndSortOrder() {
        val potato = carrots.copy(id = 2, name = "Картофель", expirationDate = 100)
        val chicken = carrots.copy(id = 3, name = "Курица", category = ProductCategory.MEAT)
        assertEquals(
            listOf(potato, carrots),
            search(
                listOf(carrots, chicken, potato),
                "суп",
                ProductCategory.VEGETABLES,
                ProductSortMode.EXPIRATION_DATE
            )
        )
    }

    @Test
    fun nameStillMatchesWithNullNoteAndDualMatchDoesNotDuplicateProduct() {
        val noNote = carrots.copy(id = 2, note = null)
        val dualMatch = carrots.copy(note = "Морковь для супа")
        val unrelated = carrots.copy(id = 3, name = "Сыр", note = "")
        assertEquals(
            listOf(dualMatch, noNote),
            search(listOf(dualMatch, noNote, unrelated), "морковь", null, ProductSortMode.NAME)
        )
        assertEquals(
            emptyList<Product>(),
            search(listOf(noNote, unrelated), "суп", null, ProductSortMode.NAME)
        )
    }
}
