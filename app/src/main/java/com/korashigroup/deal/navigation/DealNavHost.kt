package com.korashigroup.deal.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.korashigroup.deal.R
import com.korashigroup.deal.feature.about.ui.AboutScreen
import com.korashigroup.deal.feature.auth.ui.LoginScreen
import com.korashigroup.deal.feature.auth.ui.RegisterScreen
import com.korashigroup.deal.feature.comparisons.ui.custom.CompareScreen
import com.korashigroup.deal.feature.contact.ui.ContactScreen
import com.korashigroup.deal.feature.faq.ui.FaqScreen
import com.korashigroup.deal.feature.favorites.ui.SavedScreen
import com.korashigroup.deal.feature.home.ui.HomeScreen
import com.korashigroup.deal.feature.inquiries.ui.ThanksKind
import com.korashigroup.deal.feature.inquiries.ui.ThanksScreen
import com.korashigroup.deal.feature.legal.ui.PrivacyScreen
import com.korashigroup.deal.feature.legal.ui.TermsScreen
import com.korashigroup.deal.feature.lookups.ui.LookupsScreen
import com.korashigroup.deal.feature.menu.ui.MenuItem
import com.korashigroup.deal.feature.menu.ui.MenuScreen
import com.korashigroup.deal.feature.notifications.ui.NotificationsScreen
import com.korashigroup.deal.feature.offers.ui.OffersScreen
import com.korashigroup.deal.feature.offers.ui.unit.UnitOfferPanel
import com.korashigroup.deal.feature.profile.ui.AccountScreen
import com.korashigroup.deal.feature.protection.ui.PromiseScreen
import com.korashigroup.deal.feature.protection.ui.ProtectionScreen
import com.korashigroup.deal.feature.sell.ui.SellScreen
import com.korashigroup.deal.feature.sell.ui.request.SellRequestScreen
import com.korashigroup.deal.feature.statement.ui.StatementRequestScreen
import com.korashigroup.deal.feature.swap.ui.SwapScreen
import com.korashigroup.deal.feature.units.ui.buy.BuyScreen
import com.korashigroup.deal.feature.units.ui.detail.UnitDetailScreen
import com.korashigroup.deal.feature.verify.ui.VerifyUnitScreen

/** App navigation graph. Every screen is a placeholder until its milestone (06_milestones.md) replaces it. */
@Composable
fun DealNavHost(
    navController: NavHostController,
    /** Every tab switch goes through here, so a signed-in-only tab is gated in one place ([DealApp]). */
    openTab: (TopLevelDestination) -> Unit,
    /** Runs after sign-in or sign-up has left the auth flow. */
    onSignedIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    val navigate: (Any) -> Unit = { navController.navigate(it) }
    val back: () -> Unit = { navController.navigateUp() }

    NavHost(navController = navController, startDestination = HomeRoute, modifier = modifier) {
        tabs(navigate, openTab)
        details(navController, navigate, back, openTab)
        profileScreens(navigate, back, openTab)
        authGraph(navController, navigate, back, onSignedIn)
    }
}

private fun NavGraphBuilder.tabs(navigate: (Any) -> Unit, openTab: (TopLevelDestination) -> Unit) {
    composable<HomeRoute> {
        HomeScreen(
            onOpenBuy = { openTab(TopLevelDestination.Buy) },
            onOpenSellerRules = { navigate(ProtectionRoute(tab = "sell")) },
            onOpenBuyerRules = { navigate(ProtectionRoute(tab = "buy")) },
            onOpenVerifyUnit = { navigate(VerifyUnitRoute()) },
            onOpenUnit = { navigate(UnitDetailRoute(it)) },
            onOpenSellTab = { openTab(TopLevelDestination.Sell) },
            onOpenSwapTab = { openTab(TopLevelDestination.Swap) },
            onOpenStatementRequest = { navigate(StatementRequestRoute) },
            onOpenLogin = { navigate(AuthGraph) }
        )
    }
    composable<SellRoute> {
        SellScreen(
            onOpenRules = { navigate(ProtectionRoute(tab = "sell")) },
            onOpenTerms = { navigate(TermsRoute) },
            onOpenThanks = { code ->
                navigate(ThanksRoute(kind = ThanksKind.SELL.id, referenceCode = code))
            },
            onOpenLogin = { navigate(AuthGraph) }
        )
    }
    composable<SwapRoute> {
        SwapScreen(
            onOpenUnit = { navigate(UnitDetailRoute(it)) },
            onOpenLogin = { navigate(AuthGraph) },
            onOpenThanks = { inquiryId, unitId ->
                navigate(
                    ThanksRoute(
                        kind = ThanksKind.SWAP.id,
                        inquiryId = inquiryId.toString(),
                        unitId = unitId
                    )
                )
            }
        )
    }
    composable<BuyRoute> {
        BuyScreen(
            onOpenUnit = { navigate(UnitDetailRoute(it)) },
            onOpenSell = { openTab(TopLevelDestination.Sell) },
            onOpenLogin = { navigate(AuthGraph) },
            onOpenAlertThanks = { navigate(ThanksRoute(kind = ThanksKind.ALERT.id)) }
        )
    }
    composable<AccountRoute> {
        AccountScreen(
            onOpenLogin = { navigate(AuthGraph) },
            onOpenSellRequests = { navigate(MySellRequestsRoute) },
            onOpenFavourites = { navigate(FavouritesRoute) },
            onOpenComparisons = { navigate(CompareRoute) },
            onOpenOffers = { navigate(OffersRoute()) },
            onOpenSell = { openTab(TopLevelDestination.Sell) },
            onOpenSellRequest = { navigate(SellRequestDetailRoute(it)) }
        )
    }
}

private fun NavGraphBuilder.details(
    navController: NavHostController,
    navigate: (Any) -> Unit,
    back: () -> Unit,
    openTab: (TopLevelDestination) -> Unit
) {
    composable<MenuRoute> { entry ->
        val currentItem = remember(entry) {
            navController.previousBackStackEntry?.destination?.toMenuItem()
        }
        // Every row leaves the drawer first, as on iOS, so Back from the opened screen skips it.
        val leaveMenu: (() -> Unit) -> Unit = { open ->
            navController.popBackStack()
            open()
        }
        MenuScreen(
            current = currentItem,
            onClose = back,
            onOpen = { item -> leaveMenu { navController.openMenuItem(item, openTab) } },
            onOpenLogin = { leaveMenu { navigate(AuthGraph) } }
        )
    }
    composable<StatementRequestRoute> {
        StatementRequestScreen(
            onBack = back,
            onOpenLogin = { navigate(AuthGraph) },
            onOpenThanks = { inquiryId ->
                navController.replaceWithThanks<StatementRequestRoute>(
                    ThanksRoute(kind = ThanksKind.STATEMENT.id, inquiryId = inquiryId.toString())
                )
            }
        )
    }
    composable<ContactRoute> {
        ContactScreen(
            onBack = back,
            onOpenAbout = { navigate(AboutRoute) },
            onOpenThanks = { inquiryId ->
                navController.replaceWithThanks<ContactRoute>(
                    ThanksRoute(kind = ThanksKind.CONTACT.id, inquiryId = inquiryId.toString())
                )
            },
            onOpenPrivacy = { navigate(PrivacyRoute) }
        )
    }
    composable<ProtectionRoute> {
        ProtectionScreen(
            onClose = back,
            onOpenTerms = { navigate(TermsRoute) },
            onOpenSell = { openTab(TopLevelDestination.Sell) },
            onOpenBuy = { openTab(TopLevelDestination.Buy) },
            onOpenSwap = { openTab(TopLevelDestination.Swap) },
            onOpenPromise = { tab -> navigate(PromiseRoute(tab = tab.name.lowercase())) }
        )
    }
    composable<PromiseRoute> {
        PromiseScreen(
            onClose = back,
            onOpenRules = { tab -> navigate(ProtectionRoute(tab = tab.name.lowercase())) }
        )
    }
    composable<VerifyUnitRoute> {
        VerifyUnitScreen(
            onClose = back,
            onOpenUnit = { navigate(UnitDetailRoute(it)) }
        )
    }
    composable<OffersRoute> {
        OffersScreen(
            onClose = back,
            onOpenUnit = { navigate(UnitDetailRoute(it)) },
            onOpenBuy = { openTab(TopLevelDestination.Buy) }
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
            onOpenVerify = { code -> navigate(VerifyUnitRoute(code)) },
            onOpenSell = { openTab(TopLevelDestination.Sell) },
            onOpenOffers = { navigate(OffersRoute()) },
            onOpenCompare = { navigate(CompareRoute) },
            onOpenBuyerRules = { navigate(ProtectionRoute(buyer = true)) },
            onOpenTerms = { navigate(TermsRoute) },
            onOpenPrivacy = { navigate(PrivacyRoute) },
            onOpenLogin = { navigate(AuthGraph) },
            onOpenThanks = { inquiryId, unitId, unitCode ->
                navigate(
                    ThanksRoute(
                        kind = ThanksKind.VIEWING.id,
                        inquiryId = inquiryId.toString(),
                        referenceCode = unitCode,
                        unitId = unitId
                    )
                )
            },
            offerPanel = { modifier ->
                UnitOfferPanel(
                    onOpenLogin = { navigate(AuthGraph) },
                    onOpenOffers = { offerId, received ->
                        navigate(OffersRoute(offerId?.toString(), received))
                    },
                    modifier = modifier
                )
            }
        )
    }
    composable<ThanksRoute> {
        ThanksScreen(
            onBack = back,
            onOpenBuy = { openTab(TopLevelDestination.Buy) },
            onOpenSell = { openTab(TopLevelDestination.Sell) },
            onOpenHome = { openTab(TopLevelDestination.Home) },
            onOpenSellRequest = { navigate(SellRequestDetailRoute(it)) },
            onOpenSwap = { openTab(TopLevelDestination.Swap) },
            onOpenUnit = { navigate(UnitDetailRoute(it)) }
        )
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
        NotificationsScreen(
            onClose = back,
            onOpenLogin = { navigate(AuthGraph) },
            onOpenOffers = { navigate(OffersRoute(it?.toString())) },
            onOpenSellRequest = { navigate(SellRequestDetailRoute(it)) }
        )
    }
    composable<TermsRoute> {
        TermsScreen(
            onBack = back,
            onOpenRules = { navigate(ProtectionRoute) }
        )
    }
    composable<PrivacyRoute> { PrivacyScreen(onBack = back) }
    composable<CompareRoute> {
        CompareScreen(
            onClose = back,
            onOpenUnit = { navigate(UnitDetailRoute(it)) },
            onOpenBuy = { openTab(TopLevelDestination.Buy) }
        )
    }
    composable<FaqRoute> { FaqScreen(onClose = back) }
    composable<AboutRoute> {
        AboutScreen(
            onClose = back,
            onOpenSell = { openTab(TopLevelDestination.Sell) },
            onOpenBuy = { openTab(TopLevelDestination.Buy) },
            onOpenSwap = { openTab(TopLevelDestination.Swap) },
            onOpenRules = { navigate(ProtectionRoute(tab = "buy")) }
        )
    }
    composable<MySellRequestsRoute> {
        PlaceholderScreen(R.string.screen_my_sell_requests, navigate, onBack = back)
    }
    composable<SellRequestDetailRoute> { SellRequestScreen(onClose = back) }
}

private fun NavGraphBuilder.authGraph(
    navController: NavHostController,
    navigate: (Any) -> Unit,
    back: () -> Unit,
    onSignedIn: () -> Unit
) {
    // Closing or finishing sign-in leaves the whole flow at once, back to the screen that opened it.
    val leaveAuth: () -> Unit = { navController.popBackStack<AuthGraph>(inclusive = true) }
    val finishAuth: () -> Unit = {
        leaveAuth()
        onSignedIn()
    }
    navigation<AuthGraph>(startDestination = LoginRoute) {
        composable<LoginRoute> {
            LoginScreen(
                onLoggedIn = finishAuth,
                onClose = leaveAuth,
                onOpenForgotPassword = { navigate(ResetPasswordRoute) },
                onOpenRegister = { navigate(RegisterRoute) }
            )
        }
        // Register is only opened from Login, so "Log in" just goes back to it.
        composable<RegisterRoute> {
            RegisterScreen(onRegistered = finishAuth, onOpenLogin = back, onClose = leaveAuth)
        }
        composable<VerifyOtpRoute> {
            PlaceholderScreen(R.string.screen_verify_otp, navigate, onBack = back)
        }
        composable<ResetPasswordRoute> {
            PlaceholderScreen(R.string.screen_reset_password, navigate, onBack = back)
        }
    }
}

/** Opens the confirmation in place of the form [T] that was sent, so Back skips the finished form. */
private inline fun <reified T : Any> NavHostController.replaceWithThanks(route: ThanksRoute) {
    navigate(route) { popUpTo<T> { inclusive = true } }
}

/** Maps the previous screen to its drawer row so it is highlighted on open. */
private fun NavDestination.toMenuItem(): MenuItem? {
    val r = route ?: return null
    return when {
        r.contains("HomeRoute") -> MenuItem.Home
        r.contains("SellRoute") -> MenuItem.ListUnit
        r.contains("SwapRoute") -> MenuItem.Swap
        r.contains("BuyRoute") -> MenuItem.Buy
        r.contains("ProtectionRoute") -> MenuItem.Protection
        r.contains("ContactRoute") -> MenuItem.Contact
        r.contains("FavouritesRoute") -> MenuItem.Saved
        r.contains("AccountRoute") || r.contains("MySellRequestsRoute") -> MenuItem.MyAccount
        r.contains("AboutRoute") -> MenuItem.About
        else -> null
    }
}

private fun NavHostController.openMenuItem(item: MenuItem, openTab: (TopLevelDestination) -> Unit) {
    when (item) {
        MenuItem.Home -> openTab(TopLevelDestination.Home)
        MenuItem.ListUnit -> openTab(TopLevelDestination.Sell)
        MenuItem.Swap -> openTab(TopLevelDestination.Swap)
        MenuItem.Buy -> openTab(TopLevelDestination.Buy)
        MenuItem.Protection -> navigate(ProtectionRoute(tab = "buy"))
        MenuItem.Contact -> navigate(ContactRoute)
        MenuItem.Saved -> navigate(FavouritesRoute)
        MenuItem.MyAccount -> openTab(TopLevelDestination.Account)
        MenuItem.About -> navigate(AboutRoute)
    }
}
