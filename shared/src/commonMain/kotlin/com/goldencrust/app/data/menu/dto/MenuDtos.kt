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

@Serializable
data class ImageDto(
    val id: Long,
    val url: String,
    val isPrimary: Boolean = false,
    val sortOrder: Int = 0,
)

@Serializable
data class TagDto(
    val id: Long,
    val name: String,
)

@Serializable
data class MenuItemDetailDto(
    val id: Long,
    val categoryId: Long,
    val categoryName: String = "",
    val name: String,
    val price: Double,
    val isAvailable: Boolean,
    val description: String? = null,
    val ingredients: String? = null,
    val weightGrams: Int? = null,
    val calories: Int? = null,
    val images: List<ImageDto> = emptyList(),
    val tags: List<TagDto> = emptyList(),
)