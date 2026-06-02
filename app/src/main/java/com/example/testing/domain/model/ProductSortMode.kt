package com.example.testing.domain.model

enum class ProductSortMode(val displayName: String) {
    EXPIRATION_DATE("По сроку"),
    QUANTITY("По количеству"),
    NAME("По названию")
}
