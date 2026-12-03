package com.goldencrust.app.data.local.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "favorite_images",
    foreignKeys = [
        ForeignKey(
            entity = FavoriteMenuItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["menuItemId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("menuItemId")]
)
data class FavoriteImageEntity(
    @PrimaryKey val id: Long,
    val menuItemId: Long,
    val url: String,
    val isPrimary: Boolean,
    val sortOrder: Int,
)