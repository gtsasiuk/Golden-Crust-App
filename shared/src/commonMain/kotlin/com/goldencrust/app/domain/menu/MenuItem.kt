package com.goldencrust.app.domain.menu

data class MenuItem(
    val id: Long,
    val categoryId: Long,
    val name: String,
    val price: Double,
    val isAvailable: Boolean,
    val imageUrl: String?,
)

data class MenuPage(
    val items: List<MenuItem>,
    val page: Int,
    val hasNext: Boolean,
)