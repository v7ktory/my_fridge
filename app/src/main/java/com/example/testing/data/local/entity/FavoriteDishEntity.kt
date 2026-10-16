package com.example.testing.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_dishes")
data class FavoriteDishEntity(
    @PrimaryKey val payload: String,
    val savedAt: Long
)
