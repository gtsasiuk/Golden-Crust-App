package com.goldencrust.app.data.local.dao

import androidx.room3.Dao
import androidx.room3.Upsert
import com.goldencrust.app.data.local.entity.FavoriteCategoryEntity

@Dao
interface FavoriteCategoryDao {
    @Upsert
    suspend fun upsert(category: FavoriteCategoryEntity)
}