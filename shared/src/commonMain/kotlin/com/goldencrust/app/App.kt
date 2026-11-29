package com.goldencrust.app

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.rememberNavBackStack
import co.touchlab.kermit.Logger
import com.goldencrust.app.config.AppPreferences
import com.goldencrust.app.config.LocalAppLocale
import com.goldencrust.app.di.initKoin
import com.goldencrust.app.domain.auth.SessionEvents
import com.goldencrust.app.presentation.main.MainViewModel
import com.goldencrust.app.presentation.navigation.AppNavigation
import com.goldencrust.app.presentation.navigation.Route
import com.goldencrust.app.presentation.navigation.navSavedStateConfig
import com.goldencrust.app.presentation.navigation.replaceAllWith
import com.goldencrust.app.presentation.ui.theme.GoldenCrustTheme
import org.koin.compose.viewmodel.koinViewModel
import org.koin.mp.KoinPlatform

private val log = Logger.withTag("App")

@Composable
fun App() {
    remember { KoinPlatform.getKoinOrNull() ?: initKoin().koin }

    AppContent()
}

@Composable
private fun AppContent() {
    val prefs = remember { AppPreferences() }
    val mainViewModel = koinViewModel<MainViewModel>()
    val startRoute by mainViewModel.startRoute.collectAsStateWithLifecycle()

    var darkOverride by remember { mutableStateOf(prefs.darkTheme) }
    var language by remember { mutableStateOf(prefs.language) }
    val isDark = darkOverride ?: isSystemInDarkTheme()

    val route = startRoute
    if (route == null) {
        GoldenCrustTheme(darkTheme = isDark) { Surface(Modifier.fillMaxSize()) {} }
        return
    }

    val backStack = rememberNavBackStack(navSavedStateConfig, route)

    val sessionEvents = remember { KoinPlatform.getKoin().get<SessionEvents>() }
    var sessionExpiredNotice by remember { mutableStateOf(false) }

    LaunchedEffect(backStack, sessionEvents) {
        sessionEvents.expired.collect {
            val top = backStack.lastOrNull()
            if (top != Route.Login && top != Route.Onboarding) {
                log.w { "Session expired, returning to login" }
                backStack.replaceAllWith(Route.Login)
                sessionExpiredNotice = true
            }
        }
    }

    CompositionLocalProvider(LocalAppLocale provides language) {
        key(language) {
            val isUk = LocalAppLocale.current.startsWith("uk")

            GoldenCrustTheme(darkTheme = isDark) {
                AppNavigation(
                    backStack = backStack,
                    isDark = isDark,
                    isUk = isUk,
                    onToggleTheme = {
                        darkOverride = !isDark
                        prefs.darkTheme = !isDark
                        log.i { "Theme dark=${!isDark}" }
                    },
                    onToggleLanguage = {
                        val new = if (isUk) "en" else "uk"
                        language = new
                        prefs.language = new
                        log.i { "Language=$new" }
                    },
                    sessionExpiredNotice = sessionExpiredNotice,
                    onSessionNoticeShown = { sessionExpiredNotice = false },
                )
            }
        }
    }
}