package com.example.testing.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.testing.data.local.dao.ProductDao
import com.example.testing.data.local.dao.ShoppingItemDao
import com.example.testing.data.local.entity.ProductEntity
import com.example.testing.data.local.entity.ShoppingItemEntity

@Database(
    entities = [
        ProductEntity::class,
        ShoppingItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FridgeDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun shoppingItemDao(): ShoppingItemDao
}
