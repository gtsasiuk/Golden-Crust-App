package com.goldencrust.app.presentation.menu

import com.goldencrust.app.domain.common.ApiError
import com.goldencrust.app.domain.menu.MenuItemDetail

data class MenuState(
    val selectedItemId: Long? = null,
    val detail: DetailState = DetailState.Idle,
    val favoriteIds: Set<Long> = emptySet(),
    val togglingIds: Set<Long> = emptySet(),
)

sealed interface DetailState {
    data object Idle : DetailState
    data object Loading : DetailState
    data class Loaded(val item: MenuItemDetail) : DetailState
    data class Error(val error: ApiError) : DetailState
}