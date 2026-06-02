package com.example.testing.domain.repository

import com.example.testing.domain.model.DishSuggestion
import com.example.testing.domain.model.Product

interface DishSuggestionRepository {
    suspend fun getDishSuggestions(products: List<Product>): List<DishSuggestion>
}
