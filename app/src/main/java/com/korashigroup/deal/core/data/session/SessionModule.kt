package com.korashigroup.deal.core.data.session

import com.korashigroup.deal.core.network.TokenRefresher
import com.korashigroup.deal.core.network.TokenStore
import com.korashigroup.deal.core.network.di.RefreshClient
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class SessionModule {
    @Binds
    abstract fun bindSessionRepository(impl: SessionRepositoryImpl): SessionRepository

    @Binds
    abstract fun bindTokenStore(impl: SessionStore): TokenStore

    @Binds
    abstract fun bindTokenRefresher(impl: SessionTokenRefresher): TokenRefresher

    companion object {
        @Provides
        @Singleton
        fun provideAuthApi(retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.java)

        @Provides
        @Singleton
        fun provideRefreshApi(@RefreshClient retrofit: Retrofit): RefreshApi =
            retrofit.create(RefreshApi::class.java)
    }
}
