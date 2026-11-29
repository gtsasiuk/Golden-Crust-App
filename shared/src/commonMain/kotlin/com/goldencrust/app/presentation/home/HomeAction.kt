package com.goldencrust.app.presentation.home

sealed interface HomeAction {
    data object Logout : HomeAction
}