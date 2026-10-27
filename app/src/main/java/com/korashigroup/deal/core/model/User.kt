package com.korashigroup.deal.core.model

/**
 * The signed-in user. [roleCode] stays a bare integer for now: Swagger only lists 1–6 and the names are an open
 * backend gap (AGENTS.md section 6), so a `UserRole` enum waits until they are confirmed.
 */
data class User(
    val id: String,
    val fullName: String,
    val phone: String,
    val email: String?,
    val roleCode: Int,
    val isPhoneVerified: Boolean,
    val avatarUrl: String?,
    /** When the account was created, ISO-8601 as the server sends it; shown as "Member since". */
    val createdAt: String? = null
)
