package com.korashigroup.deal.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.korashigroup.deal.R
import com.korashigroup.deal.feature.auth.ui.LoginScreen
import com.korashigroup.deal.feature.favorites.ui.SavedScreen
import com.korashigroup.deal.feature.home.ui.HomeScreen
import com.korashigroup.deal.feature.lookups.ui.LookupsScreen
import com.korashigroup.deal.feature.profile.ui.AccountScreen
import com.korashigroup.deal.feature.protection.ui.ProtectionScreen
import com.korashigroup.deal.feature.sell.ui.SellScreen
import com.korashigroup.deal.feature.sell.ui.request.SellRequestScreen
import com.korashigroup.deal.feature.swap.ui.SwapScreen
import com.korashigroup.deal.feature.units.ui.buy.BuyScreen
import com.korashigroup.deal.feature.units.ui.detail.UnitDetailScreen

/** App navigation graph. Every screen is a placeholder until its milestone (06_milestones.md) replaces it. */
@Composable
fun DealNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    val navigate: (Any) -> Unit = { navController.navigate(it) }
    val back: () -> Unit = { navController.navigateUp() }

    NavHost(navController = navController, startDestination = HomeRoute, modifier = modifier) {
        tabs(navigate, openTab = { navController.navigateToTab(it) })
        details(navController, navigate, back)
        profileScreens(navigate, back, openTab = { navController.navigateToTab(it) })
        authGraph(navController, navigate, back)
    }
}

private fun NavGraphBuilder.tabs(navigate: (Any) -> Unit, openTab: (TopLevelDestination) -> Unit) {
    composable<HomeRoute> {
        HomeScreen(
            onOpenBuy = { openTab(TopLevelDestination.Buy) },
            onOpenSellerRules = { navigate(ProtectionRoute(buyer = false)) },
            onOpenBuyerRules = { navigate(ProtectionRoute(buyer = true)) },
            onOpenVerifyUnit = { navigate(VerifyUnitRoute) },
            onOpenUnit = { navigate(UnitDetailRoute(it)) },
            onOpenSellTab = { openTab(TopLevelDestination.Sell) },
            onOpenSwapTab = { openTab(TopLevelDestination.Swap) },
            onOpenStatementRequest = { navigate(StatementRequestRoute) },
            onOpenLogin = { navigate(AuthGraph) }
        )
    }
    composable<SellRoute> {
        SellScreen(
            onOpenRules = { navigate(ProtectionRoute(buyer = false)) },
            onOpenTerms = { navigate(TermsRoute) },
            // iOS: "Track your request" opens My account, where the sell requests are listed.
            onOpenSellRequests = { openTab(TopLevelDestination.Account) }
        )
    }
    composable<SwapRoute> {
        SwapScreen(
            onOpenUnit = { navigate(UnitDetailRoute(it)) },
            onOpenLogin = { navigate(AuthGraph) }
        )
    }
    composable<BuyRoute> {
        BuyScreen(
            onOpenUnit = { navigate(UnitDetailRoute(it)) },
            onOpenSell = { openTab(TopLevelDestination.Sell) },
            onOpenLogin = { navigate(AuthGraph) }
        )
    }
    composable<AccountRoute> {
        AccountScreen(
            onOpenLogin = { navigate(AuthGraph) },
            onOpenSellRequests = { navigate(MySellRequestsRoute) },
            onOpenFavourites = { navigate(FavouritesRoute) },
            onOpenComparisons = { navigate(ComparisonsRoute) },
            onOpenOffers = { navigate(OffersRoute) },
            onOpenSell = { openTab(TopLevelDestination.Sell) },
            onOpenSellRequest = { navigate(SellRequestDetailRoute(it)) }
        )
    }
}

private fun NavGraphBuilder.details(
    navController: NavHostController,
    navigate: (Any) -> Unit,
    back: () -> Unit
) {
    composable<MenuRoute> {
        PlaceholderScreen(
            title = R.string.screen_menu,
            onNavigate = navigate,
            onBack = back,
            links = listOf(
                PlaceholderLink(R.string.screen_offers, OffersRoute),
                PlaceholderLink(R.string.protection_title, ProtectionRoute()),
                PlaceholderLink(R.string.screen_favourites, FavouritesRoute),
                PlaceholderLink(R.string.screen_terms, TermsRoute),
                PlaceholderLink(R.string.screen_lookups, LookupsDebugRoute)
            )
        )
    }
    composable<StatementRequestRoute> {
        PlaceholderScreen(R.string.screen_statement_request, navigate, onBack = back)
    }
    composable<ProtectionRoute> {
        ProtectionScreen(
            onClose = back,
            onOpenTerms = { navigate(TermsRoute) },
            onOpenSell = { navController.navigateToTab(TopLevelDestination.Sell) },
            onOpenBuy = { navController.navigateToTab(TopLevelDestination.Buy) }
        )
    }
    composable<VerifyUnitRoute> {
        PlaceholderScreen(R.string.screen_verify_unit, navigate, onBack = back)
    }
    composable<OffersRoute> {
        PlaceholderScreen(
            title = R.string.screen_offers,
            onNavigate = navigate,
            onBack = back,
            links = listOf(
                PlaceholderLink(R.string.screen_offer_detail, OfferDetailRoute("sample")),
                PlaceholderLink(R.string.screen_received_offers, ReceivedOffersRoute)
            )
        )
    }
    composable<UnitDetailRoute> { entry ->
        // Fixed when the screen opens, so pushing a similar unit on top does not relabel this one.
        val backTab = remember(entry) {
            navController.previousBackStackEntry?.destination?.topLevelDestination()
        }
        UnitDetailScreen(
            backLabel = backTab?.let { stringResource(it.label) },
            onBack = back,
            onOpenUnit = { navigate(UnitDetailRoute(it)) },
            onOpenVerify = { navigate(VerifyUnitRoute) },
            onOpenSell = { navController.navigateToTab(TopLevelDestination.Sell) },
            onOpenOffers = { navigate(OffersRoute) },
            onOpenLogin = { navigate(AuthGraph) }
        )
    }
    composable<OfferDetailRoute> {
        PlaceholderScreen(R.string.screen_offer_detail, navigate, onBack = back)
    }
    composable<ReceivedOffersRoute> {
        PlaceholderScreen(R.string.screen_received_offers, navigate, onBack = back)
    }
    composable<LookupsDebugRoute> { LookupsScreen(onBack = back) }
    composable<SellRequestRoute> {
        PlaceholderScreen(R.string.screen_sell_request, navigate, onBack = back)
    }
}

private fun NavGraphBuilder.profileScreens(
    navigate: (Any) -> Unit,
    back: () -> Unit,
    openTab: (TopLevelDestination) -> Unit
) {
    composable<FavouritesRoute> {
        SavedScreen(
            onClose = back,
            onOpenUnit = { navigate(UnitDetailRoute(it)) },
            onOpenBuy = { openTab(TopLevelDestination.Buy) }
        )
    }
    composable<NotificationsRoute> {
        PlaceholderScreen(R.string.screen_notifications, navigate, onBack = back)
    }
    composable<TermsRoute> { PlaceholderScreen(R.string.screen_terms, navigate, onBack = back) }
    composable<ComparisonsRoute> {
        PlaceholderScreen(R.string.account_tile_comparisons, navigate, onBack = back)
    }
    composable<MySellRequestsRoute> {
        PlaceholderScreen(R.string.screen_my_sell_requests, navigate, onBack = back)
    }
    composable<SellRequestDetailRoute> { SellRequestScreen(onClose = back) }
}

private fun NavGraphBuilder.authGraph(
    navController: NavHostController,
    navigate: (Any) -> Unit,
    back: () -> Unit
) {
    // Closing or finishing sign-in leaves the whole flow at once, back to the screen that opened it.
    val leaveAuth: () -> Unit = { navController.popBackStack<AuthGraph>(inclusive = true) }
    navigation<AuthGraph>(startDestination = LoginRoute) {
        composable<LoginRoute> {
            LoginScreen(
                onLoggedIn = leaveAuth,
                onClose = leaveAuth,
                onOpenForgotPassword = { navigate(ResetPasswordRoute) },
                onOpenRegister = { navigate(RegisterRoute) }
            )
        }
        composable<RegisterRoute> {
            PlaceholderScreen(R.string.screen_register, navigate, onBack = back)
        }
        composable<VerifyOtpRoute> {
            PlaceholderScreen(R.string.screen_verify_otp, navigate, onBack = back)
        }
        composable<ResetPasswordRoute> {
            PlaceholderScreen(R.string.screen_reset_password, navigate, onBack = back)
        }
    }
}
