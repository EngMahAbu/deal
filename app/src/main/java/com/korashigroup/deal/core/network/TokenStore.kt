package com.korashigroup.deal.core.network

import javax.inject.Inject
import javax.inject.Singleton

/** Source of the current access token. Read synchronously because OkHttp interceptors run on its own threads. */
interface TokenStore {
    fun accessToken(): String?
}

/** For tests. The app binds the encrypted, persisted `SessionStore` (core/data/session). */
@Singleton
class InMemoryTokenStore @Inject constructor() : TokenStore {
    @Volatile
    var token: String? = null

    override fun accessToken(): String? = token
}
