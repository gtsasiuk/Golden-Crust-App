package com.goldencrust.app.presentation.main

import com.goldencrust.app.domain.auth.session.IsLoggedInUseCase
import com.goldencrust.app.domain.onboarding.obtain.IsOnboardingCompletedUseCase
import com.goldencrust.app.presentation.navigation.Route
import com.goldencrust.app.testing.FakeAuthRepository
import com.goldencrust.app.testing.FakeOnboardingRepository
import com.goldencrust.app.testing.ViewModelTest
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MainViewModelTest : ViewModelTest() {
    private val onboarding = FakeOnboardingRepository()
    private val auth = FakeAuthRepository()

    private fun createViewModel() = MainViewModel(
        isOnboardingCompleted = IsOnboardingCompletedUseCase(onboarding),
        isLoggedIn = IsLoggedInUseCase(auth),
    )

    @Test
    fun startRouteIsNullUntilDecisionIsMade() = runTest {
        val viewModel = createViewModel()

        assertNull(viewModel.startRoute.value)

        advanceUntilIdle()

        assertEquals(Route.Onboarding, viewModel.startRoute.value)
    }

    @Test
    fun onboardingNotCompletedStartsOnboarding() = runTest {
        onboarding.completed = false
        auth.loggedIn = true

        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(Route.Onboarding, viewModel.startRoute.value)
    }

    @Test
    fun completedOnboardingAndActiveSessionStartsHome() = runTest {
        onboarding.completed = true
        auth.loggedIn = true

        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(Route.Home, viewModel.startRoute.value)
    }

    @Test
    fun completedOnboardingWithoutSessionStartsLogin() = runTest {
        onboarding.completed = true
        auth.loggedIn = false

        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(Route.Login, viewModel.startRoute.value)
    }

    @Test
    fun sessionStorageFailureFallsBackToLogin() = runTest {
        onboarding.completed = true
        auth.isLoggedInError = IllegalStateException("keystore is broken")

        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(Route.Login, viewModel.startRoute.value)
    }
}