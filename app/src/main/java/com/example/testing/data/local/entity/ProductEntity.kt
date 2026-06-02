package com.example.testing.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val category: String,
    val quantity: Double,
    val unit: String,
    val purchaseDate: Long,
    val expirationDate: Long,
    val imageUri: String?,
    val note: String?
)
