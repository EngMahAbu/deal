package com.korashigroup.deal.core.testing

import com.korashigroup.deal.core.data.compare.CompareModule
import com.korashigroup.deal.core.data.compare.CompareRepository
import com.korashigroup.deal.core.data.favorites.FavoritesModule
import com.korashigroup.deal.core.data.favorites.FavoritesRepository
import com.korashigroup.deal.core.data.inquiries.InquiriesModule
import com.korashigroup.deal.core.data.inquiries.InquiriesRepository
import com.korashigroup.deal.core.data.lookups.LookupsModule
import com.korashigroup.deal.core.data.lookups.LookupsRepository
import com.korashigroup.deal.core.data.session.SessionModule
import com.korashigroup.deal.core.data.session.SessionRepository
import com.korashigroup.deal.core.data.units.UnitsModule
import com.korashigroup.deal.core.data.units.UnitsRepository
import com.korashigroup.deal.core.data.verify.VerifyModule
import com.korashigroup.deal.core.data.verify.VerifyRepository
import com.korashigroup.deal.core.network.InMemoryTokenStore
import com.korashigroup.deal.core.network.TokenRefresher
import com.korashigroup.deal.core.network.TokenStore
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

/** In every Hilt test the repositories serve fixtures, so UI tests never call the production API. */
@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [
        UnitsModule::class,
        LookupsModule::class,
        SessionModule::class,
        FavoritesModule::class,
        VerifyModule::class,
        InquiriesModule::class,
        CompareModule::class
    ]
)
object FakeDataModule {
    @Provides
    @Singleton
    fun provideCompareRepository(): CompareRepository = FakeCompareRepository()

    @Provides
    @Singleton
    fun provideUnitsRepository(): UnitsRepository = FakeUnitsRepository()

    @Provides
    @Singleton
    fun provideLookupsRepository(): LookupsRepository = FakeLookupsRepository()

    @Provides
    @Singleton
    fun provideSessionRepository(): SessionRepository = FakeSessionRepository()

    @Provides
    @Singleton
    fun provideFavoritesRepository(): FavoritesRepository = FakeFavoritesRepository()

    @Provides
    @Singleton
    fun provideVerifyRepository(): VerifyRepository = FakeVerifyRepository()

    @Provides
    @Singleton
    fun provideInquiriesRepository(): InquiriesRepository = FakeInquiriesRepository()

    @Provides
    @Singleton
    fun provideTokenStore(): TokenStore = InMemoryTokenStore()

    @Provides
    @Singleton
    fun provideTokenRefresher(): TokenRefresher = TokenRefresher { null }
}
