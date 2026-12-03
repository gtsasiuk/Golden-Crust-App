package com.goldencrust.app.presentation.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.goldencrust.app.presentation.favorites.FavoritesScreen
import com.goldencrust.app.presentation.menu.MenuScreen
import com.goldencrust.app.presentation.ui.AppTopBar
import com.goldencrust.app.presentation.ui.ObserveEvents
import goldencrustapp.shared.generated.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(
    isDark: Boolean,
    isUk: Boolean,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit,
    onNavigateToLogin: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveEvents(viewModel.events) { event ->
        when (event) {
            HomeEvent.NavigateToLogin -> onNavigateToLogin()
        }
    }

    HomeContent(state, viewModel::onAction, isDark, isUk, onToggleTheme, onToggleLanguage)
}

@Composable
private fun HomeContent(
    state: HomeState,
    onAction: (HomeAction) -> Unit,
    isDark: Boolean,
    isUk: Boolean,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit,
) {
    val tabStateHolder = rememberSaveableStateHolder()

    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            // нижній відступ не додаємо: його враховує сама NavigationBar
            Column(
                Modifier
                    .weight(1f)
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                    )
            ) {
                AppTopBar(
                    isDark = isDark,
                    isUk = isUk,
                    onToggleTheme = onToggleTheme,
                    onToggleLanguage = onToggleLanguage,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                )

                tabStateHolder.SaveableStateProvider(state.selectedTab.name) {
                    when (state.selectedTab) {
                        HomeTab.Menu -> MenuScreen(
                            modifier = Modifier.weight(1f),
                            headerActions = {
                                TextButton(
                                    onClick = { onAction(HomeAction.Logout) },
                                    enabled = !state.isLoggingOut,
                                ) {
                                    Text(
                                        stringResource(Res.string.home_logout),
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            },
                        )

                        HomeTab.Favorites -> FavoritesScreen(modifier = Modifier.weight(1f))
                    }
                }
            }

            HomeBottomBar(
                selected = state.selectedTab,
                onSelect = { onAction(HomeAction.TabSelected(it)) },
            )
        }
    }
}

@Composable
private fun HomeBottomBar(selected: HomeTab, onSelect: (HomeTab) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
        HomeTab.entries.forEach { tab ->
            val label = stringResource(
                when (tab) {
                    HomeTab.Menu -> Res.string.nav_menu
                    HomeTab.Favorites -> Res.string.nav_favorites
                }
            )
            NavigationBarItem(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.secondary,
                    selectedTextColor = MaterialTheme.colorScheme.secondary,
                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.20f),
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                icon = {
                    Icon(
                        painter = painterResource(
                            when (tab) {
                                HomeTab.Menu -> Res.drawable.ic_nav_menu
                                HomeTab.Favorites -> Res.drawable.ic_heart
                            }
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                    )
                },
                label = { Text(label) },
            )
        }
    }
}