package com.goldencrust.app.presentation.ui

import com.goldencrust.app.domain.common.ApiError
import goldencrustapp.shared.generated.resources.Res
import goldencrustapp.shared.generated.resources.error_api_network
import goldencrustapp.shared.generated.resources.error_api_not_found
import goldencrustapp.shared.generated.resources.error_api_server
import goldencrustapp.shared.generated.resources.error_api_unauthorized
import goldencrustapp.shared.generated.resources.error_api_unknown
import org.jetbrains.compose.resources.StringResource

fun ApiError.toMessageRes(): StringResource = when (this) {
    ApiError.Unauthorized -> Res.string.error_api_unauthorized
    ApiError.NotFound -> Res.string.error_api_not_found
    ApiError.Network -> Res.string.error_api_network
    ApiError.Server -> Res.string.error_api_server
    ApiError.Unknown -> Res.string.error_api_unknown
}