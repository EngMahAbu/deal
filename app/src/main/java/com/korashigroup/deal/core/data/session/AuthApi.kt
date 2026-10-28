package com.korashigroup.deal.core.data.session

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/** Sign-in, sign-up and the current user (doc 05, "Auth"). OTP login and password reset come with their screens. */
interface AuthApi {
    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequestDto): AuthResponseDto

    /** Texts a confirmation code to the phone; the account is only created by [register]. */
    @POST("api/auth/register/start")
    suspend fun startRegistration(@Body body: RegisterStartRequestDto)

    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequestDto): AuthResponseDto

    @POST("api/auth/logout")
    suspend fun logout(@Body body: RefreshRequestDto)

    @GET("api/auth/me")
    suspend fun me(): UserDto
}

/**
 * Built on a client without the auth interceptor and authenticator, so a refresh that itself fails with 401 cannot
 * start another refresh.
 */
interface RefreshApi {
    @POST("api/auth/refresh")
    suspend fun refresh(@Body body: RefreshRequestDto): AuthResponseDto
}
