package com.goldencrust.app.data.local.relation

import androidx.room3.Embedded
import androidx.room3.Relation
import com.goldencrust.app.data.local.entity.FavoriteImageEntity
import com.goldencrust.app.data.local.entity.FavoriteMenuItemEntity

data class FavoriteWithImages(
    @Embedded val item: FavoriteMenuItemEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["menuItemId"])
    val images: List<FavoriteImageEntity>,
)