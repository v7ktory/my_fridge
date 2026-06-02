package com.example.testing.data.repository

import android.content.Context
import com.example.testing.data.local.dao.ProductDao
import com.example.testing.data.mapper.toDomain
import com.example.testing.data.mapper.toEntity
import com.example.testing.domain.model.Product
import com.example.testing.domain.repository.ProductRepository
import com.example.testing.widget.FridgeWidgetUpdater
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class ProductRepositoryImpl @Inject constructor(
    private val productDao: ProductDao,
    @param:ApplicationContext private val context: Context
) : ProductRepository {

    override fun observeProducts(): Flow<List<Product>> {
        return productDao.observeProducts().map { entities -> entities.map { it.toDomain() } }
    }

    override fun observeProductById(id: Long): Flow<Product?> {
        return productDao.observeProductById(id).map { it?.toDomain() }
    }

    override suspend fun addProduct(product: Product) {
        productDao.insertProduct(product.copy(id = 0).toEntity())
        refreshWidget()
    }

    override suspend fun updateProduct(product: Product) {
        productDao.updateProduct(product.toEntity())
        refreshWidget()
    }

    override suspend fun deleteProduct(product: Product) {
        productDao.deleteProduct(product.toEntity())
        refreshWidget()
    }

    override suspend fun getProductsExpiringBefore(timestamp: Long): List<Product> {
        return productDao.getProductsExpiringBefore(timestamp).map { it.toDomain() }
    }

    private suspend fun refreshWidget() {
        val products = productDao.getAllProducts().map { it.toDomain() }
        FridgeWidgetUpdater.updateSnapshot(context, products)
    }
}
