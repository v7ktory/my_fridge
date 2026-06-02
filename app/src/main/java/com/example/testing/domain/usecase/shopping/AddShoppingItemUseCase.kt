package com.example.testing.domain.usecase.shopping

import com.example.testing.domain.model.ShoppingItem
import com.example.testing.domain.repository.ShoppingRepository
import javax.inject.Inject

class AddShoppingItemUseCase @Inject constructor(
    private val repository: ShoppingRepository
) {
    suspend operator fun invoke(item: ShoppingItem) = repository.addShoppingItem(item)
}
