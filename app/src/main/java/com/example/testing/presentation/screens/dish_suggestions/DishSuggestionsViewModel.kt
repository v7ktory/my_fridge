package com.example.testing.presentation.screens.dish_suggestions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.testing.domain.model.DishSuggestion
import com.example.testing.domain.model.Product
import com.example.testing.domain.usecase.product.GetDishSuggestionsUseCase
import com.example.testing.domain.usecase.product.GetProductsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DishSuggestionsUiState(
    val products: List<Product> = emptyList(),
    val dishes: List<DishSuggestion> = emptyList(),
    val isLoadingProducts: Boolean = true,
    val isGenerating: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class DishSuggestionsViewModel @Inject constructor(
    getProductsUseCase: GetProductsUseCase,
    private val getDishSuggestionsUseCase: GetDishSuggestionsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DishSuggestionsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        getProductsUseCase()
            .onEach { products ->
                _uiState.update {
                    it.copy(
                        products = products,
                        isLoadingProducts = false,
                        errorMessage = null
                    )
                }
            }
            .catch { throwable ->
                _uiState.update {
                    it.copy(
                        isLoadingProducts = false,
                        errorMessage = throwable.message ?: "Не удалось загрузить продукты"
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun generateSuggestions() {
        val products = _uiState.value.products
        if (products.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "В холодильнике нет продуктов для подбора блюд") }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isGenerating = true,
                    errorMessage = null
                )
            }
            runCatching { getDishSuggestionsUseCase(products) }
                .onSuccess { dishes ->
                    _uiState.update {
                        it.copy(
                            dishes = dishes,
                            isGenerating = false,
                            errorMessage = null
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isGenerating = false,
                            errorMessage = throwable.message ?: "Не удалось получить варианты блюд"
                        )
                    }
                }
        }
    }
}
