package com.example.testing.di

import android.content.Context
import androidx.room.Room
import com.example.testing.data.local.dao.ProductDao
import com.example.testing.data.local.dao.ShoppingItemDao
import com.example.testing.data.local.database.FridgeDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): FridgeDatabase {
        return Room.databaseBuilder(
            context,
            FridgeDatabase::class.java,
            "home_fridge.db"
        ).build()
    }

    @Provides
    fun provideProductDao(database: FridgeDatabase): ProductDao = database.productDao()

    @Provides
    fun provideShoppingItemDao(database: FridgeDatabase): ShoppingItemDao = database.shoppingItemDao()
}
