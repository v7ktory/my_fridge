package com.example.testing.domain.usecase.shopping

import com.example.testing.domain.repository.ShoppingRepository
import javax.inject.Inject

class GetShoppingItemsUseCase @Inject constructor(
    private val repository: ShoppingRepository
) {
    operator fun invoke() = repository.observeShoppingItems()
}
