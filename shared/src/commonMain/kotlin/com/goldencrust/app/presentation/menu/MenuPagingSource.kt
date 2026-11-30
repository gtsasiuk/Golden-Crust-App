package com.goldencrust.app.presentation.menu

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.goldencrust.app.domain.menu.GetMenuPageUseCase
import com.goldencrust.app.domain.menu.MenuItem

class MenuPagingSource(
    private val getMenuPage: GetMenuPageUseCase,
    private val pageSize: Int,
) : PagingSource<Int, MenuItem>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, MenuItem> {
        val page = params.key ?: FIRST_PAGE

        return getMenuPage(page, pageSize).fold(
            onSuccess = { result ->
                LoadResult.Page(
                    data = result.items,
                    prevKey = null,
                    nextKey = if (result.hasNext) page + 1 else null,
                )
            },
            onFailure = { error -> LoadResult.Error(error) },
        )
    }

    override fun getRefreshKey(state: PagingState<Int, MenuItem>): Int? = null

    private companion object {
        const val FIRST_PAGE = 1
    }
}