package com.goldencrust.app.presentation.menu

sealed interface MenuAction {
    data class ItemClicked(val id: Long) : MenuAction
    data object DetailRetry : MenuAction
    data object DetailClosed : MenuAction
    data class ToggleFavorite(val id: Long) : MenuAction
}