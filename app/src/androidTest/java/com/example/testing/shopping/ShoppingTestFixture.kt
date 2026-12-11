package com.example.testing.shopping

import androidx.lifecycle.ViewModelStore
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.example.testing.data.local.database.FridgeDatabase
import com.example.testing.data.repository.ShoppingRepositoryImpl
import com.example.testing.domain.usecase.shopping.AddShoppingItemUseCase
import com.example.testing.domain.usecase.shopping.DeleteBoughtShoppingItemsUseCase
import com.example.testing.domain.usecase.shopping.DeleteShoppingItemUseCase
import com.example.testing.domain.usecase.shopping.GetShoppingItemsUseCase
import com.example.testing.domain.usecase.shopping.UpdateShoppingItemUseCase
import com.example.testing.presentation.screens.shopping_list.ShoppingListEvent
import com.example.testing.presentation.screens.shopping_list.ShoppingListUiState
import com.example.testing.presentation.screens.shopping_list.ShoppingListViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout

internal class ShoppingTestFixture : AutoCloseable {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    val database = Room.inMemoryDatabaseBuilder(
        instrumentation.targetContext,
        FridgeDatabase::class.java
    ).build()
    val repository = ShoppingRepositoryImpl(database.shoppingItemDao())
    private val store = ViewModelStore()
    lateinit var viewModel: ShoppingListViewModel
        private set

    init {
        instrumentation.runOnMainSync {
            viewModel = ShoppingListViewModel(
                GetShoppingItemsUseCase(repository),
                AddShoppingItemUseCase(repository),
                UpdateShoppingItemUseCase(repository),
                DeleteShoppingItemUseCase(repository),
                DeleteBoughtShoppingItemsUseCase(repository)
            )
            store.put("shopping", viewModel)
        }
    }

    fun send(vararg events: ShoppingListEvent) {
        instrumentation.runOnMainSync {
            events.forEach(viewModel::onEvent)
        }
    }

    suspend fun awaitState(predicate: (ShoppingListUiState) -> Boolean): ShoppingListUiState =
        withTimeout(5_000) { viewModel.uiState.first(predicate) }

    override fun close() {
        instrumentation.runOnMainSync { store.clear() }
        database.close()
    }
}
