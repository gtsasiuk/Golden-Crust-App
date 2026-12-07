package com.goldencrust.app.testing

import com.goldencrust.app.domain.favorites.FavoriteItem
import com.goldencrust.app.domain.favorites.FavoriteRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow

class FakeFavoriteRepository : FavoriteRepository {
    private val ids = MutableStateFlow<Set<Long>>(emptySet())

    val favoriteItems = MutableStateFlow<List<FavoriteItem>>(emptyList())
    var observeFavoritesError: Throwable? = null

    var toggleError: Throwable? = null
    var toggleGate: CompletableDeferred<Unit>? = null
    val toggleCalls = mutableListOf<Long>()

    fun setFavoriteIds(vararg values: Long) {
        ids.value = values.toSet()
    }

    override fun observeFavorites(): Flow<List<FavoriteItem>> =
        observeFavoritesError?.let { e -> flow<List<FavoriteItem>> { throw e } } ?: favoriteItems

    override fun observeFavoriteIds(): Flow<Set<Long>> = ids

    override suspend fun toggle(id: Long): Result<Boolean> {
        toggleCalls += id
        toggleGate?.await()
        toggleError?.let { return Result.failure(it) }
        val added = id !in ids.value
        ids.value = if (added) ids.value + id else ids.value - id
        return Result.success(added)
    }
}