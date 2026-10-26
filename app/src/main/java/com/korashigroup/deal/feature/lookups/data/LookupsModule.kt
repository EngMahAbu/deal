package com.korashigroup.deal.feature.lookups.data

import com.korashigroup.deal.feature.lookups.domain.LookupsRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class LookupsModule {
    @Binds
    abstract fun bindLookupsRepository(impl: LookupsRepositoryImpl): LookupsRepository

    companion object {
        @Provides
        @Singleton
        fun provideLookupsApi(retrofit: Retrofit): LookupsApi =
            retrofit.create(LookupsApi::class.java)
    }
}
