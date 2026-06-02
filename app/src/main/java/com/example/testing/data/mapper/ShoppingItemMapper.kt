package com.example.testing.data.mapper

import com.example.testing.data.local.entity.ShoppingItemEntity
import com.example.testing.domain.model.ShoppingItem

fun ShoppingItemEntity.toDomain(): ShoppingItem = ShoppingItem(
    id = id,
    name = name,
    quantity = quantity,
    unit = unit,
    isBought = isBought
)

fun ShoppingItem.toEntity(): ShoppingItemEntity = ShoppingItemEntity(
    id = id,
    name = name,
    quantity = quantity,
    unit = unit,
    isBought = isBought
)
