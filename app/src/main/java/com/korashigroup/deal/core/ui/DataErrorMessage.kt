package com.korashigroup.deal.core.ui

import androidx.annotation.StringRes
import com.korashigroup.deal.R
import com.korashigroup.deal.core.network.DataError

/**
 * Localized message for a failure. The server's own message is Arabic-only (doc 05), so screens use these strings
 * instead and keep server text for field-level validation hints.
 */
@StringRes
fun DataError.messageRes(): Int = when (this) {
    DataError.Network -> R.string.error_network
    DataError.Unauthorized -> R.string.error_unauthorized
    is DataError.NotFound -> R.string.error_not_found
    is DataError.Validation -> R.string.error_validation
    is DataError.Server -> R.string.error_server
    DataError.Unknown -> R.string.error_unknown
}
