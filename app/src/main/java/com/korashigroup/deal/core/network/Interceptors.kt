package com.korashigroup.deal.core.network

import java.util.Locale
import javax.inject.Inject
import okhttp3.Interceptor
import okhttp3.Response

/** The app language the backend should answer in: "ar" (default) or "en". */
fun interface LanguageProvider {
    fun language(): String
}

class SystemLanguageProvider @Inject constructor() : LanguageProvider {
    override fun language(): String = if (Locale.getDefault().language == "en") "en" else "ar"
}

class AcceptLanguageInterceptor(private val languageProvider: LanguageProvider) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response = chain.proceed(
        chain.request().newBuilder().header("Accept-Language", languageProvider.language()).build()
    )
}

/** Adds the bearer token when there is one and the request has not set its own Authorization header. */
class AuthInterceptor(private val tokenStore: TokenStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val token = tokenStore.accessToken()
        if (token.isNullOrBlank() ||
            request.header(AUTHORIZATION) != null
        ) {
            return chain.proceed(request)
        }
        return chain.proceed(request.newBuilder().header(AUTHORIZATION, "Bearer $token").build())
    }

    companion object {
        const val AUTHORIZATION = "Authorization"
    }
}
