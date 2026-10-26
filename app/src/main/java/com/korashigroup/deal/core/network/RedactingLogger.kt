package com.korashigroup.deal.core.network

import okhttp3.logging.HttpLoggingInterceptor

/**
 * Masks secrets and personal data in HTTP log lines before they reach [delegate] (AGENTS.md section 7). The
 * Authorization header is redacted by the logging interceptor itself; this covers JSON bodies such as login
 * requests and auth responses.
 */
class RedactingLogger(private val delegate: HttpLoggingInterceptor.Logger) :
    HttpLoggingInterceptor.Logger {
    override fun log(message: String) {
        delegate.log(redact(message))
    }

    companion object {
        const val MASK = "██"

        // Any key containing phone, password, token or whatsapp (sellerPhone, newPassword, refreshToken, ...),
        // plus OTP codes. Unit public codes are masked too; that only costs some readability in debug logs.
        private const val SENSITIVE_KEY = "[^\"]*(?:phone|password|token|whatsapp)[^\"]*|code|otp"

        // Matches "key": "value" and "key": 123 for a sensitive key, case-insensitively.
        private val SENSITIVE_FIELD = Regex(
            "\"($SENSITIVE_KEY)\"\\s*:\\s*(\"(?:[^\"\\\\]|\\\\.)*\"|-?\\d+)",
            RegexOption.IGNORE_CASE
        )

        // Same keys as query parameters, e.g. ?phone=...
        private val SENSITIVE_QUERY =
            Regex("([?&](?:$SENSITIVE_KEY)=)[^&\\s]+", RegexOption.IGNORE_CASE)

        // Egyptian mobile numbers wherever they appear (01xxxxxxxxx, +201xxxxxxxxx, 00201xxxxxxxxx).
        private val EGYPT_MOBILE = Regex("(?<!\\d)(?:\\+?20|0020)?01[0125]\\d{8}(?!\\d)")

        fun redact(message: String): String = message
            .replace(SENSITIVE_FIELD) { "\"${it.groupValues[1]}\":\"$MASK\"" }
            .replace(SENSITIVE_QUERY) { "${it.groupValues[1]}$MASK" }
            .replace(EGYPT_MOBILE, MASK)
    }
}

/** Body logging only in debug builds, with the Authorization header and sensitive JSON fields masked. */
fun dealLoggingInterceptor(
    debug: Boolean,
    logger: HttpLoggingInterceptor.Logger = HttpLoggingInterceptor.Logger.DEFAULT
): HttpLoggingInterceptor = HttpLoggingInterceptor(RedactingLogger(logger)).apply {
    level = if (debug) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
    redactHeader(AuthInterceptor.AUTHORIZATION)
    redactHeader("Set-Cookie")
    redactHeader("Cookie")
}
