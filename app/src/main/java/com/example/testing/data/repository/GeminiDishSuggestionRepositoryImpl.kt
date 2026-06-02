package com.example.testing.data.repository

import com.example.testing.data.remote.GeminiDishSuggestionDataSource
import com.example.testing.domain.model.DishSuggestion
import com.example.testing.domain.model.Product
import com.example.testing.domain.repository.DishSuggestionRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiDishSuggestionRepositoryImpl @Inject constructor(
    private val dataSource: GeminiDishSuggestionDataSource
) : DishSuggestionRepository {
    override suspend fun getDishSuggestions(products: List<Product>): List<DishSuggestion> {
        return dataSource.getDishSuggestions(products)
    }
}
