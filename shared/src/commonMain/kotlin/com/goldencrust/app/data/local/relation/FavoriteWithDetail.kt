package com.goldencrust.app.data.local.relation

import androidx.room3.Embedded
import androidx.room3.Relation
import com.goldencrust.app.data.local.entity.FavoriteCategoryEntity
import com.goldencrust.app.data.local.entity.FavoriteDetailEntity
import com.goldencrust.app.data.local.entity.FavoriteMenuItemEntity

data class FavoriteWithDetail(
    @Embedded val item: FavoriteMenuItemEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["menuItemId"])
    val detail: FavoriteDetailEntity?,
    @Relation(parentColumns = ["categoryId"], entityColumns = ["id"])
    val category: FavoriteCategoryEntity?,
)