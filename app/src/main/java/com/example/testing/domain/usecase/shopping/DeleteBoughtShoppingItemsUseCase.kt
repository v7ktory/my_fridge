package com.example.testing.domain.usecase.shopping

import com.example.testing.domain.repository.ShoppingRepository
import javax.inject.Inject

class DeleteBoughtShoppingItemsUseCase @Inject constructor(
    private val repository: ShoppingRepository
) {
    suspend operator fun invoke() = repository.deleteBoughtItems()
}
