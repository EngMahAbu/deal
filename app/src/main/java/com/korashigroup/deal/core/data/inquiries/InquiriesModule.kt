package com.korashigroup.deal.core.data.inquiries

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class InquiriesModule {
    @Binds
    abstract fun bindInquiriesRepository(impl: InquiriesRepositoryImpl): InquiriesRepository

    companion object {
        @Provides
        @Singleton
        fun provideInquiriesApi(retrofit: Retrofit): InquiriesApi =
            retrofit.create(InquiriesApi::class.java)
    }
}
