package com.goldencrust.app.domain.favorites

data class FavoriteItem(
    val id: Long,
    val categoryId: Long,
    val categoryName: String,
    val name: String,
    val price: Double,
    val isAvailable: Boolean,
    val description: String?,
    val ingredients: String?,
    val weightGrams: Int?,
    val calories: Int?,
    val imageUrl: String?,
)