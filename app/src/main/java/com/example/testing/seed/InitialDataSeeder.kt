package com.example.testing.seed

import android.content.Context
import com.example.testing.data.local.dao.ProductDao
import com.example.testing.data.local.entity.ProductEntity
import com.example.testing.data.mapper.toDomain
import com.example.testing.domain.model.ProductCategory
import com.example.testing.widget.FridgeWidgetUpdater
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InitialDataSeeder @Inject constructor(
    private val productDao: ProductDao,
    @param:ApplicationContext private val context: Context
) {
    suspend fun seedIfNeeded() {
        if (productDao.countProducts() > 0) {
            FridgeWidgetUpdater.updateSnapshot(
                context = context,
                products = productDao.getAllProducts().map { it.toDomain() }
            )
            return
        }

        val today = LocalDate.now()
        val demoProducts = listOf(
            ProductEntity(
                name = "Молоко",
                category = ProductCategory.DAIRY.name,
                quantity = 1.0,
                unit = "л",
                purchaseDate = today.minusDays(1).toMillis(),
                expirationDate = today.plusDays(1).toMillis(),
                imageUri = null,
                note = "Открыть после завтрака"
            ),
            ProductEntity(
                name = "Яйца",
                category = ProductCategory.GROCERY.name,
                quantity = 10.0,
                unit = "шт",
                purchaseDate = today.minusDays(3).toMillis(),
                expirationDate = today.plusDays(10).toMillis(),
                imageUri = null,
                note = null
            ),
            ProductEntity(
                name = "Сыр",
                category = ProductCategory.DAIRY.name,
                quantity = 250.0,
                unit = "г",
                purchaseDate = today.minusDays(2).toMillis(),
                expirationDate = today.plusDays(5).toMillis(),
                imageUri = null,
                note = "Хранить в контейнере"
            ),
            ProductEntity(
                name = "Помидоры",
                category = ProductCategory.VEGETABLES.name,
                quantity = 6.0,
                unit = "шт",
                purchaseDate = today.minusDays(1).toMillis(),
                expirationDate = today.plusDays(2).toMillis(),
                imageUri = null,
                note = null
            ),
            ProductEntity(
                name = "Курица",
                category = ProductCategory.MEAT.name,
                quantity = 1.2,
                unit = "кг",
                purchaseDate = today.minusDays(4).toMillis(),
                expirationDate = today.minusDays(1).toMillis(),
                imageUri = null,
                note = "Проверить перед готовкой"
            )
        )
        demoProducts.forEach { productDao.insertProduct(it) }
        FridgeWidgetUpdater.updateSnapshot(
            context = context,
            products = productDao.getAllProducts().map { it.toDomain() }
        )
    }

    private fun LocalDate.toMillis(): Long {
        return atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
}
