package com.goldencrust.app.presentation.ui

import com.goldencrust.app.domain.auth.AuthError
import goldencrustapp.shared.generated.resources.Res
import goldencrustapp.shared.generated.resources.error_auth_account_locked
import goldencrustapp.shared.generated.resources.error_auth_email_not_confirmed
import goldencrustapp.shared.generated.resources.error_auth_invalid_credentials
import goldencrustapp.shared.generated.resources.error_auth_invalid_input
import goldencrustapp.shared.generated.resources.error_auth_network
import goldencrustapp.shared.generated.resources.error_auth_server
import goldencrustapp.shared.generated.resources.error_auth_session_expired
import goldencrustapp.shared.generated.resources.error_auth_unknown
import org.jetbrains.compose.resources.StringResource

fun AuthError.toMessageRes(): StringResource = when (this) {
    AuthError.InvalidCredentials -> Res.string.error_auth_invalid_credentials
    AuthError.EmailNotConfirmed -> Res.string.error_auth_email_not_confirmed
    AuthError.AccountLocked -> Res.string.error_auth_account_locked
    AuthError.InvalidInput -> Res.string.error_auth_invalid_input
    AuthError.SessionExpired -> Res.string.error_auth_session_expired
    AuthError.Network -> Res.string.error_auth_network
    AuthError.Server -> Res.string.error_auth_server
    AuthError.Unknown -> Res.string.error_auth_unknown
}