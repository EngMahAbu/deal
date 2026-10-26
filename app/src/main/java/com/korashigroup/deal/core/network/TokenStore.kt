package com.korashigroup.deal.core.network

import javax.inject.Inject
import javax.inject.Singleton

/** Source of the current access token. Read synchronously because OkHttp interceptors run on its own threads. */
interface TokenStore {
    fun accessToken(): String?
}

/** Stand-in until M3 adds the encrypted, persisted store; it never holds a token yet. */
@Singleton
class InMemoryTokenStore @Inject constructor() : TokenStore {
    @Volatile
    var token: String? = null

    override fun accessToken(): String? = token
}
