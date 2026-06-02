package com.example.testing.presentation.screens.add_edit_product

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.testing.domain.model.Product
import com.example.testing.domain.model.ProductCategory
import com.example.testing.domain.usecase.product.AddProductUseCase
import com.example.testing.domain.usecase.product.GetProductByIdUseCase
import com.example.testing.domain.usecase.product.UpdateProductUseCase
import com.example.testing.domain.util.toReadableDate
import com.example.testing.domain.util.toTimestampOrNull
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddEditProductUiState(
    val productId: Long? = null,
    val isEditing: Boolean = false,
    val name: String = "",
    val category: ProductCategory = ProductCategory.OTHER,
    val quantity: String = "",
    val unit: String = "шт",
    val purchaseDate: String = LocalDate.now().toMillis().toReadableDate(),
    val expirationDate: String = LocalDate.now().plusDays(7).toMillis().toReadableDate(),
    val imageUri: String = "",
    val note: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val validationError: String? = null
)

sealed interface AddEditProductEvent {
    data class OnNameChanged(val value: String) : AddEditProductEvent
    data class OnCategoryChanged(val value: ProductCategory) : AddEditProductEvent
    data class OnQuantityChanged(val value: String) : AddEditProductEvent
    data class OnUnitChanged(val value: String) : AddEditProductEvent
    data class OnPurchaseDateChanged(val value: String) : AddEditProductEvent
    data class OnExpirationDateChanged(val value: String) : AddEditProductEvent
    data class OnImageUriChanged(val value: String) : AddEditProductEvent
    data class OnNoteChanged(val value: String) : AddEditProductEvent
    data object OnSaveClicked : AddEditProductEvent
}

sealed interface AddEditProductNavigationEvent {
    data object Back : AddEditProductNavigationEvent
}

@HiltViewModel
class AddEditProductViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getProductByIdUseCase: GetProductByIdUseCase,
    private val addProductUseCase: AddProductUseCase,
    private val updateProductUseCase: UpdateProductUseCase
) : ViewModel() {

    private var isProductLoaded = false
    private val productId: Long = savedStateHandle["productId"] ?: -1L

    private val _uiState = MutableStateFlow(
        AddEditProductUiState(
            productId = productId.takeIf { it > 0 },
            isEditing = productId > 0,
            isLoading = productId > 0
        )
    )
    val uiState = _uiState.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<AddEditProductNavigationEvent>()
    val navigationEvents = _navigationEvents.asSharedFlow()

    init {
        if (productId > 0) {
            getProductByIdUseCase(productId)
                .onEach { product ->
                    if (product != null && !isProductLoaded) {
                        isProductLoaded = true
                        _uiState.value = AddEditProductUiState(
                            productId = product.id,
                            isEditing = true,
                            name = product.name,
                            category = product.category,
                            quantity = product.quantity.toString(),
                            unit = product.unit,
                            purchaseDate = product.purchaseDate.toReadableDate(),
                            expirationDate = product.expirationDate.toReadableDate(),
                            imageUri = product.imageUri.orEmpty(),
                            note = product.note.orEmpty(),
                            isLoading = false
                        )
                    } else if (product == null) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                validationError = "Продукт не найден"
                            )
                        }
                    }
                }
                .launchIn(viewModelScope)
        }
    }

    fun onEvent(event: AddEditProductEvent) {
        when (event) {
            is AddEditProductEvent.OnNameChanged -> _uiState.update { it.copy(name = event.value) }
            is AddEditProductEvent.OnCategoryChanged -> _uiState.update { it.copy(category = event.value) }
            is AddEditProductEvent.OnQuantityChanged -> _uiState.update { it.copy(quantity = event.value) }
            is AddEditProductEvent.OnUnitChanged -> _uiState.update { it.copy(unit = event.value) }
            is AddEditProductEvent.OnPurchaseDateChanged -> _uiState.update { it.copy(purchaseDate = event.value) }
            is AddEditProductEvent.OnExpirationDateChanged -> _uiState.update { it.copy(expirationDate = event.value) }
            is AddEditProductEvent.OnImageUriChanged -> _uiState.update { it.copy(imageUri = event.value) }
            is AddEditProductEvent.OnNoteChanged -> _uiState.update { it.copy(note = event.value) }
            AddEditProductEvent.OnSaveClicked -> saveProduct()
        }
    }

    private fun saveProduct() {
        val state = _uiState.value
        val name = state.name.trim()
        val quantity = state.quantity.replace(',', '.').toDoubleOrNull()
        val purchaseDate = state.purchaseDate.toTimestampOrNull()
        val expirationDate = state.expirationDate.toTimestampOrNull()
        val error = when {
            name.isBlank() -> "Название не должно быть пустым"
            quantity == null || quantity <= 0.0 -> "Количество должно быть больше 0"
            purchaseDate == null -> "Дата покупки должна быть в формате dd.MM.yyyy"
            expirationDate == null -> "Срок годности должен быть в формате dd.MM.yyyy"
            expirationDate < purchaseDate -> "Срок годности не может быть раньше даты покупки"
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(validationError = error) }
            return
        }

        val product = Product(
            id = state.productId ?: 0L,
            name = name,
            category = state.category,
            quantity = quantity ?: 0.0,
            unit = state.unit.trim().ifBlank { "шт" },
            purchaseDate = purchaseDate ?: 0L,
            expirationDate = expirationDate ?: 0L,
            imageUri = state.imageUri.trim().ifBlank { null },
            note = state.note.trim().ifBlank { null }
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, validationError = null) }
            if (state.isEditing) {
                updateProductUseCase(product)
            } else {
                addProductUseCase(product)
            }
            _uiState.update { it.copy(isSaving = false) }
            _navigationEvents.emit(AddEditProductNavigationEvent.Back)
        }
    }
}

private fun LocalDate.toMillis(): Long {
    return atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
}
