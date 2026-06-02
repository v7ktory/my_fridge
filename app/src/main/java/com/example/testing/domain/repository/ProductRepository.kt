package com.example.testing.domain.repository

import com.example.testing.domain.model.Product
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    fun observeProducts(): Flow<List<Product>>
    fun observeProductById(id: Long): Flow<Product?>
    suspend fun addProduct(product: Product)
    suspend fun updateProduct(product: Product)
    suspend fun deleteProduct(product: Product)
    suspend fun getProductsExpiringBefore(timestamp: Long): List<Product>
}
