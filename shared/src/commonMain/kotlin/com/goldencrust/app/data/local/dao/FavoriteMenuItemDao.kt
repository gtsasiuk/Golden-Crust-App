package com.goldencrust.app.data.local.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Query
import androidx.room3.Upsert
import androidx.room3.Transaction
import com.goldencrust.app.data.local.relation.FavoriteWithDetail
import com.goldencrust.app.data.local.relation.FavoriteWithImages
import com.goldencrust.app.data.local.entity.FavoriteMenuItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteMenuItemDao {
    @Upsert
    suspend fun insert(item: FavoriteMenuItemEntity)

    @Delete
    suspend fun delete(item: FavoriteMenuItemEntity)

    @Query("DELETE FROM favorite_menu_items WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_menu_items WHERE id = :id)")
    suspend fun exists(id: Long): Boolean

    @Query("SELECT * FROM favorite_menu_items ORDER BY name")
    fun observeAll(): Flow<List<FavoriteMenuItemEntity>>

    @Query("SELECT id FROM favorite_menu_items")
    fun observeIds(): Flow<List<Long>>

    @Transaction
    @Query("SELECT * FROM favorite_menu_items ORDER BY addedAt DESC, name")
    fun observeFavoriteWithDetail(): Flow<List<FavoriteWithDetail>>

    @Transaction
    @Query("SELECT * FROM favorite_menu_items ORDER BY addedAt DESC, name")
    fun observeFavoriteWithImages(): Flow<List<FavoriteWithImages>>
}