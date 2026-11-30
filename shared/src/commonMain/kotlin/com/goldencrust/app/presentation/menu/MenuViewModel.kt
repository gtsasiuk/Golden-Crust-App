package com.goldencrust.app.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.goldencrust.app.domain.menu.GetMenuPageUseCase
import com.goldencrust.app.domain.menu.MenuItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MenuViewModel(
    private val getMenuPage: GetMenuPageUseCase,
) : ViewModel() {
    private val log = Logger.withTag("MenuVM")

    private val _state = MutableStateFlow(MenuState())
    val state: StateFlow<MenuState> = _state.asStateFlow()

    val items: Flow<PagingData<MenuItem>> = Pager(
        config = PagingConfig(
            pageSize = PAGE_SIZE,
            initialLoadSize = PAGE_SIZE,
            enablePlaceholders = false,
        ),
        pagingSourceFactory = { MenuPagingSource(getMenuPage, PAGE_SIZE) },
    ).flow.cachedIn(viewModelScope)

    fun onAction(action: MenuAction) {
        when (action) {
            is MenuAction.ItemClicked -> {
                log.d { "Item selected: ${action.id}" }
                _state.update { it.copy(selectedItemId = action.id) }
            }
            MenuAction.DetailClosed -> _state.update { it.copy(selectedItemId = null) }
        }
    }

    private companion object {
        const val PAGE_SIZE = 10
    }
}