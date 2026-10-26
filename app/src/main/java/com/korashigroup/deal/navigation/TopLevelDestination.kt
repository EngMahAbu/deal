package com.korashigroup.deal.navigation

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import kotlin.reflect.KClass

/** The five bottom-bar tabs (doc 02 section 7), in reading order; the bar mirrors itself in RTL. */
enum class TopLevelDestination(
    val route: Any,
    val routeClass: KClass<*>,
    @StringRes val label: Int
) {
    Home(HomeRoute, HomeRoute::class, R.string.tab_home),
    Search(SearchRoute, SearchRoute::class, R.string.tab_search),
    Sell(SellRoute, SellRoute::class, R.string.tab_sell),
    Offers(OffersRoute, OffersRoute::class, R.string.tab_offers),
    Profile(ProfileRoute, ProfileRoute::class, R.string.tab_profile)
    ;

    val icon: ImageVector
        @Composable get() = when (this) {
            Home -> DealIcons.Home
            Search -> DealIcons.Search
            Sell -> DealIcons.PlusCircle
            Offers -> DealIcons.MessageSquare
            Profile -> DealIcons.User
        }
}
