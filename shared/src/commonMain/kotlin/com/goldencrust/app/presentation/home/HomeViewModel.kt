package com.goldencrust.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.goldencrust.app.domain.auth.logout.LogoutUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val logout: LogoutUseCase,
) : ViewModel() {
    private val log = Logger.withTag("HomeVM")

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _events = Channel<HomeEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onAction(action: HomeAction) {
        when (action) {
            HomeAction.Logout -> logoutUser()
            is HomeAction.TabSelected -> _state.update { it.copy(selectedTab = action.tab) }
        }
    }

    private fun logoutUser() {
        if (_state.value.isLoggingOut) return
        _state.update { it.copy(isLoggingOut = true) }
        viewModelScope.launch {
            try {
                logout()
            } finally {
                _state.update { it.copy(isLoggingOut = false) }
            }
            log.i { "Logged out" }
            _events.send(HomeEvent.NavigateToLogin)
        }
    }
}