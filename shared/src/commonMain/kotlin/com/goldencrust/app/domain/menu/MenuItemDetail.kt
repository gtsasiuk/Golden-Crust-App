package com.goldencrust.app.domain.menu

data class MenuItemDetail(
    val id: Long,
    val categoryName: String,
    val name: String,
    val price: Double,
    val isAvailable: Boolean,
    val description: String?,
    val ingredients: String?,
    val weightGrams: Int?,
    val calories: Int?,
    val imageUrl: String?,
    val tags: List<String>,
)