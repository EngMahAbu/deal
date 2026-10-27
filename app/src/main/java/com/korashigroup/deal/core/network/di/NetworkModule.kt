package com.korashigroup.deal.core.network.di

import com.korashigroup.deal.BuildConfig
import com.korashigroup.deal.core.network.AcceptLanguageInterceptor
import com.korashigroup.deal.core.network.AuthInterceptor
import com.korashigroup.deal.core.network.LanguageProvider
import com.korashigroup.deal.core.network.SystemLanguageProvider
import com.korashigroup.deal.core.network.TokenAuthenticator
import com.korashigroup.deal.core.network.TokenRefresher
import com.korashigroup.deal.core.network.TokenStore
import com.korashigroup.deal.core.network.dealLoggingInterceptor
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.TimeUnit
import javax.inject.Qualifier
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/** The Retrofit used only for `POST /api/auth/refresh`: no bearer token and no authenticator. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RefreshClient

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    private const val TIMEOUT_SECONDS = 30L

    @Provides
    @Singleton
    fun provideJson(): Json = dealJson

    @Provides
    @Singleton
    fun provideOkHttpClient(
        tokenStore: TokenStore,
        refresher: TokenRefresher,
        languageProvider: LanguageProvider
    ): OkHttpClient = baseClient(languageProvider)
        .addInterceptor(AuthInterceptor(tokenStore))
        .addInterceptor(dealLoggingInterceptor(debug = BuildConfig.DEBUG))
        .authenticator(TokenAuthenticator(tokenStore, refresher))
        .build()

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient, json: Json): Retrofit = retrofit(client, json)

    @Provides
    @Singleton
    @RefreshClient
    fun provideRefreshRetrofit(languageProvider: LanguageProvider, json: Json): Retrofit {
        val client = baseClient(languageProvider)
            .addInterceptor(dealLoggingInterceptor(debug = BuildConfig.DEBUG))
            .build()
        return retrofit(client, json)
    }

    private fun baseClient(languageProvider: LanguageProvider): OkHttpClient.Builder =
        OkHttpClient.Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .addInterceptor(AcceptLanguageInterceptor(languageProvider))

    private fun retrofit(client: OkHttpClient, json: Json): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
}

/** Lenient on purpose: the backend may add fields or send nulls where Swagger says otherwise. */
val dealJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
    coerceInputValues = true
}

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkBindings {
    @Binds
    abstract fun bindLanguageProvider(impl: SystemLanguageProvider): LanguageProvider
}
