package com.example.testing.domain.usecase.product

import com.example.testing.domain.model.Product
import com.example.testing.domain.repository.DishSuggestionRepository
import javax.inject.Inject

class GetDishSuggestionsUseCase @Inject constructor(
    private val repository: DishSuggestionRepository
) {
    suspend operator fun invoke(products: List<Product>) = repository.getDishSuggestions(products)
}
