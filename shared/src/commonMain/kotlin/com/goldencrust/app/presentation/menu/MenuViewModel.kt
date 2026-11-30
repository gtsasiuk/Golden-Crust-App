package com.goldencrust.app.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import co.touchlab.kermit.Logger
import com.goldencrust.app.domain.common.toApiError
import com.goldencrust.app.domain.menu.GetMenuItemUseCase
import com.goldencrust.app.domain.menu.GetMenuPageUseCase
import com.goldencrust.app.domain.menu.MenuItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MenuViewModel(
    private val getMenuPage: GetMenuPageUseCase,
    private val getMenuItem: GetMenuItemUseCase,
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

    private var detailJob: Job? = null

    fun onAction(action: MenuAction) {
        when (action) {
            is MenuAction.ItemClicked -> select(action.id)
            MenuAction.DetailRetry -> _state.value.selectedItemId?.let { select(it) }
            MenuAction.DetailClosed -> {
                detailJob?.cancel()
                _state.value = MenuState()
            }
        }
    }

    private fun select(id: Long) {
        log.d { "Item selected: $id" }
        detailJob?.cancel()
        _state.update { it.copy(selectedItemId = id, detail = DetailState.Loading) }
        detailJob = viewModelScope.launch {
            getMenuItem(id)
                .onSuccess { item -> _state.update { it.copy(detail = DetailState.Loaded(item)) } }
                .onFailure { e -> _state.update { it.copy(detail = DetailState.Error(e.toApiError())) } }
        }
    }

    private companion object {
        const val PAGE_SIZE = 3
    }
}