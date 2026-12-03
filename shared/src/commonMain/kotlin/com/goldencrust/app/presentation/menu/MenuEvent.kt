package com.goldencrust.app.presentation.menu

import com.goldencrust.app.domain.common.ApiError

sealed interface MenuEvent {
    data class ShowError(val error: ApiError) : MenuEvent
}