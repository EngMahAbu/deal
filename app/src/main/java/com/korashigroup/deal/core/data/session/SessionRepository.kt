package com.korashigroup.deal.core.data.session

import com.korashigroup.deal.core.model.User
import com.korashigroup.deal.core.network.ApiResult
import kotlinx.coroutines.flow.Flow

/** The signed-in session, shared by every feature that needs to know who the user is. */
interface SessionRepository {
    /** The signed-in user, or null when signed out. Survives app restarts; turns null if a refresh is rejected. */
    val currentUser: Flow<User?>

    suspend fun login(phone: String, password: String): ApiResult<User>

    /** Texts the sign-up code. Calling it again resends the code; the server answers 429 when that is too soon. */
    suspend fun startRegistration(
        fullName: String,
        phone: String,
        password: String
    ): ApiResult<Unit>

    /** Creates the account with the texted code and signs in. */
    suspend fun register(
        fullName: String,
        phone: String,
        password: String,
        code: String
    ): ApiResult<User>

    /** Reloads the user from `GET /api/auth/me` and keeps the stored copy current. */
    suspend fun refreshCurrentUser(): ApiResult<User>

    /** Ends the session on the server when it can, and always signs out locally. */
    suspend fun logout()
}
