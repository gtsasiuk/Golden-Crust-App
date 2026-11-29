package com.goldencrust.app.presentation.login

import com.goldencrust.app.domain.auth.AuthError

sealed interface LoginEvent {
    data object NavigateToHome : LoginEvent
    data class ShowError(val error: AuthError) : LoginEvent
}