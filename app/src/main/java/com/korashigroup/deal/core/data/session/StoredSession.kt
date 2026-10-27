package com.korashigroup.deal.core.data.session

import com.korashigroup.deal.core.model.User
import kotlinx.serialization.Serializable

/** What is kept on disk, encrypted, between app launches. */
@Serializable
data class StoredSession(
    val accessToken: String,
    val refreshToken: String,
    val expiresAt: String? = null,
    val user: UserDto
)

/** Null when the server left out a token, which leaves nothing usable to store. */
fun AuthResponseDto.toStoredSession(previousUser: UserDto? = null): StoredSession? {
    val access = accessToken?.takeIf { it.isNotBlank() } ?: return null
    val refresh = refreshToken?.takeIf { it.isNotBlank() } ?: return null
    val sessionUser = user ?: previousUser ?: return null
    return StoredSession(access, refresh, expiresAt, sessionUser)
}

fun UserDto.toUser(): User = User(
    id = id,
    fullName = fullName.orEmpty(),
    phone = phone.orEmpty(),
    email = email?.takeIf { it.isNotBlank() },
    roleCode = role,
    isPhoneVerified = isPhoneVerified,
    avatarUrl = avatarUrl?.takeIf { it.isNotBlank() },
    createdAt = createdAt
)
