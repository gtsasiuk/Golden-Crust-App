package com.goldencrust.app.presentation.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import coil3.compose.AsyncImage
import com.goldencrust.app.domain.common.toApiError
import com.goldencrust.app.domain.menu.MenuItem
import com.goldencrust.app.presentation.ui.toMessageRes
import goldencrustapp.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MenuScreen(
    modifier: Modifier = Modifier,
    viewModel: MenuViewModel = koinViewModel(),
) {
    val lazyItems = viewModel.items.collectAsLazyPagingItems()
    MenuContent(lazyItems, viewModel::onAction, modifier)
}

@Composable
private fun MenuContent(
    lazyItems: LazyPagingItems<MenuItem>,
    onAction: (MenuAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val refresh = lazyItems.loadState.refresh
    val isEmpty = lazyItems.itemCount == 0

    Column(modifier.fillMaxSize().padding(horizontal = 24.dp)) {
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
            TextButton(onClick = { lazyItems.refresh() }) {
                Text(stringResource(Res.string.menu_refresh), style = MaterialTheme.typography.labelLarge)
            }
        }

        // повторне завантаження, коли старі елементи ще на екрані
        if (refresh is LoadState.Loading && !isEmpty) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }

        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            when {
                isEmpty && refresh is LoadState.Loading ->
                    Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }

                isEmpty && refresh is LoadState.Error ->
                    Box(Modifier.fillMaxSize(), Alignment.Center) {
                        ErrorBlock(refresh.error, onRetry = { lazyItems.retry() })
                    }

                isEmpty && refresh is LoadState.NotLoading && lazyItems.loadState.append.endOfPaginationReached ->
                    Box(Modifier.fillMaxSize(), Alignment.Center) {
                        Text(
                            stringResource(Res.string.menu_empty),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                else -> MenuList(lazyItems, onAction)
            }
        }
    }
}

@Composable
private fun MenuList(
    lazyItems: LazyPagingItems<MenuItem>,
    onAction: (MenuAction) -> Unit,
) {
    val refresh = lazyItems.loadState.refresh
    val append = lazyItems.loadState.append

    LazyColumn(
        modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        if (refresh is LoadState.Error) {
            item(key = "refresh_error") {
                ErrorBlock(refresh.error, onRetry = { lazyItems.retry() })
            }
        }

        items(
            count = lazyItems.itemCount,
            key = lazyItems.itemKey { it.id },
        ) { index ->
            lazyItems[index]?.let { item ->
                MenuItemCard(item, onClick = { onAction(MenuAction.ItemClicked(item.id)) })
            }
        }

        when (append) {
            is LoadState.Loading -> item(key = "append_loading") {
                Box(Modifier.fillMaxWidth().padding(16.dp), Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is LoadState.Error -> item(key = "append_error") {
                ErrorBlock(append.error, onRetry = { lazyItems.retry() })
            }
            is LoadState.NotLoading -> Unit
        }
    }
}

@Composable
private fun MenuItemCard(item: MenuItem, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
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
        }
    }
}

@Composable
private fun ErrorBlock(error: Throwable, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(error.toApiError().toMessageRes()),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.tertiary,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onRetry) {
            Text(stringResource(Res.string.menu_retry), style = MaterialTheme.typography.labelLarge)
        }
    }
}