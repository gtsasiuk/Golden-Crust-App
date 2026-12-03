package com.goldencrust.app.presentation.home

enum class HomeTab { Menu, Favorites }

data class HomeState(
    val isLoggingOut: Boolean = false,
    val selectedTab: HomeTab = HomeTab.Menu,
)