package com.goldencrust.app.presentation.home

sealed interface HomeEvent {
    data object NavigateToLogin : HomeEvent
}