package com.goldencrust.app.data.favorites

import com.goldencrust.app.data.local.entity.FavoriteCategoryEntity
import com.goldencrust.app.data.local.entity.FavoriteDetailEntity
import com.goldencrust.app.data.local.entity.FavoriteImageEntity
import com.goldencrust.app.data.local.entity.FavoriteMenuItemEntity
import com.goldencrust.app.data.local.relation.FavoriteWithDetail
import com.goldencrust.app.data.local.relation.FavoriteWithImages
import com.goldencrust.app.data.menu.dto.MenuItemDetailDto
import com.goldencrust.app.domain.favorites.FavoriteItem

// ---------- DTO -> Entity (знімок з мережі) ----------
internal fun MenuItemDetailDto.toItemEntity(addedAt: Long) = FavoriteMenuItemEntity(
    id = id,
    categoryId = categoryId,
    name = name,
    price = price,
    inStock = isAvailable,
    addedAt = addedAt,
)

internal fun MenuItemDetailDto.toCategoryEntity() = FavoriteCategoryEntity(
    id = categoryId,
    name = categoryName,
)

internal fun MenuItemDetailDto.toDetailEntity() = FavoriteDetailEntity(
    menuItemId = id,
    description = description,
    ingredients = ingredients,
    weightGrams = weightGrams,
    calories = calories,
)

internal fun MenuItemDetailDto.toImageEntities() = images.map {
    FavoriteImageEntity(
        id = it.id,
        menuItemId = id,
        url = it.url,
        isPrimary = it.isPrimary,
        sortOrder = it.sortOrder,
    )
}

// ---------- Relation -> Domain ----------
internal fun combineFavorites(
    withDetail: List<FavoriteWithDetail>,
    withImages: List<FavoriteWithImages>,
): List<FavoriteItem> {
    val imagesById = withImages.associate { it.item.id to it.images }
    return withDetail.map { row ->
        val item = row.item
        val detail = row.detail
        FavoriteItem(
            id = item.id,
            categoryId = item.categoryId,
            categoryName = row.category?.name.orEmpty(),
            name = item.name,
            price = item.price,
            isAvailable = item.inStock,
            description = detail?.description,
            ingredients = detail?.ingredients,
            weightGrams = detail?.weightGrams,
            calories = detail?.calories,
            imageUrl = imagesById[item.id].orEmpty()
                .sortedWith(compareByDescending<FavoriteImageEntity> { it.isPrimary }.thenBy { it.sortOrder })
                .firstOrNull()?.url,
        )
    }
}