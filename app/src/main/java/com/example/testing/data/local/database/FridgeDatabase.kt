package com.example.testing.data.local.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.testing.data.local.dao.FavoriteDishDao
import com.example.testing.data.local.entity.FavoriteDishEntity
import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.testing.data.local.dao.ProductDao
import com.example.testing.data.local.dao.ShoppingItemDao
import com.example.testing.data.local.entity.ProductEntity
import com.example.testing.data.local.entity.ShoppingItemEntity

@Database(
    entities = [
        ProductEntity::class,
        ShoppingItemEntity::class,
        FavoriteDishEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class FridgeDatabase : RoomDatabase() {
    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `favorite_dishes` (`payload` TEXT NOT NULL, `savedAt` INTEGER NOT NULL, PRIMARY KEY(`payload`))")
            }
        }
    }

    abstract fun favoriteDishDao(): FavoriteDishDao
    abstract fun productDao(): ProductDao
    abstract fun shoppingItemDao(): ShoppingItemDao
}
