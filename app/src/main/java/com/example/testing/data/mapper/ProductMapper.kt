package com.example.testing.data.mapper

import com.example.testing.data.local.entity.ProductEntity
import com.example.testing.domain.model.Product
import com.example.testing.domain.model.ProductCategory

fun ProductEntity.toDomain(): Product {
    val mappedCategory = runCatching { ProductCategory.valueOf(category) }
        .getOrDefault(ProductCategory.OTHER)
    return Product(
        id = id,
        name = name,
        category = mappedCategory,
        quantity = quantity,
        unit = unit,
        purchaseDate = purchaseDate,
        expirationDate = expirationDate,
        imageUri = imageUri,
        note = note
    )
}

fun Product.toEntity(): ProductEntity = ProductEntity(
    id = id,
    name = name,
    category = category.name,
    quantity = quantity,
    unit = unit,
    purchaseDate = purchaseDate,
    expirationDate = expirationDate,
    imageUri = imageUri,
    note = note
)
