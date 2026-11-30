package com.goldencrust.app.data.menu

import com.goldencrust.app.data.menu.dto.ImageDto
import com.goldencrust.app.data.menu.dto.MenuItemDetailDto
import com.goldencrust.app.data.menu.dto.MenuItemDto
import com.goldencrust.app.data.menu.dto.PagedDto
import com.goldencrust.app.domain.menu.MenuItem
import com.goldencrust.app.domain.menu.MenuItemDetail
import com.goldencrust.app.domain.menu.MenuPage

internal fun MenuItemDto.toDomain() = MenuItem(
    id = id,
    categoryId = categoryId,
    name = name,
    price = price,
    isAvailable = isAvailable,
    imageUrl = primaryImageUrl,
)

internal fun PagedDto<MenuItemDto>.toDomain() = MenuPage(
    items = items.map { it.toDomain() },
    page = page,
    hasNext = hasNext,
)

internal fun MenuItemDetailDto.toDomain() = MenuItemDetail(
    id = id,
    categoryName = categoryName,
    name = name,
    price = price,
    isAvailable = isAvailable,
    description = description,
    ingredients = ingredients,
    weightGrams = weightGrams,
    calories = calories,
    imageUrl = images
        .sortedWith(compareByDescending<ImageDto> { it.isPrimary }.thenBy { it.sortOrder })
        .firstOrNull()?.url,
    tags = tags.map { it.name },
)