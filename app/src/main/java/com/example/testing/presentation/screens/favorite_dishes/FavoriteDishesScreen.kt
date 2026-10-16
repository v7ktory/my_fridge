package com.example.testing.presentation.screens.favorite_dishes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.testing.presentation.components.AppTopBar
import com.example.testing.presentation.components.EmptyState
import com.example.testing.presentation.components.ErrorMessage
import com.example.testing.presentation.components.glassBackgroundColor
import com.example.testing.presentation.screens.dish_suggestions.DishSuggestionCard

@Composable
fun FavoriteDishesScreen(
    onBack: () -> Unit,
    viewModel: FavoriteDishesViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(
        topBar = { AppTopBar(title = "Избранные блюда", onBackClick = onBack) },
        containerColor = glassBackgroundColor()
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            state.errorMessage?.let { ErrorMessage(text = it) }
            when {
                state.isLoading -> CircularProgressIndicator()
                state.dishes.isEmpty() -> EmptyState(text = "Избранных блюд пока нет. Сохраните понравившееся блюдо на экране «Возможные блюда».")
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.dishes) { dish ->
                        DishSuggestionCard(
                            dish = dish,
                            isFavorite = true,
                            favoriteEnabled = dish !in state.pending,
                            onFavoriteClick = { viewModel.setFavorite(dish, false) }
                        )
                    }
                }
            }
        }
    }
}
