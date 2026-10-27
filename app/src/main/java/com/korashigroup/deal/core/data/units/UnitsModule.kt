package com.korashigroup.deal.core.data.units

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class UnitsModule {
    @Binds
    abstract fun bindUnitsRepository(impl: UnitsRepositoryImpl): UnitsRepository

    companion object {
        @Provides
        @Singleton
        fun provideUnitsApi(retrofit: Retrofit): UnitsApi = retrofit.create(UnitsApi::class.java)
    }
}
