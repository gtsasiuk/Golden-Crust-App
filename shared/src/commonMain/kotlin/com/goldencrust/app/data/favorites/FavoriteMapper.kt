package com.goldencrust.app.data.favorites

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
    isAvailable = isAvailable,
    addedAt = addedAt,
)

internal fun MenuItemDetailDto.toDetailEntity() = FavoriteDetailEntity(
    menuItemId = id,
    categoryName = categoryName,
    description = description,
    ingredients = ingredients,
    weightGrams = weightGrams,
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
// @Relation не гарантує порядок дітей, тому «головну» картинку вибираємо самі
// (так само, як у MenuMapper для мережевих даних).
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
            categoryName = detail?.categoryName.orEmpty(),
            name = item.name,
            price = item.price,
            isAvailable = item.isAvailable,
            description = detail?.description,
            ingredients = detail?.ingredients,
            weightGrams = detail?.weightGrams,
            imageUrl = imagesById[item.id].orEmpty()
                .sortedWith(compareByDescending<FavoriteImageEntity> { it.isPrimary }.thenBy { it.sortOrder })
                .firstOrNull()?.url,
        )
    }
}