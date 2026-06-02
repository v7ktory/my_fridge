package com.example.testing.domain.model

enum class ProductStatus(val title: String) {
    FRESH("Свежий"),
    EXPIRING_SOON("Скоро истекает"),
    EXPIRED("Просрочен")
}

fun Product.status(): ProductStatus = when {
    isExpired() -> ProductStatus.EXPIRED
    isExpiringSoon() -> ProductStatus.EXPIRING_SOON
    else -> ProductStatus.FRESH
}
