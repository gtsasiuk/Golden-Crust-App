package com.goldencrust.app.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import com.goldencrust.app.data.local.entity.FavoriteImageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteImageDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(images: List<FavoriteImageEntity>)

    @Update
    suspend fun update(image: FavoriteImageEntity)

    @Query("DELETE FROM favorite_images WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM favorite_images WHERE menuItemId = :menuItemId")
    suspend fun deleteByMenuItemId(menuItemId: Long)

    @Query("SELECT * FROM favorite_images ORDER BY menuItemId, sortOrder")
    fun observeAll(): Flow<List<FavoriteImageEntity>>
}