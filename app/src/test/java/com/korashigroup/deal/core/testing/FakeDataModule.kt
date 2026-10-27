package com.korashigroup.deal.core.testing

import com.korashigroup.deal.core.data.lookups.LookupsModule
import com.korashigroup.deal.core.data.lookups.LookupsRepository
import com.korashigroup.deal.core.data.units.UnitsModule
import com.korashigroup.deal.core.data.units.UnitsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

/** In every Hilt test the repositories serve fixtures, so UI tests never call the production API. */
@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [UnitsModule::class, LookupsModule::class]
)
object FakeDataModule {
    @Provides
    @Singleton
    fun provideUnitsRepository(): UnitsRepository = FakeUnitsRepository()

    @Provides
    @Singleton
    fun provideLookupsRepository(): LookupsRepository = FakeLookupsRepository()
}
