package com.goldencrust.app.presentation.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import coil3.compose.AsyncImage
import com.goldencrust.app.domain.common.ApiError
import com.goldencrust.app.domain.common.toApiError
import com.goldencrust.app.domain.menu.MenuItem
import com.goldencrust.app.domain.menu.MenuItemDetail
import com.goldencrust.app.presentation.ui.ObserveEvents
import com.goldencrust.app.presentation.ui.WindowLayout
import com.goldencrust.app.presentation.ui.rememberWindowLayout
import com.goldencrust.app.presentation.ui.toMessageRes
import goldencrustapp.shared.generated.resources.*
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MenuScreen(
    modifier: Modifier = Modifier,
    headerActions: @Composable RowScope.() -> Unit = {},
    viewModel: MenuViewModel = koinViewModel(),
) {
    val lazyItems = viewModel.items.collectAsLazyPagingItems()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val isWide = rememberWindowLayout() == WindowLayout.Wide
    val onAction: (MenuAction) -> Unit = viewModel::onAction
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    ObserveEvents(viewModel.events) { event ->
        when (event) {
            is MenuEvent.ShowError -> scope.launch {
                val message = getString(event.error.toMessageRes())
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(message)
            }
        }
    }

    Box(modifier) {
        when {
            isWide -> Row(Modifier.fillMaxSize()) {
                MenuListPane(
                    lazyItems = lazyItems,
                    listState = listState,
                    state = state,
                    selectedId = state.selectedItemId,
                    onAction = onAction,
                    headerActions = headerActions,
                    modifier = Modifier.weight(0.45f).fillMaxHeight(),
                )
                MenuDetailPane(
                    detail = state.detail,
                    showBack = false,
                    onAction = onAction,
                    modifier = Modifier.weight(0.55f).fillMaxHeight(),
                )
            }

            state.selectedItemId != null -> MenuDetailPane(
                detail = state.detail,
                showBack = true,
                onAction = onAction,
                modifier = Modifier.fillMaxSize(),
            )

            else -> MenuListPane(
                lazyItems = lazyItems,
                listState = listState,
                state = state,
                selectedId = null,
                onAction = onAction,
                headerActions = headerActions,
                modifier = Modifier.fillMaxSize(),
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
        )
    }
}

// ---------- Список ----------
@Composable
private fun MenuListPane(
    lazyItems: LazyPagingItems<MenuItem>,
    listState: LazyListState,
    state: MenuState,
    selectedId: Long?,
    onAction: (MenuAction) -> Unit,
    headerActions: @Composable RowScope.() -> Unit,
    modifier: Modifier = Modifier,
) {
    val refresh = lazyItems.loadState.refresh
    val isEmpty = lazyItems.itemCount == 0

    Column(modifier.padding(horizontal = 24.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.menu_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { lazyItems.refresh() }) {
                    Text(stringResource(Res.string.menu_refresh), style = MaterialTheme.typography.labelLarge)
                }
                headerActions()
            }
        }

        if (refresh is LoadState.Loading && !isEmpty) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                isEmpty && refresh is LoadState.Loading ->
                    Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }

                isEmpty && refresh is LoadState.Error ->
                    Box(Modifier.fillMaxSize(), Alignment.Center) {
                        ErrorBlock(refresh.error.toApiError(), onRetry = { lazyItems.retry() })
                    }

                isEmpty && refresh is LoadState.NotLoading && lazyItems.loadState.append.endOfPaginationReached ->
                    Box(Modifier.fillMaxSize(), Alignment.Center) {
                        Text(
                            stringResource(Res.string.menu_empty),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                else -> MenuList(lazyItems, listState, state, selectedId, onAction)
            }
        }
    }
}

@Composable
private fun MenuList(
    lazyItems: LazyPagingItems<MenuItem>,
    listState: LazyListState,
    state: MenuState,
    selectedId: Long?,
    onAction: (MenuAction) -> Unit,
) {
    val refresh = lazyItems.loadState.refresh
    val append = lazyItems.loadState.append

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        if (refresh is LoadState.Error) {
            item(key = "refresh_error") {
                ErrorBlock(refresh.error.toApiError(), onRetry = { lazyItems.retry() })
            }
        }

        items(
            count = lazyItems.itemCount,
            key = lazyItems.itemKey { it.id },
        ) { index ->
            lazyItems[index]?.let { item ->
                MenuItemCard(
                    item = item,
                    selected = item.id == selectedId,
                    isFavorite = item.id in state.favoriteIds,
                    isToggling = item.id in state.togglingIds,
                    onClick = { onAction(MenuAction.ItemClicked(item.id)) },
                    onToggleFavorite = { onAction(MenuAction.ToggleFavorite(item.id)) },
                )
            }
        }

        when (append) {
            is LoadState.Loading -> item(key = "append_loading") {
                Box(Modifier.fillMaxWidth().padding(16.dp), Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is LoadState.Error -> item(key = "append_error") {
                ErrorBlock(append.error.toApiError(), onRetry = { lazyItems.retry() })
            }
            is LoadState.NotLoading -> Unit
        }
    }
}

@Composable
private fun MenuItemCard(
    item: MenuItem,
    selected: Boolean,
    isFavorite: Boolean,
    isToggling: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
            else MaterialTheme.colorScheme.surfaceVariant,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(80.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
            ) {
                AsyncImage(
                    model = item.imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = formatPrice(item.price),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (!item.isAvailable) {
                    Text(
                        text = stringResource(Res.string.menu_unavailable),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
            }
            FavoriteButton(isFavorite, isToggling, onToggleFavorite)
        }
    }
}

@Composable
private fun FavoriteButton(isFavorite: Boolean, isToggling: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = !isToggling) {
        if (isToggling) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        } else {
            Icon(
                painter = painterResource(
                    if (isFavorite) Res.drawable.ic_heart_filled else Res.drawable.ic_heart
                ),
                contentDescription = stringResource(
                    if (isFavorite) Res.string.favorite_remove else Res.string.favorite_add
                ),
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

// ---------- Деталі ----------

@Composable
private fun MenuDetailPane(
    detail: DetailState,
    showBack: Boolean,
    onAction: (MenuAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        if (showBack) {
            TextButton(
                onClick = { onAction(MenuAction.DetailClosed) },
                modifier = Modifier.padding(horizontal = 12.dp),
            ) {
                Text("←  " + stringResource(Res.string.menu_back), style = MaterialTheme.typography.labelLarge)
            }
        }

        Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
            when (detail) {
                DetailState.Idle -> Text(
                    text = stringResource(Res.string.menu_select_hint),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(24.dp),
                )
                DetailState.Loading -> CircularProgressIndicator()
                is DetailState.Error -> ErrorBlock(detail.error, onRetry = { onAction(MenuAction.DetailRetry) })
                is DetailState.Loaded -> DetailContent(detail.item)
            }
        }
    }
}

@Composable
private fun DetailContent(item: MenuItemDetail) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
        ) {
            AsyncImage(
                model = item.imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Text(
            text = item.name,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        if (item.categoryName.isNotBlank()) {
            Text(
                text = item.categoryName,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            text = formatPrice(item.price),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        if (!item.isAvailable) {
            Text(
                text = stringResource(Res.string.menu_unavailable),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.tertiary,
            )
        }

        item.description?.takeIf { it.isNotBlank() }?.let {
            Text(it, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        item.ingredients?.takeIf { it.isNotBlank() }?.let {
            Text(
                stringResource(Res.string.menu_ingredients),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            item.weightGrams?.let {
                Text(
                    stringResource(Res.string.menu_weight, it),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item.calories?.let {
                Text(
                    stringResource(Res.string.menu_calories, it),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (item.tags.isNotEmpty()) {
            Text(
                text = item.tags.joinToString(" • "),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

// ---------- Спільне ----------
@Composable
private fun ErrorBlock(error: ApiError, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(error.toMessageRes()),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.tertiary,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onRetry) {
            Text(stringResource(Res.string.menu_retry), style = MaterialTheme.typography.labelLarge)
        }
    }
}