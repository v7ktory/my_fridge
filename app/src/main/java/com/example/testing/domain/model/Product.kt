package com.example.testing.domain.model

import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

data class Product(
    val id: Long = 0,
    val name: String,
    val category: ProductCategory,
    val quantity: Double,
    val unit: String,
    val purchaseDate: Long,
    val expirationDate: Long,
    val imageUri: String? = null,
    val note: String? = null
) {
    fun isExpired(): Boolean = daysUntilExpiration() < 0

    fun isExpiringSoon(days: Int = 3): Boolean {
        val daysLeft = daysUntilExpiration()
        return daysLeft in 0..days.toLong()
    }

    fun daysUntilExpiration(): Long {
        val zone = ZoneId.systemDefault()
        val today = Instant.ofEpochMilli(System.currentTimeMillis()).atZone(zone).toLocalDate()
        val expiration = Instant.ofEpochMilli(expirationDate).atZone(zone).toLocalDate()
        return ChronoUnit.DAYS.between(today, expiration)
    }
}
