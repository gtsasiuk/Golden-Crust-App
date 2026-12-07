package com.goldencrust.app.presentation.onboarding

import app.cash.turbine.test
import com.goldencrust.app.domain.onboarding.edit.SetOnboardingCompletedUseCase
import com.goldencrust.app.testing.FakeOnboardingRepository
import com.goldencrust.app.testing.ViewModelTest
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class OnboardingViewModelTest : ViewModelTest() {
    private val repository = FakeOnboardingRepository()
    private fun createViewModel() = OnboardingViewModel(SetOnboardingCompletedUseCase(repository))

    @Test
    fun initialPageIsZero() {
        assertEquals(0, createViewModel().state.value.currentPage)
    }

    @Test
    fun pageChangedUpdatesState() {
        val viewModel = createViewModel()

        viewModel.onAction(OnboardingAction.PageChanged(2))

        assertEquals(2, viewModel.state.value.currentPage)
    }

    @Test
    fun skipMarksOnboardingCompletedAndNavigatesToLogin() = runTest {
        val viewModel = createViewModel()

        viewModel.events.test {
            viewModel.onAction(OnboardingAction.Skip)

            assertEquals(OnboardingEvent.NavigateToLogin, awaitItem())
        }
        assertTrue(repository.completed)
    }

    @Test
    fun finishMarksOnboardingCompletedAndNavigatesToLogin() = runTest {
        val viewModel = createViewModel()

        viewModel.events.test {
            viewModel.onAction(OnboardingAction.Finish)

            assertEquals(OnboardingEvent.NavigateToLogin, awaitItem())
        }
        assertTrue(repository.completed)
    }

    @Test
    fun changingPagesDoesNotCompleteOnboarding() = runTest {
        val viewModel = createViewModel()

        viewModel.onAction(OnboardingAction.PageChanged(1))
        viewModel.onAction(OnboardingAction.PageChanged(3))

        assertFalse(repository.completed)
    }
}