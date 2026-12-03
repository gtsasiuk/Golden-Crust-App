package com.goldencrust.app.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "favorite_menu_items")
data class FavoriteMenuItemEntity(
    @PrimaryKey val id: Long,
    val categoryId: Long,
    val name: String,
    val price: Double,
    val isAvailable: Boolean,
    @ColumnInfo(defaultValue = "0") val addedAt: Long = 0L,
)