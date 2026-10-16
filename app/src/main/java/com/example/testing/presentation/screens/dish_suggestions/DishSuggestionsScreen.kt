package com.example.testing.presentation.screens.dish_suggestions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.OutlinedButton
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import com.example.testing.presentation.screens.favorite_dishes.FavoriteDishesViewModel
import com.example.testing.presentation.screens.favorite_dishes.FavoriteDishesUiState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.testing.domain.model.DishSuggestion
import com.example.testing.presentation.components.AppTopBar
import com.example.testing.presentation.components.EmptyState
import com.example.testing.presentation.components.ErrorMessage
import com.example.testing.presentation.components.GlassSurface
import com.example.testing.presentation.components.glassBackgroundColor

@Composable
fun DishSuggestionsScreen(
    onBack: () -> Unit,
    onOpenFavorites: () -> Unit,
    favoritesViewModel: FavoriteDishesViewModel = hiltViewModel(),
    viewModel: DishSuggestionsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val favorites by favoritesViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.isLoadingProducts, state.dishes.isEmpty()) {
        if (!state.isLoadingProducts && state.dishes.isEmpty() && !state.isGenerating) {
            viewModel.generateSuggestions()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Возможные блюда",
                onBackClick = onBack,
                onFavoritesClick = onOpenFavorites
            )
        },
        containerColor = glassBackgroundColor()
    ) { innerPadding ->
        DishSuggestionsContent(
            state = state,
            favorites = favorites,
            onFavoriteClick = { dish -> favoritesViewModel.setFavorite(dish, dish !in favorites.dishes) },
            onGenerateClick = viewModel::generateSuggestions,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
private fun DishSuggestionsContent(
    state: DishSuggestionsUiState,
    favorites: FavoriteDishesUiState,
    onFavoriteClick: (DishSuggestion) -> Unit,
    onGenerateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                    text = "Подбор по холодильнику",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Gemini учитывает названия, количество и срок годности продуктов.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Button(
                onClick = onGenerateClick,
                enabled = !state.isGenerating && !state.isLoadingProducts,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large
            ) {
                Icon(imageVector = Icons.Default.RestaurantMenu, contentDescription = null)
                Text(
                    text = if (state.isGenerating) "Подбираю..." else "Обновить варианты",
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }

        state.errorMessage?.let { ErrorMessage(text = it) }
        favorites.errorMessage?.let { ErrorMessage(text = it) }

        when {
            state.isLoadingProducts || state.isGenerating -> Column(
                modifier = Modifier.fillMaxWidth().padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator()
                Text(
                    text = if (state.isGenerating) "Gemini подбирает блюда" else "Загружаю продукты",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            state.dishes.isEmpty() -> EmptyState(text = "Нажмите кнопку, чтобы подобрать блюда")
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = state.dishes
                ) { dish ->
                    DishSuggestionCard(
                        dish = dish,
                        isFavorite = dish in favorites.dishes,
                        favoriteEnabled = !favorites.isLoading && dish !in favorites.pending,
                        onFavoriteClick = { onFavoriteClick(dish) }
                    )
                }
            }
        }
    }
}

@Composable
fun DishSuggestionCard(
    dish: DishSuggestion,
    isFavorite: Boolean,
    favoriteEnabled: Boolean,
    onFavoriteClick: () -> Unit
) {
    GlassSurface(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = dish.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = dish.description,
            style = MaterialTheme.typography.bodyMedium
        )
        OutlinedButton(onClick = onFavoriteClick, enabled = favoriteEnabled) {
            Icon(
                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = null
            )
            Text(
                text = if (isFavorite) "Удалить из избранного" else "В избранное",
                modifier = Modifier.padding(start = 8.dp)
            )
        }
        DishInfoLine(label = "Использовать", values = dish.usedProducts)
        if (dish.missingProducts.isNotEmpty()) {
            DishInfoLine(label = "Докупить", values = dish.missingProducts)
        }
        Text(
            text = "Время: ${dish.timeMinutes} мин.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DishInfoLine(
    label: String,
    values: List<String>
) {
    Text(
        text = "$label: ${values.joinToString()}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
