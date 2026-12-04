package com.goldencrust.app.data.local.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "favorite_categories")
data class FavoriteCategoryEntity(
    @PrimaryKey val id: Long,
    val name: String,
)