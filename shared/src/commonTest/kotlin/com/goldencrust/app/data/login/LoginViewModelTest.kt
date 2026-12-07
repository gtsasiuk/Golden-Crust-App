package com.goldencrust.app.presentation.login

import app.cash.turbine.test
import com.goldencrust.app.domain.auth.AuthError
import com.goldencrust.app.domain.auth.AuthException
import com.goldencrust.app.domain.auth.login.LoginUseCase
import com.goldencrust.app.domain.auth.validate.PasswordError
import com.goldencrust.app.domain.auth.validate.UsernameError
import com.goldencrust.app.domain.auth.validate.ValidatePasswordUseCase
import com.goldencrust.app.domain.auth.validate.ValidateUsernameUseCase
import com.goldencrust.app.testing.FakeAuthRepository
import com.goldencrust.app.testing.ViewModelTest
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LoginViewModelTest : ViewModelTest() {
    private val auth = FakeAuthRepository()

    private fun createViewModel() = LoginViewModel(
        validateUsername = ValidateUsernameUseCase(),
        validatePassword = ValidatePasswordUseCase(),
        login = LoginUseCase(auth),
    )

    private fun LoginViewModel.fillAndSignIn(username: String, password: String) {
        onAction(LoginAction.UsernameChanged(username))
        onAction(LoginAction.PasswordChanged(password))
        onAction(LoginAction.SignIn)
    }

    // ---------- Стан полів ----------
    @Test
    fun initialStateIsEmpty() {
        assertEquals(LoginState(), createViewModel().state.value)
    }

    @Test
    fun usernameChangedUpdatesStateAndClearsItsError() {
        val viewModel = createViewModel()
        viewModel.onAction(LoginAction.SignIn) // порожні поля -> обидві помилки
        assertEquals(UsernameError.Empty, viewModel.state.value.usernameError)

        viewModel.onAction(LoginAction.UsernameChanged("eugene"))

        assertEquals("eugene", viewModel.state.value.username)
        assertNull(viewModel.state.value.usernameError)
        assertEquals(PasswordError.Empty, viewModel.state.value.passwordError)
    }

    @Test
    fun passwordChangedUpdatesStateAndClearsItsError() {
        val viewModel = createViewModel()
        viewModel.onAction(LoginAction.SignIn)
        assertEquals(PasswordError.Empty, viewModel.state.value.passwordError)

        viewModel.onAction(LoginAction.PasswordChanged("secret"))

        assertEquals("secret", viewModel.state.value.password)
        assertNull(viewModel.state.value.passwordError)
        assertEquals(UsernameError.Empty, viewModel.state.value.usernameError)
    }

    @Test
    fun togglePasswordVisibilityFlipsTheFlag() {
        val viewModel = createViewModel()
        assertFalse(viewModel.state.value.isPasswordVisible)

        viewModel.onAction(LoginAction.TogglePasswordVisibility)
        assertTrue(viewModel.state.value.isPasswordVisible)

        viewModel.onAction(LoginAction.TogglePasswordVisibility)
        assertFalse(viewModel.state.value.isPasswordVisible)
    }

    // ---------- Валідація ----------
    @Test
    fun emptyFieldsShowBothErrorsAndSkipLogin() = runTest {
        val viewModel = createViewModel()

        viewModel.events.test {
            viewModel.onAction(LoginAction.SignIn)
            advanceUntilIdle()

            expectNoEvents()
        }
        assertEquals(UsernameError.Empty, viewModel.state.value.usernameError)
        assertEquals(PasswordError.Empty, viewModel.state.value.passwordError)
        assertFalse(viewModel.state.value.isLoading)
        assertTrue(auth.loginCalls.isEmpty())
    }

    @Test
    fun shortUsernameIsRejectedAfterTrimming() = runTest {
        val viewModel = createViewModel()

        viewModel.fillAndSignIn("  ab  ", "secret")
        advanceUntilIdle()

        assertEquals(UsernameError.TooShort, viewModel.state.value.usernameError)
        assertNull(viewModel.state.value.passwordError)
        assertTrue(auth.loginCalls.isEmpty())
    }

    @Test
    fun threeCharUsernameIsAccepted() = runTest {
        val viewModel = createViewModel()

        viewModel.fillAndSignIn("abc", "secret")
        advanceUntilIdle()

        assertNull(viewModel.state.value.usernameError)
        assertEquals(1, auth.loginCalls.size)
    }

    // ---------- Результат запиту ----------
    @Test
    fun successfulSignInNavigatesHomeAndSendsTrimmedUsername() = runTest {
        val viewModel = createViewModel()

        viewModel.events.test {
            viewModel.fillAndSignIn("  eugene  ", " secret ")

            assertEquals(LoginEvent.NavigateToHome, awaitItem())
        }
        advanceUntilIdle()

        assertEquals(listOf("eugene" to " secret "), auth.loginCalls)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun authErrorFromRepositoryIsShown() = runTest {
        auth.loginResult = Result.failure(AuthException(AuthError.InvalidCredentials))
        val viewModel = createViewModel()

        viewModel.events.test {
            viewModel.fillAndSignIn("eugene", "wrong")

            assertEquals(LoginEvent.ShowError(AuthError.InvalidCredentials), awaitItem())
            expectNoEvents()
        }
    }

    @Test
    fun unknownExceptionIsShownAsUnknownError() = runTest {
        auth.loginResult = Result.failure(IllegalStateException("boom"))
        val viewModel = createViewModel()

        viewModel.events.test {
            viewModel.fillAndSignIn("eugene", "secret")

            assertEquals(LoginEvent.ShowError(AuthError.Unknown), awaitItem())
        }
    }

    @Test
    fun failedSignInKeepsInputAndStopsLoading() = runTest {
        auth.loginResult = Result.failure(AuthException(AuthError.Network))
        val viewModel = createViewModel()

        viewModel.fillAndSignIn("eugene", "secret")
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals("eugene", state.username)
        assertEquals("secret", state.password)
        assertFalse(state.isLoading)
    }

    // ---------- Loading і подвійний клік ----------
    @Test
    fun isLoadingIsTrueWhileRequestIsInProgress() = runTest {
        val gate = CompletableDeferred<Unit>()
        auth.loginGate = gate
        val viewModel = createViewModel()

        viewModel.fillAndSignIn("eugene", "secret")
        runCurrent()

        assertTrue(viewModel.state.value.isLoading)

        gate.complete(Unit)
        advanceUntilIdle()

        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun secondSignInWhileLoadingIsIgnored() = runTest {
        val gate = CompletableDeferred<Unit>()
        auth.loginGate = gate
        val viewModel = createViewModel()

        viewModel.fillAndSignIn("eugene", "secret")
        runCurrent()
        viewModel.onAction(LoginAction.SignIn)
        runCurrent()

        gate.complete(Unit)
        advanceUntilIdle()

        assertEquals(1, auth.loginCalls.size)
        viewModel.events.test {
            assertEquals(LoginEvent.NavigateToHome, awaitItem())
        }
    }

    // ---------- Заглушки ----------
    @Test
    fun forgotPasswordAndRegisterAreCurrentlyNoOps() = runTest {
        val viewModel = createViewModel()
        val before = viewModel.state.value

        viewModel.events.test {
            viewModel.onAction(LoginAction.ForgotPasswordClicked)
            viewModel.onAction(LoginAction.RegisterClicked)
            advanceUntilIdle()

            expectNoEvents()
        }
        assertEquals(before, viewModel.state.value)
    }
}