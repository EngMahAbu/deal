package com.korashigroup.deal.navigation

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import kotlin.reflect.KClass

/** The five bottom-bar tabs, in the iOS app's order (2026-10-27); the bar mirrors itself in RTL. */
enum class TopLevelDestination(
    val route: Any,
    val routeClass: KClass<*>,
    @StringRes val label: Int
) {
    Home(HomeRoute, HomeRoute::class, R.string.tab_home),
    Sell(SellRoute, SellRoute::class, R.string.tab_sell),
    Swap(SwapRoute, SwapRoute::class, R.string.tab_swap),
    Buy(BuyRoute, BuyRoute::class, R.string.tab_buy),
    Account(AccountRoute, AccountRoute::class, R.string.tab_account)
    ;

    /** Opens only for a signed-in user; signed out, sign-in comes first (owner decisions 2026-11-09: Buy, then Sell and Swap). */
    val requiresSignIn: Boolean get() = this == Buy || this == Sell || this == Swap

    val icon: ImageVector
        @Composable get() = when (this) {
            Home -> DealIcons.Home
            Sell -> DealIcons.Tag
            Swap -> DealIcons.Repeat
            Buy -> DealIcons.Search
            Account -> DealIcons.ClipboardList
        }
}
