package com.goldencrust.app.presentation.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.goldencrust.app.domain.favorites.FavoriteItem
import com.goldencrust.app.domain.favorites.ObserveFavoritesUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class FavoritesState(
    val isLoading: Boolean = true,
    val items: List<FavoriteItem> = emptyList(),
    val hasError: Boolean = false,
)

class FavoritesViewModel(
    observeFavorites: ObserveFavoritesUseCase,
) : ViewModel() {
    private val log = Logger.withTag("FavoritesVM")

    val state: StateFlow<FavoritesState> = observeFavorites()
        .map { FavoritesState(isLoading = false, items = it) }
        .catch { e ->
            log.e(e) { "Failed to read favorites" }
            emit(FavoritesState(isLoading = false, hasError = true))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FavoritesState(),
        )
}