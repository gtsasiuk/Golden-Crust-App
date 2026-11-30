package com.goldencrust.app.data.menu.dto

import kotlinx.serialization.Serializable

@Serializable
data class MenuItemDto(
    val id: Long,
    val categoryId: Long,
    val name: String,
    val price: Double,
    val isAvailable: Boolean,
    val primaryImageUrl: String? = null,
)

@Serializable
data class PagedDto<T>(
    val items: List<T>,
    val totalCount: Int,
    val page: Int,
    val pageSize: Int,
    val hasNext: Boolean,
)