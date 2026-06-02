package com.example.testing.domain.model

data class DishSuggestion(
    val title: String,
    val usedProducts: List<String>,
    val missingProducts: List<String>,
    val timeMinutes: Int,
    val description: String
)
