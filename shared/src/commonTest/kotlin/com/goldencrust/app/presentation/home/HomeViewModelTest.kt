package com.goldencrust.app.presentation.home

import app.cash.turbine.test
import com.goldencrust.app.domain.auth.logout.LogoutUseCase
import com.goldencrust.app.testing.FakeAuthRepository
import com.goldencrust.app.testing.ViewModelTest
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HomeViewModelTest : ViewModelTest() {
    private val auth = FakeAuthRepository()
    private fun createViewModel() = HomeViewModel(LogoutUseCase(auth))

    @Test
    fun initialStateIsMenuTabAndNotLoggingOut() {
        val state = createViewModel().state.value

        assertEquals(HomeTab.Menu, state.selectedTab)
        assertFalse(state.isLoggingOut)
    }

    @Test
    fun tabSelectedChangesSelectedTab() {
        val viewModel = createViewModel()

        viewModel.onAction(HomeAction.TabSelected(HomeTab.Favorites))

        assertEquals(HomeTab.Favorites, viewModel.state.value.selectedTab)
    }

    @Test
    fun logoutCallsRepositoryAndNavigatesToLogin() = runTest {
        val viewModel = createViewModel()

        viewModel.events.test {
            viewModel.onAction(HomeAction.Logout)

            assertEquals(HomeEvent.NavigateToLogin, awaitItem())
        }
        assertEquals(1, auth.logoutCalls)
        assertFalse(viewModel.state.value.isLoggingOut)
    }

    @Test
    fun isLoggingOutIsTrueWhileLogoutIsInProgress() = runTest {
        val gate = CompletableDeferred<Unit>()
        auth.logoutGate = gate
        val viewModel = createViewModel()

        viewModel.onAction(HomeAction.Logout)
        runCurrent()

        assertTrue(viewModel.state.value.isLoggingOut)

        gate.complete(Unit)
        advanceUntilIdle()

        assertFalse(viewModel.state.value.isLoggingOut)
    }

    @Test
    fun secondLogoutWhileInProgressIsIgnored() = runTest {
        val gate = CompletableDeferred<Unit>()
        auth.logoutGate = gate
        val viewModel = createViewModel()

        viewModel.onAction(HomeAction.Logout)
        runCurrent()
        viewModel.onAction(HomeAction.Logout)
        runCurrent()

        gate.complete(Unit)
        advanceUntilIdle()

        assertEquals(1, auth.logoutCalls)
        viewModel.events.test {
            assertEquals(HomeEvent.NavigateToLogin, awaitItem())
        }
    }
}