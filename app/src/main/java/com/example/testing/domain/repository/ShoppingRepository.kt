package com.example.testing.domain.repository

import com.example.testing.domain.model.ShoppingItem
import kotlinx.coroutines.flow.Flow

interface ShoppingRepository {
    fun observeShoppingItems(): Flow<List<ShoppingItem>>
    suspend fun addShoppingItem(item: ShoppingItem)
    suspend fun updateShoppingItem(item: ShoppingItem)
    suspend fun deleteShoppingItem(item: ShoppingItem)
    suspend fun deleteBoughtItems()
}
