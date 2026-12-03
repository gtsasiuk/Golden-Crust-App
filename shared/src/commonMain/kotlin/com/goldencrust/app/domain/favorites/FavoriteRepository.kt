package com.goldencrust.app.domain.favorites

import kotlinx.coroutines.flow.Flow

interface FavoriteRepository {
    fun observeFavorites(): Flow<List<FavoriteItem>>
    fun observeFavoriteIds(): Flow<Set<Long>>

    suspend fun toggle(id: Long): Result<Boolean>
}