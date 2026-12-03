package com.goldencrust.app.domain.favorites

import kotlinx.coroutines.flow.Flow

class ObserveFavoritesUseCase(private val repository: FavoriteRepository) {
    operator fun invoke(): Flow<List<FavoriteItem>> = repository.observeFavorites()
}

class ObserveFavoriteIdsUseCase(private val repository: FavoriteRepository) {
    operator fun invoke(): Flow<Set<Long>> = repository.observeFavoriteIds()
}

class ToggleFavoriteUseCase(private val repository: FavoriteRepository) {
    suspend operator fun invoke(id: Long): Result<Boolean> = repository.toggle(id)
}