package com.example.testing.presentation.screens.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.testing.domain.model.Product
import com.example.testing.domain.model.ProductCategory
import com.example.testing.domain.model.ProductSortMode
import com.example.testing.domain.usecase.product.GetProductsUseCase
import com.example.testing.domain.usecase.product.SearchAndFilterProductsUseCase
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

data class ProductsUiState(
    val products: List<Product> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: ProductCategory? = null,
    val sortMode: ProductSortMode = ProductSortMode.EXPIRATION_DATE,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

sealed interface ProductsEvent {
    data class OnSearchQueryChanged(val query: String) : ProductsEvent
    data class OnCategorySelected(val category: ProductCategory?) : ProductsEvent
    data class OnSortModeSelected(val sortMode: ProductSortMode) : ProductsEvent
    data class OnProductClicked(val productId: Long) : ProductsEvent
    data object OnAddProductClicked : ProductsEvent
    data object OnShoppingListClicked : ProductsEvent
    data object OnDishSuggestionsClicked : ProductsEvent
}

sealed interface ProductsNavigationEvent {
    data class OpenProductDetails(val productId: Long) : ProductsNavigationEvent
    data object OpenAddProduct : ProductsNavigationEvent
    data object OpenShoppingList : ProductsNavigationEvent
    data object OpenDishSuggestions : ProductsNavigationEvent
}

@HiltViewModel
class ProductsViewModel @Inject constructor(
    getProductsUseCase: GetProductsUseCase,
    private val searchAndFilterProductsUseCase: SearchAndFilterProductsUseCase
) : ViewModel() {

    private val allProducts = MutableStateFlow<List<Product>>(emptyList())
    private val _uiState = MutableStateFlow(ProductsUiState())
    val uiState = _uiState.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<ProductsNavigationEvent>()
    val navigationEvents = _navigationEvents.asSharedFlow()

    init {
        getProductsUseCase()
            .onEach { products ->
                allProducts.value = products
                applyFilters(isLoading = false)
            }
            .catch { throwable ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Не удалось загрузить продукты"
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: ProductsEvent) {
        when (event) {
            is ProductsEvent.OnSearchQueryChanged -> {
                _uiState.update { it.copy(searchQuery = event.query) }
                applyFilters()
            }
            is ProductsEvent.OnCategorySelected -> {
                _uiState.update { it.copy(selectedCategory = event.category) }
                applyFilters()
            }
            is ProductsEvent.OnSortModeSelected -> {
                _uiState.update { it.copy(sortMode = event.sortMode) }
                applyFilters()
            }
            is ProductsEvent.OnProductClicked -> viewModelScope.launch {
                _navigationEvents.emit(ProductsNavigationEvent.OpenProductDetails(event.productId))
            }
            ProductsEvent.OnAddProductClicked -> viewModelScope.launch {
                _navigationEvents.emit(ProductsNavigationEvent.OpenAddProduct)
            }
            ProductsEvent.OnShoppingListClicked -> viewModelScope.launch {
                _navigationEvents.emit(ProductsNavigationEvent.OpenShoppingList)
            }
            ProductsEvent.OnDishSuggestionsClicked -> viewModelScope.launch {
                _navigationEvents.emit(ProductsNavigationEvent.OpenDishSuggestions)
            }
        }
    }

    private fun applyFilters(isLoading: Boolean = _uiState.value.isLoading) {
        val state = _uiState.value
        val visibleProducts = searchAndFilterProductsUseCase(
            products = allProducts.value,
            searchQuery = state.searchQuery,
            selectedCategory = state.selectedCategory,
            sortMode = state.sortMode
        )
        _uiState.update {
            it.copy(
                products = visibleProducts,
                isLoading = isLoading,
                errorMessage = null
            )
        }
    }
}
