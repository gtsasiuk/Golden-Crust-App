package com.goldencrust.app.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import co.touchlab.kermit.Logger
import com.goldencrust.app.domain.common.toApiError
import com.goldencrust.app.domain.favorites.ObserveFavoriteIdsUseCase
import com.goldencrust.app.domain.favorites.ToggleFavoriteUseCase
import com.goldencrust.app.domain.menu.GetMenuItemUseCase
import com.goldencrust.app.domain.menu.GetMenuPageUseCase
import com.goldencrust.app.domain.menu.MenuItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MenuViewModel(
    private val getMenuPage: GetMenuPageUseCase,
    private val getMenuItem: GetMenuItemUseCase,
    observeFavoriteIds: ObserveFavoriteIdsUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
) : ViewModel() {
    private val log = Logger.withTag("MenuVM")

    private val _state = MutableStateFlow(MenuState())
    val state: StateFlow<MenuState> = _state.asStateFlow()

    private val _events = Channel<MenuEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    val items: Flow<PagingData<MenuItem>> = Pager(
        config = PagingConfig(
            pageSize = PAGE_SIZE,
            initialLoadSize = PAGE_SIZE,
            enablePlaceholders = false,
        ),
        pagingSourceFactory = { MenuPagingSource(getMenuPage, PAGE_SIZE) },
    ).flow.cachedIn(viewModelScope)

    private var detailJob: Job? = null

    init {
        // стан сердець завжди відповідає тому, що лежить у базі
        observeFavoriteIds()
            .onEach { ids -> _state.update { it.copy(favoriteIds = ids) } }
            .catch { e -> log.e(e) { "Failed to read favorite ids" } }
            .launchIn(viewModelScope)
    }

    fun onAction(action: MenuAction) {
        when (action) {
            is MenuAction.ItemClicked -> select(action.id)
            MenuAction.DetailRetry -> _state.value.selectedItemId?.let { select(it) }
            MenuAction.DetailClosed -> {
                detailJob?.cancel()
                _state.update { it.copy(selectedItemId = null, detail = DetailState.Idle) }
            }
            is MenuAction.ToggleFavorite -> toggle(action.id)
        }
    }

    private fun toggle(id: Long) {
        // захист від подвійного натискання
        if (id in _state.value.togglingIds) return
        _state.update { it.copy(togglingIds = it.togglingIds + id) }
        viewModelScope.launch {
            try {
                toggleFavorite(id)
                    .onFailure { e -> _events.send(MenuEvent.ShowError(e.toApiError())) }
            } finally {
                _state.update { it.copy(togglingIds = it.togglingIds - id) }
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