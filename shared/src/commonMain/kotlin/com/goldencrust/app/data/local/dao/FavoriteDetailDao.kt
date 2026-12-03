package com.goldencrust.app.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import com.goldencrust.app.data.local.entity.FavoriteDetailEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDetailDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(detail: FavoriteDetailEntity)

    @Update
    suspend fun update(detail: FavoriteDetailEntity)

    @Query("DELETE FROM favorite_details WHERE menuItemId = :menuItemId")
    suspend fun deleteById(menuItemId: Long)

    @Query("SELECT * FROM favorite_details")
    fun observeAll(): Flow<List<FavoriteDetailEntity>>
}