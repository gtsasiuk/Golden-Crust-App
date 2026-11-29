package com.goldencrust.app.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.goldencrust.app.domain.auth.session.IsLoggedInUseCase
import com.goldencrust.app.domain.onboarding.obtain.IsOnboardingCompletedUseCase
import com.goldencrust.app.presentation.navigation.Route
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class MainViewModel(
    private val isOnboardingCompleted: IsOnboardingCompletedUseCase,
    private val isLoggedIn: IsLoggedInUseCase,
) : ViewModel() {
    private val log = Logger.withTag("MainVM")

    /** null = ще визначаємо (читаємо токени). */
    private val _startRoute = MutableStateFlow<Route?>(null)
    val startRoute: StateFlow<Route?> = _startRoute.asStateFlow()

    init {
        viewModelScope.launch {
            _startRoute.value = when {
                !isOnboardingCompleted() -> Route.Onboarding
                isLoggedInSafely() -> Route.Home
                else -> Route.Login
            }
            log.i { "Start route = ${_startRoute.value}" }
        }
    }

    /** Збій сховища не має залишати застосунок на порожньому екрані: у такому разі йдемо на логін. */
    private suspend fun isLoggedInSafely(): Boolean = try {
        isLoggedIn()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        log.e(e) { "Failed to read session, falling back to login" }
        false
    }
}