package com.goldencrust.app.presentation.favorites

import app.cash.turbine.test
import com.goldencrust.app.domain.favorites.FavoriteItem
import com.goldencrust.app.domain.favorites.ObserveFavoritesUseCase
import com.goldencrust.app.testing.FakeFavoriteRepository
import com.goldencrust.app.testing.ViewModelTest
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FavoritesViewModelTest : ViewModelTest() {
    private val favorites = FakeFavoriteRepository()
    private fun createViewModel() = FavoritesViewModel(ObserveFavoritesUseCase(favorites))

    private fun favoriteItem(id: Long) = FavoriteItem(
        id = id, categoryId = 10, categoryName = "Pizza", name = "Dish $id", price = 100.0,
        isAvailable = true, description = null, ingredients = null, weightGrams = null,
        calories = null, imageUrl = null,
    )

    // ---------- Початковий стан і WhileSubscribed ----------
    @Test
    fun initialValueIsLoading() {
        val state = createViewModel().state.value

        assertTrue(state.isLoading)
        assertEquals(emptyList(), state.items)
        assertEquals(false, state.hasError)
    }

    @Test
    fun valueStaysLoadingWhileNobodyIsSubscribed() = runTest {
        favorites.favoriteItems.value = listOf(favoriteItem(1))
        val viewModel = createViewModel()

        advanceUntilIdle()

        assertEquals(FavoritesState(), viewModel.state.value)
    }

    // ---------- Дані ----------
    @Test
    fun emitsLoadingThenEmptyContent() = runTest {
        val viewModel = createViewModel()

        viewModel.state.test {
            assertEquals(FavoritesState(isLoading = true), awaitItem())
            assertEquals(FavoritesState(isLoading = false, items = emptyList()), awaitItem())
        }
    }

    @Test
    fun emitsItemsFromRepository() = runTest {
        favorites.favoriteItems.value = listOf(favoriteItem(1), favoriteItem(2))
        val viewModel = createViewModel()

        viewModel.state.test {
            skipItems(1) // Loading
            val content = awaitItem()

            assertEquals(false, content.isLoading)
            assertEquals(false, content.hasError)
            assertEquals(listOf(1L, 2L), content.items.map { it.id })
        }
    }

    @Test
    fun stateUpdatesWhenRepositoryChanges() = runTest {
        favorites.favoriteItems.value = listOf(favoriteItem(1))
        val viewModel = createViewModel()

        viewModel.state.test {
            skipItems(2)

            favorites.favoriteItems.value = listOf(favoriteItem(1), favoriteItem(2))
            assertEquals(listOf(1L, 2L), awaitItem().items.map { it.id })

            favorites.favoriteItems.value = emptyList()
            assertEquals(emptyList(), awaitItem().items)
        }
    }

    // ---------- Помилка ----------
    @Test
    fun upstreamErrorBecomesHasErrorState() = runTest {
        favorites.observeFavoritesError = IllegalStateException("db is corrupted")
        val viewModel = createViewModel()

        viewModel.state.test {
            assertEquals(FavoritesState(isLoading = true), awaitItem())
            assertEquals(FavoritesState(isLoading = false, hasError = true), awaitItem())
            expectNoEvents() // потік завершився, стан не змінюється
        }
    }

    // ---------- Життєвий цикл upstream ----------
    @Test
    fun upstreamStopsFiveSecondsAfterTheLastSubscriberLeaves() = runTest {
        val viewModel = createViewModel()
        val upstream = favorites.favoriteItems.subscriptionCount

        viewModel.state.test {
            skipItems(2)
            assertEquals(1, upstream.value)
            cancelAndIgnoreRemainingEvents()
        }
        runCurrent()

        advanceTimeBy(4_000)
        runCurrent()
        assertEquals(1, upstream.value)

        advanceTimeBy(2_000)
        runCurrent()
        assertEquals(0, upstream.value)
    }
}