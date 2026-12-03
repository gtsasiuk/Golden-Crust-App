package com.goldencrust.app.data.local.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.PrimaryKey

@Entity(
    tableName = "favorite_details",
    foreignKeys = [
        ForeignKey(
            entity = FavoriteMenuItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["menuItemId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class FavoriteDetailEntity(
    @PrimaryKey val menuItemId: Long,
    val categoryName: String,
    val description: String?,
    val ingredients: String?,
    val weightGrams: Int?,
)