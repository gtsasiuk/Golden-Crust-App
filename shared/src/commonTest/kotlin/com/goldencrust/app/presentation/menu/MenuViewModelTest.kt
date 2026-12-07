package com.goldencrust.app.presentation.menu

import app.cash.turbine.test
import com.goldencrust.app.domain.common.ApiError
import com.goldencrust.app.domain.common.ApiException
import com.goldencrust.app.domain.favorites.ObserveFavoriteIdsUseCase
import com.goldencrust.app.domain.favorites.ToggleFavoriteUseCase
import com.goldencrust.app.domain.menu.GetMenuItemUseCase
import com.goldencrust.app.domain.menu.GetMenuPageUseCase
import com.goldencrust.app.testing.FakeFavoriteRepository
import com.goldencrust.app.testing.FakeMenuRepository
import com.goldencrust.app.testing.ViewModelTest
import com.goldencrust.app.testing.testMenuItemDetail
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MenuViewModelTest : ViewModelTest() {
    private val menu = FakeMenuRepository()
    private val favorites = FakeFavoriteRepository()

    private fun createViewModel() = MenuViewModel(
        getMenuPage = GetMenuPageUseCase(menu),
        getMenuItem = GetMenuItemUseCase(menu),
        observeFavoriteIds = ObserveFavoriteIdsUseCase(favorites),
        toggleFavorite = ToggleFavoriteUseCase(favorites),
    )

    // ---------- Початковий стан і favoriteIds ----------
    @Test
    fun initialStateHasNothingSelected() {
        val state = createViewModel().state.value

        assertNull(state.selectedItemId)
        assertEquals(DetailState.Idle, state.detail)
        assertEquals(emptySet(), state.favoriteIds)
        assertEquals(emptySet(), state.togglingIds)
    }

    @Test
    fun favoriteIdsFollowTheRepository() = runTest {
        favorites.setFavoriteIds(1, 3)
        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(setOf(1L, 3L), viewModel.state.value.favoriteIds)

        favorites.setFavoriteIds(2)
        advanceUntilIdle()

        assertEquals(setOf(2L), viewModel.state.value.favoriteIds)
    }

    // ---------- Деталі страви ----------
    @Test
    fun itemClickedShowsLoadingThenLoadedDetail() = runTest {
        menu.details[1] = Result.success(testMenuItemDetail(1))
        val viewModel = createViewModel()

        viewModel.onAction(MenuAction.ItemClicked(1))

        // корутина ще в черзі: бачимо проміжний стан
        assertEquals(1L, viewModel.state.value.selectedItemId)
        assertEquals(DetailState.Loading, viewModel.state.value.detail)

        advanceUntilIdle()

        assertEquals(DetailState.Loaded(testMenuItemDetail(1)), viewModel.state.value.detail)
    }

    @Test
    fun apiFailureShowsErrorWithTheSameApiError() = runTest {
        menu.details[1] = Result.failure(ApiException(ApiError.Server))
        val viewModel = createViewModel()

        viewModel.onAction(MenuAction.ItemClicked(1))
        advanceUntilIdle()

        assertEquals(DetailState.Error(ApiError.Server), viewModel.state.value.detail)
    }

    @Test
    fun nonApiFailureShowsUnknownError() = runTest {
        menu.details[1] = Result.failure(IllegalStateException("boom"))
        val viewModel = createViewModel()

        viewModel.onAction(MenuAction.ItemClicked(1))
        advanceUntilIdle()

        assertEquals(DetailState.Error(ApiError.Unknown), viewModel.state.value.detail)
    }

    @Test
    fun detailRetryReloadsTheSelectedItem() = runTest {
        menu.details[1] = Result.failure(ApiException(ApiError.Network))
        val viewModel = createViewModel()
        viewModel.onAction(MenuAction.ItemClicked(1))
        advanceUntilIdle()
        assertEquals(DetailState.Error(ApiError.Network), viewModel.state.value.detail)

        menu.details[1] = Result.success(testMenuItemDetail(1))
        viewModel.onAction(MenuAction.DetailRetry)

        assertEquals(DetailState.Loading, viewModel.state.value.detail)
        advanceUntilIdle()

        assertEquals(DetailState.Loaded(testMenuItemDetail(1)), viewModel.state.value.detail)
        assertEquals(listOf(1L, 1L), menu.detailCalls)
    }

    @Test
    fun detailRetryWithoutSelectionDoesNothing() = runTest {
        val viewModel = createViewModel()

        viewModel.onAction(MenuAction.DetailRetry)
        advanceUntilIdle()

        assertEquals(emptyList(), menu.detailCalls)
        assertEquals(DetailState.Idle, viewModel.state.value.detail)
    }

    @Test
    fun detailClosedResetsSelectionAndDropsLateResponse() = runTest {
        val gate = CompletableDeferred<Unit>()
        menu.detailGates[1] = gate
        menu.details[1] = Result.success(testMenuItemDetail(1))
        val viewModel = createViewModel()

        viewModel.onAction(MenuAction.ItemClicked(1))
        runCurrent()
        viewModel.onAction(MenuAction.DetailClosed)
        gate.complete(Unit)
        advanceUntilIdle()

        assertNull(viewModel.state.value.selectedItemId)
        assertEquals(DetailState.Idle, viewModel.state.value.detail)
    }

    @Test
    fun selectingAnotherItemCancelsThePreviousRequest() = runTest {
        val gate1 = CompletableDeferred<Unit>()
        menu.detailGates[1] = gate1
        menu.details[1] = Result.success(testMenuItemDetail(1))
        menu.details[2] = Result.success(testMenuItemDetail(2))
        val viewModel = createViewModel()

        viewModel.onAction(MenuAction.ItemClicked(1))
        runCurrent()
        viewModel.onAction(MenuAction.ItemClicked(2))
        advanceUntilIdle()

        assertEquals(2L, viewModel.state.value.selectedItemId)
        assertEquals(DetailState.Loaded(testMenuItemDetail(2)), viewModel.state.value.detail)

        gate1.complete(Unit)
        advanceUntilIdle()

        // і не затирає деталі другої
        assertEquals(DetailState.Loaded(testMenuItemDetail(2)), viewModel.state.value.detail)
    }

    // ---------- Улюблені ----------
    @Test
    fun toggleMarksItemAsTogglingUntilFinished() = runTest {
        val gate = CompletableDeferred<Unit>()
        favorites.toggleGate = gate
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onAction(MenuAction.ToggleFavorite(5))
        runCurrent()

        assertEquals(setOf(5L), viewModel.state.value.togglingIds)

        gate.complete(Unit)
        advanceUntilIdle()

        assertEquals(emptySet(), viewModel.state.value.togglingIds)
        assertEquals(setOf(5L), viewModel.state.value.favoriteIds)
    }

    @Test
    fun toggleOnExistingFavoriteRemovesIt() = runTest {
        favorites.setFavoriteIds(5, 6)
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onAction(MenuAction.ToggleFavorite(5))
        advanceUntilIdle()

        assertEquals(setOf(6L), viewModel.state.value.favoriteIds)
    }

    @Test
    fun differentItemsCanBeTogglingAtTheSameTime() = runTest {
        val gate = CompletableDeferred<Unit>()
        favorites.toggleGate = gate
        val viewModel = createViewModel()

        viewModel.onAction(MenuAction.ToggleFavorite(1))
        viewModel.onAction(MenuAction.ToggleFavorite(2))
        runCurrent()

        assertEquals(setOf(1L, 2L), viewModel.state.value.togglingIds)

        gate.complete(Unit)
        advanceUntilIdle()

        assertEquals(emptySet(), viewModel.state.value.togglingIds)
        assertEquals(setOf(1L, 2L), viewModel.state.value.favoriteIds)
    }

    @Test
    fun secondToggleOfTheSameItemWhileInProgressIsIgnored() = runTest {
        val gate = CompletableDeferred<Unit>()
        favorites.toggleGate = gate
        val viewModel = createViewModel()

        viewModel.onAction(MenuAction.ToggleFavorite(1))
        runCurrent()
        viewModel.onAction(MenuAction.ToggleFavorite(1))
        runCurrent()

        gate.complete(Unit)
        advanceUntilIdle()

        assertEquals(listOf(1L), favorites.toggleCalls)
        assertEquals(setOf(1L), viewModel.state.value.favoriteIds)
    }

    @Test
    fun toggleFailureSendsShowErrorAndReleasesTheItem() = runTest {
        favorites.toggleError = ApiException(ApiError.Network)
        val viewModel = createViewModel()

        viewModel.events.test {
            viewModel.onAction(MenuAction.ToggleFavorite(5))

            assertEquals(MenuEvent.ShowError(ApiError.Network), awaitItem())
        }
        advanceUntilIdle()

        assertEquals(emptySet(), viewModel.state.value.togglingIds)
        assertEquals(emptySet(), viewModel.state.value.favoriteIds)
    }

    @Test
    fun unexpectedToggleFailureIsShownAsUnknown() = runTest {
        favorites.toggleError = IllegalStateException("db is locked")
        val viewModel = createViewModel()

        viewModel.events.test {
            viewModel.onAction(MenuAction.ToggleFavorite(5))

            assertEquals(MenuEvent.ShowError(ApiError.Unknown), awaitItem())
        }
    }
}