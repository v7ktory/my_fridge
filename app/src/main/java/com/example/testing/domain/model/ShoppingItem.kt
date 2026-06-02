package com.example.testing.domain.model

data class ShoppingItem(
    val id: Long = 0,
    val name: String,
    val quantity: Double? = null,
    val unit: String? = null,
    val isBought: Boolean = false
)
