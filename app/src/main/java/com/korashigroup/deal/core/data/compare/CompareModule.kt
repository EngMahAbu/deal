package com.korashigroup.deal.core.data.compare

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CompareModule {
    @Binds
    @Singleton
    abstract fun bindCompareRepository(impl: CompareRepositoryImpl): CompareRepository
}
