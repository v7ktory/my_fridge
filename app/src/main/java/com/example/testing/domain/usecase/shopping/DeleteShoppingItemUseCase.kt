package com.example.testing.domain.usecase.shopping

import com.example.testing.domain.model.ShoppingItem
import com.example.testing.domain.repository.ShoppingRepository
import javax.inject.Inject

class DeleteShoppingItemUseCase @Inject constructor(
    private val repository: ShoppingRepository
) {
    suspend operator fun invoke(item: ShoppingItem) = repository.deleteShoppingItem(item)
}
