package com.korashigroup.deal.core.testing

import com.korashigroup.deal.core.data.session.SessionRepository
import com.korashigroup.deal.core.model.User
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.DataError
import kotlinx.coroutines.flow.MutableStateFlow

/** Signed out unless a test sets [user]. The real store needs the Android Keystore, which Robolectric lacks. */
class FakeSessionRepository(initialUser: User? = null) : SessionRepository {
    val user = MutableStateFlow(initialUser)

    override val currentUser = user

    override suspend fun login(phone: String, password: String): ApiResult<User> =
        ApiResult.Failure(DataError.Unauthorized)

    override suspend fun startRegistration(
        fullName: String,
        phone: String,
        password: String
    ): ApiResult<Unit> = ApiResult.Failure(DataError.Network)

    override suspend fun register(
        fullName: String,
        phone: String,
        password: String,
        code: String
    ): ApiResult<User> = ApiResult.Failure(DataError.Network)

    override suspend fun refreshCurrentUser(): ApiResult<User> =
        user.value?.let { ApiResult.Success(it) } ?: ApiResult.Failure(DataError.Unauthorized)

    override suspend fun logout() {
        user.value = null
    }
}
