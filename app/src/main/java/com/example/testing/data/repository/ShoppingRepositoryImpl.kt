package com.example.testing.data.repository

import com.example.testing.data.local.dao.ShoppingItemDao
import com.example.testing.data.mapper.toDomain
import com.example.testing.data.mapper.toEntity
import com.example.testing.domain.model.ShoppingItem
import com.example.testing.domain.repository.ShoppingRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class ShoppingRepositoryImpl @Inject constructor(
    private val shoppingItemDao: ShoppingItemDao
) : ShoppingRepository {

    override fun observeShoppingItems(): Flow<List<ShoppingItem>> {
        return shoppingItemDao.observeShoppingItems().map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun addShoppingItem(item: ShoppingItem) {
        shoppingItemDao.insertShoppingItem(item.copy(id = 0).toEntity())
    }

    override suspend fun updateShoppingItem(item: ShoppingItem) {
        shoppingItemDao.updateShoppingItem(item.toEntity())
    }

    override suspend fun deleteShoppingItem(item: ShoppingItem) {
        shoppingItemDao.deleteShoppingItem(item.toEntity())
    }

    override suspend fun deleteBoughtItems() {
        shoppingItemDao.deleteBoughtItems()
    }
}
