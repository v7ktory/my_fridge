package com.example.testing.domain.repository

import com.example.testing.domain.model.DishSuggestion
import kotlinx.coroutines.flow.Flow

interface FavoriteDishRepository {
    fun observeFavorites(): Flow<List<DishSuggestion>>
    suspend fun setFavorite(dish: DishSuggestion, favorite: Boolean)
}
