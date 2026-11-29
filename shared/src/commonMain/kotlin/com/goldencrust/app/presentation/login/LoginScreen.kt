package com.goldencrust.app.presentation.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.goldencrust.app.domain.auth.validate.PasswordError
import com.goldencrust.app.domain.auth.validate.UsernameError
import com.goldencrust.app.presentation.ui.AppTopBar
import com.goldencrust.app.presentation.ui.CenteredScrollColumn
import com.goldencrust.app.presentation.ui.GoldenCrustLogo
import com.goldencrust.app.presentation.ui.ObserveEvents
import com.goldencrust.app.presentation.ui.WindowLayout
import com.goldencrust.app.presentation.ui.rememberWindowLayout
import com.goldencrust.app.domain.auth.AuthError
import goldencrustapp.shared.generated.resources.*
import com.goldencrust.app.presentation.ui.toMessageRes
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

// ---------- Stateful ----------
@Composable
fun LoginScreen(
    isDark: Boolean,
    isUk: Boolean,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit,
    onNavigateToHome: () -> Unit,
    sessionExpiredNotice: Boolean = false,
    onSessionNoticeShown: () -> Unit = {},
    viewModel: LoginViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(sessionExpiredNotice) {
        if (sessionExpiredNotice) {
            val message = getString(AuthError.SessionExpired.toMessageRes())
            onSessionNoticeShown()
            scope.launch { snackbarHostState.showSnackbar(message) }
        }
    }

    ObserveEvents(viewModel.events) { event ->
        when (event) {
            LoginEvent.NavigateToHome -> onNavigateToHome()
            is LoginEvent.ShowError -> scope.launch {
                val message = getString(event.error.toMessageRes())
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(message)
            }
        }
    }

    LoginContent(state, viewModel::onAction, isDark, isUk, onToggleTheme, onToggleLanguage, snackbarHostState)
}

@Composable
private fun LoginContent(
    state: LoginState,
    onAction: (LoginAction) -> Unit,
    isDark: Boolean,
    isUk: Boolean,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit,
    snackbarHostState: SnackbarHostState,
) {
    val isWide = rememberWindowLayout() == WindowLayout.Wide

    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize()) {
            if (isWide) {
                LoginWide(state, onAction, isDark, isUk, onToggleTheme, onToggleLanguage)
            } else {
                LoginCompact(state, onAction, isDark, isUk, onToggleTheme, onToggleLanguage)
            }
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .safeDrawingPadding()
                    .padding(16.dp),
            )
        }
    }
}

@Composable
private fun LoginCompact(
    state: LoginState,
    onAction: (LoginAction) -> Unit,
    isDark: Boolean,
    isUk: Boolean,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit,
) {
    Box(Modifier.safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier.widthIn(max = 480.dp).fillMaxSize().padding(24.dp),
        ) {
            AppTopBar(isDark, isUk, onToggleTheme, onToggleLanguage, showLogo = false)

            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(32.dp))
                GoldenCrustLogo(markHeight = 48.dp)
                Spacer(Modifier.height(32.dp))
                LoginFormBody(state, onAction)
            }

            RegisterRow(onAction)
        }
    }
}

@Composable
private fun LoginWide(
    state: LoginState,
    onAction: (LoginAction) -> Unit,
    isDark: Boolean,
    isUk: Boolean,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit,
) {
    Row(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .weight(0.46f)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .safeDrawingPadding()
                .padding(48.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                GoldenCrustLogo(markHeight = 64.dp)
                Text(
                    text = stringResource(Res.string.login_wide_tagline),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }

        Column(
            modifier = Modifier.weight(0.54f).fillMaxHeight().safeDrawingPadding().padding(24.dp),
        ) {
            AppTopBar(isDark, isUk, onToggleTheme, onToggleLanguage, showLogo = false)

            CenteredScrollColumn(
                spacing = 0.dp,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
                    LoginFormBody(state, onAction)
                }
            }

            RegisterRow(onAction, Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

@Composable
private fun LoginFormBody(
    state: LoginState,
    onAction: (LoginAction) -> Unit,
) {
    val focusManager = LocalFocusManager.current

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(
            stringResource(Res.string.login_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(Res.string.login_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))

        LoginField(
            label = stringResource(Res.string.login_username_label),
            hint = stringResource(Res.string.login_username_hint),
            value = state.username,
            onValueChange = { onAction(LoginAction.UsernameChanged(it)) },
            leadingIcon = Res.drawable.ic_person,
            error = state.usernameError?.toMessage(),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            ),
        )
        Spacer(Modifier.height(16.dp))

        LoginField(
            label = stringResource(Res.string.login_password_label),
            hint = stringResource(Res.string.login_password_hint),
            value = state.password,
            onValueChange = { onAction(LoginAction.PasswordChanged(it)) },
            leadingIcon = Res.drawable.ic_lock,
            error = state.passwordError?.toMessage(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    onAction(LoginAction.SignIn)
                }
            ),
            visualTransformation =
                if (state.isPasswordVisible) VisualTransformation.None
                else PasswordVisualTransformation(),
            trailing = {
                IconButton(onClick = { onAction(LoginAction.TogglePasswordVisibility) }) {
                    Icon(
                        painter = painterResource(
                            if (state.isPasswordVisible) Res.drawable.ic_eye_off else Res.drawable.ic_eye
                        ),
                        contentDescription = stringResource(
                            if (state.isPasswordVisible) Res.string.login_hide_password
                            else Res.string.login_show_password
                        ),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            },
        )

        TextButton(
            onClick = { onAction(LoginAction.ForgotPasswordClicked) },
            modifier = Modifier.align(Alignment.End),
        ) {
            Text(
                stringResource(Res.string.login_forgot),
                style = MaterialTheme.typography.labelLarge,
            )
        }
        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                focusManager.clearFocus()
                onAction(LoginAction.SignIn)
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            } else {
                Text(stringResource(Res.string.login_sign_in), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun RegisterRow(
    onAction: (LoginAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(Res.string.login_no_account),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TextButton(onClick = { onAction(LoginAction.RegisterClicked) }) {
            Text(
                stringResource(Res.string.login_register),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            )
        }
    }
}

@Composable
private fun LoginField(
    label: String,
    hint: String,
    value: String,
    onValueChange: (String) -> Unit,
    leadingIcon: DrawableResource,
    error: String?,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailing: (@Composable () -> Unit)? = null,
) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            placeholder = { Text(hint) },
            leadingIcon = {
                Icon(
                    painterResource(leadingIcon),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            },
            trailingIcon = trailing,
            isError = error != null,
            supportingText = error?.let { { Text(it) } },
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                errorContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                errorBorderColor = MaterialTheme.colorScheme.tertiary,
                errorSupportingTextColor = MaterialTheme.colorScheme.tertiary,
            ),
        )
    }
}

@Composable
private fun UsernameError.toMessage(): String = stringResource(
    when (this) {
        UsernameError.Empty -> Res.string.error_username_empty
        UsernameError.TooShort -> Res.string.error_username_short
    }
)

@Composable
private fun PasswordError.toMessage(): String = stringResource(
    when (this) {
        PasswordError.Empty -> Res.string.error_password_empty
    }
)