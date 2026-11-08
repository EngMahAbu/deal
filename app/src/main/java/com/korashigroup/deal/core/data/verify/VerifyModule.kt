package com.korashigroup.deal.core.data.verify

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class VerifyModule {
    @Binds
    abstract fun bindVerifyRepository(impl: VerifyRepositoryImpl): VerifyRepository

    companion object {
        @Provides
        @Singleton
        fun provideVerifyApi(retrofit: Retrofit): VerifyApi = retrofit.create(VerifyApi::class.java)
    }
}
