package com.goldencrust.app.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.goldencrust.app.presentation.menu.MenuScreen
import com.goldencrust.app.presentation.ui.GoldenCrustLogo
import com.goldencrust.app.presentation.ui.ObserveEvents
import goldencrustapp.shared.generated.resources.Res
import goldencrustapp.shared.generated.resources.home_logout
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(
    onNavigateToLogin: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveEvents(viewModel.events) { event ->
        when (event) {
            HomeEvent.NavigateToLogin -> onNavigateToLogin()
        }
    }

    HomeContent(state, viewModel::onAction)
}

@Composable
private fun HomeContent(
    state: HomeState,
    onAction: (HomeAction) -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GoldenCrustLogo(markHeight = 32.dp)
                OutlinedButton(
                    onClick = { onAction(HomeAction.Logout) },
                    enabled = !state.isLoggingOut,
                ) {
                    Text(stringResource(Res.string.home_logout), style = MaterialTheme.typography.labelLarge)
                }
            }
            MenuScreen(modifier = Modifier.weight(1f))
        }
    }
}