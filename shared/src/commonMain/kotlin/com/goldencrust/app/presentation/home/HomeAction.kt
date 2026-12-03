package com.goldencrust.app.presentation.home

sealed interface HomeAction {
    data object Logout : HomeAction
    data class TabSelected(val tab: HomeTab) : HomeAction
}