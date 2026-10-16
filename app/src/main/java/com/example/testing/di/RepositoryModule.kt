package com.example.testing.di

import com.example.testing.data.repository.FavoriteDishRepositoryImpl
import com.example.testing.domain.repository.FavoriteDishRepository
import com.example.testing.data.repository.GeminiDishSuggestionRepositoryImpl
import com.example.testing.data.repository.ProductRepositoryImpl
import com.example.testing.data.repository.ShoppingRepositoryImpl
import com.example.testing.domain.repository.DishSuggestionRepository
import com.example.testing.domain.repository.ProductRepository
import com.example.testing.domain.repository.ShoppingRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindFavoriteDishRepository(impl: FavoriteDishRepositoryImpl): FavoriteDishRepository

    @Binds
    @Singleton
    abstract fun bindProductRepository(impl: ProductRepositoryImpl): ProductRepository

    @Binds
    @Singleton
    abstract fun bindShoppingRepository(impl: ShoppingRepositoryImpl): ShoppingRepository

    @Binds
    @Singleton
    abstract fun bindDishSuggestionRepository(
        impl: GeminiDishSuggestionRepositoryImpl
    ): DishSuggestionRepository
}
