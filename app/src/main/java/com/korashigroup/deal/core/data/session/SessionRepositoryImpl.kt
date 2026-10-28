package com.korashigroup.deal.core.data.session

import com.korashigroup.deal.core.model.User
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.core.network.map
import com.korashigroup.deal.core.network.onSuccess
import com.korashigroup.deal.core.network.safeApiCall
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

@Singleton
class SessionRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val store: SessionStore,
    private val json: Json
) : SessionRepository {
    override val currentUser: Flow<User?> =
        store.session.map { it?.user?.toUser() }.distinctUntilChanged()

    override suspend fun login(phone: String, password: String): ApiResult<User> =
        signIn { api.login(LoginRequestDto(phone, password)) }

    override suspend fun startRegistration(
        fullName: String,
        phone: String,
        password: String
    ): ApiResult<Unit> = safeApiCall(json) {
        api.startRegistration(RegisterStartRequestDto(fullName, phone, password))
    }

    override suspend fun register(
        fullName: String,
        phone: String,
        password: String,
        code: String
    ): ApiResult<User> =
        signIn { api.register(RegisterRequestDto(fullName, phone, password, code)) }

    /** Runs a call that answers with tokens and keeps the session it returns. */
    private suspend fun signIn(call: suspend () -> AuthResponseDto): ApiResult<User> {
        val result = safeApiCall(json) { call() }
        if (result is ApiResult.Failure) return result
        val session = (result as ApiResult.Success).data.toStoredSession()
            ?: return ApiResult.Failure(DataError.Unknown)
        store.save(session)
        return ApiResult.Success(session.user.toUser())
    }

    override suspend fun refreshCurrentUser(): ApiResult<User> =
        safeApiCall(json) { api.me() }.onSuccess { user ->
            store.current()?.let { store.save(it.copy(user = user)) }
        }.map { it.toUser() }

    override suspend fun logout() {
        val session = store.current() ?: return
        // Best effort: an offline or failed call must not keep the user signed in on this device.
        safeApiCall(json) { api.logout(RefreshRequestDto(session.refreshToken)) }
        store.clear()
    }
}
