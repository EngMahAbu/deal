package com.korashigroup.deal.core.data.session

import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.core.network.TokenRefresher
import com.korashigroup.deal.core.network.safeApiCall
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json

@Singleton
class SessionTokenRefresher @Inject constructor(
    private val api: RefreshApi,
    private val store: SessionStore,
    private val json: Json
) : TokenRefresher {
    override fun refresh(): String? = runBlocking {
        val session = store.current() ?: return@runBlocking null
        val result = safeApiCall(json) { api.refresh(RefreshRequestDto(session.refreshToken)) }
        val renewed = (result as? ApiResult.Success)?.data?.toStoredSession(
            previousUser = session.user
        )
        when {
            renewed != null -> {
                store.save(renewed)
                renewed.accessToken
            }

            // Only a rejected refresh token ends the session; a network or server error keeps it for a later try.
            result is ApiResult.Failure && result.error.isRejection() -> {
                store.clear()
                null
            }

            else -> null
        }
    }

    private fun DataError.isRejection(): Boolean =
        this is DataError.Unauthorized || this is DataError.Validation || this is DataError.NotFound
}
