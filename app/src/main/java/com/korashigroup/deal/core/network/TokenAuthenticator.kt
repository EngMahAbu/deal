package com.korashigroup.deal.core.network

import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

/** Exchanges the refresh token for a new access token. Blocking: it runs on an OkHttp thread. */
fun interface TokenRefresher {
    /** The new access token, or null when refreshing failed. A rejected refresh token also ends the session. */
    fun refresh(): String?
}

/**
 * Answers a 401 on an authenticated call by refreshing once and retrying. Single-flight: concurrent 401s queue on
 * the lock, and those that find a newer token than the one they sent retry with it instead of refreshing again.
 */
class TokenAuthenticator(
    private val tokenStore: TokenStore,
    private val refresher: TokenRefresher
) : Authenticator {
    private val lock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        val sentHeader = response.request.header(AuthInterceptor.AUTHORIZATION) ?: return null
        // A retried call that fails again means the new token is rejected too; stop instead of looping.
        if (response.priorResponse != null) return null
        val sentToken = sentHeader.removePrefix(BEARER)
        val token = synchronized(lock) {
            val current = tokenStore.accessToken()
            when {
                current.isNullOrBlank() -> null
                current != sentToken -> current
                else -> refresher.refresh()
            }
        } ?: return null
        return response.request.newBuilder().header(
            AuthInterceptor.AUTHORIZATION,
            BEARER + token
        ).build()
    }

    private companion object {
        const val BEARER = "Bearer "
    }
}
