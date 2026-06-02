package com.example.testing.presentation.screens.shopping_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.testing.domain.model.ShoppingItem
import com.example.testing.domain.usecase.shopping.AddShoppingItemUseCase
import com.example.testing.domain.usecase.shopping.DeleteBoughtShoppingItemsUseCase
import com.example.testing.domain.usecase.shopping.DeleteShoppingItemUseCase
import com.example.testing.domain.usecase.shopping.GetShoppingItemsUseCase
import com.example.testing.domain.usecase.shopping.UpdateShoppingItemUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ShoppingListUiState(
    val items: List<ShoppingItem> = emptyList(),
    val newName: String = "",
    val newQuantity: String = "",
    val newUnit: String = "шт",
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

sealed interface ShoppingListEvent {
    data class OnNameChanged(val value: String) : ShoppingListEvent
    data class OnQuantityChanged(val value: String) : ShoppingListEvent
    data class OnUnitChanged(val value: String) : ShoppingListEvent
    data object OnAddClicked : ShoppingListEvent
    data class OnBoughtChanged(val item: ShoppingItem, val isBought: Boolean) : ShoppingListEvent
    data class OnDeleteClicked(val item: ShoppingItem) : ShoppingListEvent
    data object OnDeleteBoughtClicked : ShoppingListEvent
}

@HiltViewModel
class ShoppingListViewModel @Inject constructor(
    getShoppingItemsUseCase: GetShoppingItemsUseCase,
    private val addShoppingItemUseCase: AddShoppingItemUseCase,
    private val updateShoppingItemUseCase: UpdateShoppingItemUseCase,
    private val deleteShoppingItemUseCase: DeleteShoppingItemUseCase,
    private val deleteBoughtShoppingItemsUseCase: DeleteBoughtShoppingItemsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ShoppingListUiState())
    val uiState = _uiState.asStateFlow()

    init {
        getShoppingItemsUseCase()
            .onEach { items ->
                _uiState.update {
                    it.copy(items = items, isLoading = false, errorMessage = null)
                }
            }
            .catch { throwable ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Не удалось загрузить список покупок"
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: ShoppingListEvent) {
        when (event) {
            is ShoppingListEvent.OnNameChanged -> _uiState.update { it.copy(newName = event.value) }
            is ShoppingListEvent.OnQuantityChanged -> _uiState.update { it.copy(newQuantity = event.value) }
            is ShoppingListEvent.OnUnitChanged -> _uiState.update { it.copy(newUnit = event.value) }
            ShoppingListEvent.OnAddClicked -> addItem()
            is ShoppingListEvent.OnBoughtChanged -> viewModelScope.launch {
                updateShoppingItemUseCase(event.item.copy(isBought = event.isBought))
            }
            is ShoppingListEvent.OnDeleteClicked -> viewModelScope.launch {
                deleteShoppingItemUseCase(event.item)
            }
            ShoppingListEvent.OnDeleteBoughtClicked -> viewModelScope.launch {
                deleteBoughtShoppingItemsUseCase()
            }
        }
    }

    private fun addItem() {
        val state = _uiState.value
        val name = state.newName.trim()
        val quantity = state.newQuantity.replace(',', '.').toDoubleOrNull()
        val hasInvalidQuantity = state.newQuantity.isNotBlank() && (quantity == null || quantity <= 0.0)
        when {
            name.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Введите название покупки") }
                return
            }
            hasInvalidQuantity -> {
                _uiState.update { it.copy(errorMessage = "Количество должно быть числом больше 0") }
                return
            }
        }
        viewModelScope.launch {
            addShoppingItemUseCase(
                ShoppingItem(
                    name = name,
                    quantity = quantity,
                    unit = state.newUnit.trim().ifBlank { null }
                )
            )
            _uiState.update {
                it.copy(
                    newName = "",
                    newQuantity = "",
                    newUnit = "шт",
                    errorMessage = null
                )
            }
        }
    }
}
