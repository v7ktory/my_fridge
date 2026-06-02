package com.example.testing.presentation.screens.product_details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.testing.domain.model.Product
import com.example.testing.domain.model.ShoppingItem
import com.example.testing.domain.usecase.product.DeleteProductUseCase
import com.example.testing.domain.usecase.product.GetProductByIdUseCase
import com.example.testing.domain.usecase.shopping.AddShoppingItemUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProductDetailsUiState(
    val product: Product? = null,
    val isLoading: Boolean = true,
    val message: String? = null,
    val errorMessage: String? = null
)

sealed interface ProductDetailsNavigationEvent {
    data object Back : ProductDetailsNavigationEvent
    data class Edit(val productId: Long) : ProductDetailsNavigationEvent
}

@HiltViewModel
class ProductDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getProductByIdUseCase: GetProductByIdUseCase,
    private val deleteProductUseCase: DeleteProductUseCase,
    private val addShoppingItemUseCase: AddShoppingItemUseCase
) : ViewModel() {

    private val productId: Long = savedStateHandle["productId"] ?: -1L
    private val _uiState = MutableStateFlow(ProductDetailsUiState())
    val uiState = _uiState.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<ProductDetailsNavigationEvent>()
    val navigationEvents = _navigationEvents.asSharedFlow()

    init {
        if (productId <= 0) {
            _uiState.update { it.copy(isLoading = false, errorMessage = "Продукт не найден") }
        } else {
            getProductByIdUseCase(productId)
                .onEach { product ->
                    _uiState.update {
                        it.copy(
                            product = product,
                            isLoading = false,
                            errorMessage = if (product == null) "Продукт не найден" else null
                        )
                    }
                }
                .catch { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Не удалось открыть продукт"
                        )
                    }
                }
                .launchIn(viewModelScope)
        }
    }

    fun onBackClicked() {
        viewModelScope.launch { _navigationEvents.emit(ProductDetailsNavigationEvent.Back) }
    }

    fun onEditClicked() {
        val product = _uiState.value.product ?: return
        viewModelScope.launch { _navigationEvents.emit(ProductDetailsNavigationEvent.Edit(product.id)) }
    }

    fun onDeleteClicked() {
        val product = _uiState.value.product ?: return
        viewModelScope.launch {
            deleteProductUseCase(product)
            _navigationEvents.emit(ProductDetailsNavigationEvent.Back)
        }
    }

    fun onAddToShoppingListClicked() {
        val product = _uiState.value.product ?: return
        viewModelScope.launch {
            addShoppingItemUseCase(
                ShoppingItem(
                    name = product.name,
                    quantity = product.quantity,
                    unit = product.unit
                )
            )
            _uiState.update { it.copy(message = "Добавлено в список покупок") }
        }
    }
}
