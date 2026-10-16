package com.example.testing.presentation.screens.favorite_dishes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.testing.domain.model.DishSuggestion
import com.example.testing.domain.repository.FavoriteDishRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FavoriteDishesUiState(
    val dishes: List<DishSuggestion> = emptyList(),
    val isLoading: Boolean = true,
    val pending: Set<DishSuggestion> = emptySet(),
    val errorMessage: String? = null
)

@HiltViewModel
class FavoriteDishesViewModel @Inject constructor(
    private val repository: FavoriteDishRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(FavoriteDishesUiState())
    val uiState = _uiState.asStateFlow()

    init {
        repository.observeFavorites()
            .onEach { dishes -> _uiState.update { it.copy(dishes = dishes, isLoading = false) } }
            .catch { _uiState.update { it.copy(isLoading = false, errorMessage = "Не удалось загрузить избранные блюда") } }
            .launchIn(viewModelScope)
    }

    fun setFavorite(dish: DishSuggestion, favorite: Boolean) {
        if (_uiState.value.isLoading || dish in _uiState.value.pending) return
        _uiState.update { it.copy(pending = it.pending + dish, errorMessage = null) }
        viewModelScope.launch {
            try {
                repository.setFavorite(dish, favorite)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _uiState.update { it.copy(errorMessage = "Не удалось изменить избранное. Попробуйте ещё раз") }
            } finally {
                _uiState.update { it.copy(pending = it.pending - dish) }
            }
        }
    }
}
