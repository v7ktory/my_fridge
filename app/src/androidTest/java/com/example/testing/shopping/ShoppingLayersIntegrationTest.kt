package com.example.testing.shopping

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.testing.domain.model.ShoppingItem
import com.example.testing.presentation.screens.shopping_list.ShoppingListEvent
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ShoppingLayersIntegrationTest {
    private lateinit var fixture: ShoppingTestFixture

    @Before
    fun setup() {
        fixture = ShoppingTestFixture()
    }

    @After
    fun cleanup() = fixture.close()

    @Test
    fun addingFromViewModelPersistsNormalizedFieldsAndUpdatesPresentation() = runBlocking {
        fixture.awaitState { !it.isLoading }
        fixture.send(
            ShoppingListEvent.OnNameChanged("  Молоко  "),
            ShoppingListEvent.OnQuantityChanged("1,5"),
            ShoppingListEvent.OnUnitChanged(" л "),
            ShoppingListEvent.OnAddClicked
        )
        val state = fixture.awaitState { it.items.size == 1 && it.newName.isEmpty() }
        val stored = fixture.database.shoppingItemDao().observeShoppingItems().first().single()
        assertTrue(stored.id > 0)
        assertEquals("Молоко", stored.name)
        assertEquals(1.5, stored.quantity!!, 0.0)
        assertEquals("л", stored.unit)
        assertEquals(ShoppingItem(stored.id, "Молоко", 1.5, "л"), state.items.single())
        assertEquals("", state.newQuantity)
        assertNull(state.errorMessage)
    }

    @Test
    fun markingItemBoughtUpdatesRoomAndEmitsNewPresentationState() = runBlocking {
        fixture.repository.addShoppingItem(ShoppingItem(name = "Хлеб"))
        val item = fixture.awaitState { it.items.size == 1 }.items.single()
        fixture.send(ShoppingListEvent.OnBoughtChanged(item, true))
        val state = fixture.awaitState { it.items.singleOrNull()?.isBought == true }
        val stored = fixture.database.shoppingItemDao().observeShoppingItems().first().single()
        assertEquals(item.copy(isBought = true), state.items.single())
        assertTrue(stored.isBought)
        assertEquals(item.id, stored.id)
    }

    @Test
    fun deletingBoughtItemsPreservesUnboughtItemsAcrossAllLayers() = runBlocking {
        fixture.repository.addShoppingItem(ShoppingItem(name = "Хлеб", isBought = true))
        fixture.repository.addShoppingItem(ShoppingItem(name = "Яблоки", quantity = 2.0, unit = "кг"))
        val before = fixture.awaitState { it.items.size == 2 }
        val remaining = before.items.single { !it.isBought }
        fixture.send(ShoppingListEvent.OnDeleteBoughtClicked)
        val after = fixture.awaitState { it.items.size == 1 }
        assertEquals(listOf(remaining), after.items)
        val stored = fixture.database.shoppingItemDao().observeShoppingItems().first().single()
        assertEquals(remaining.id, stored.id)
        assertEquals("Яблоки", stored.name)
        assertFalse(stored.isBought)
    }
}
