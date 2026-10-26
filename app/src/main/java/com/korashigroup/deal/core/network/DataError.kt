package com.korashigroup.deal.core.network

/**
 * Failures a repository can report. [message] is the server's own text when it sent one; the backend writes it in
 * Arabic whatever the Accept-Language, so the UI should prefer its own localized string per error type.
 */
sealed interface DataError {
    val message: String? get() = null

    data object Network : DataError

    data object Unauthorized : DataError

    data class NotFound(override val message: String? = null) : DataError

    /** [fieldErrors] maps a field name (as the server spells it) to its messages; "" holds errors with no field. */
    data class Validation(
        val fieldErrors: Map<String, List<String>> = emptyMap(),
        override val message: String? = null
    ) : DataError

    data class Server(val code: Int, override val message: String? = null) : DataError

    data object Unknown : DataError
}
