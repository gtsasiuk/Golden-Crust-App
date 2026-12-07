package com.goldencrust.app.presentation.menu

import androidx.paging.PagingSource
import com.goldencrust.app.domain.common.ApiError
import com.goldencrust.app.domain.common.ApiException
import com.goldencrust.app.domain.menu.GetMenuPageUseCase
import com.goldencrust.app.domain.menu.MenuPage
import com.goldencrust.app.testing.FakeMenuRepository
import com.goldencrust.app.testing.testMenuItem
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertSame

class MenuPagingSourceTest {
    private val menu = FakeMenuRepository()
    private fun source() = MenuPagingSource(GetMenuPageUseCase(menu), pageSize = 3)

    private fun refresh(key: Int? = null) =
        PagingSource.LoadParams.Refresh(key = key, loadSize = 3, placeholdersEnabled = false)

    @Test
    fun refreshWithoutKeyLoadsFirstPageWithConfiguredSize() = runTest {
        menu.menuPage = Result.success(MenuPage(listOf(testMenuItem(1), testMenuItem(2)), page = 1, hasNext = true))

        val result = source().load(refresh())

        val page = assertIs<PagingSource.LoadResult.Page<*, *>>(result)
        assertEquals(listOf(testMenuItem(1), testMenuItem(2)), page.data)
        assertEquals(listOf(1 to 3), menu.pageCalls)
    }

    @Test
    fun nextKeyIsNextPageNumberWhileServerHasMore() = runTest {
        menu.menuPage = Result.success(MenuPage(listOf(testMenuItem(1)), page = 1, hasNext = true))

        val page = assertIs<PagingSource.LoadResult.Page<*, *>>(source().load(refresh()))

        assertEquals(2, page.nextKey)
        assertNull(page.prevKey)
    }

    @Test
    fun noNextKeyOnTheLastPage() = runTest {
        menu.menuPage = Result.success(MenuPage(listOf(testMenuItem(1)), page = 3, hasNext = false))

        val page = assertIs<PagingSource.LoadResult.Page<*, *>>(source().load(refresh(key = 3)))

        assertNull(page.nextKey)
    }

    @Test
    fun appendUsesTheKeyAsPageNumber() = runTest {
        menu.menuPage = Result.success(MenuPage(listOf(testMenuItem(4)), page = 2, hasNext = true))

        source().load(PagingSource.LoadParams.Append(key = 2, loadSize = 3, placeholdersEnabled = false))

        assertEquals(listOf(2 to 3), menu.pageCalls)
    }

    @Test
    fun failureBecomesLoadResultErrorWithTheSameThrowable() = runTest {
        val error = ApiException(ApiError.Server)
        menu.menuPage = Result.failure(error)

        val result = source().load(refresh())

        val loadError = assertIs<PagingSource.LoadResult.Error<*, *>>(result)
        assertSame(error, loadError.throwable)
    }
}