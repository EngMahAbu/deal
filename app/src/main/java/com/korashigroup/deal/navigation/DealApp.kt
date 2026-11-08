package com.korashigroup.deal.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.feature.profile.ui.userInitial

/**
 * Root of the UI. On the five tab screens it adds the app header, the bottom bar and the floating support buttons
 * (iOS layout, 2026-10-27); pushed screens get the whole screen and draw their own top bar.
 */
@Composable
fun DealApp(
    navController: NavHostController = rememberNavController(),
    sessionViewModel: AppSessionViewModel = hiltViewModel()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val user by sessionViewModel.user.collectAsStateWithLifecycle()
    val badgeCount by sessionViewModel.badgeCount.collectAsStateWithLifecycle()
    val compareCount by sessionViewModel.compareCount.collectAsStateWithLifecycle()
    LifecycleResumeEffect(sessionViewModel) {
        sessionViewModel.onForegroundChanged(true)
        onPauseOrDispose { sessionViewModel.onForegroundChanged(false) }
    }
    // Unit detail keeps the tab chrome, as on iOS, with the last tab shown still selected. A unit is only
    // reached from a tab (or another unit), so the last tab is the one it was opened from.
    var lastTab by rememberSaveable { mutableStateOf(TopLevelDestination.Home) }
    val destination = backStackEntry?.destination
    val tab = destination?.topLevelDestination()
    LaunchedEffect(tab) { tab?.let { lastTab = it } }
    val currentTab = tab ?: lastTab.takeIf { destination?.hasRoute(UnitDetailRoute::class) == true }

    Scaffold(
        containerColor = DealTheme.colors.paper,
        // The header handles the status bar itself; pushed screens' top bars do the same.
        contentWindowInsets = WindowInsets.navigationBars,
        topBar = {
            if (currentTab != null) {
                DealHeader(
                    userInitial = user?.let(::userInitial),
                    badgeCount = if (user != null) badgeCount else 0,
                    onNotificationsClick = { navController.navigate(NotificationsRoute) },
                    onAccountClick = { navController.navigateToTab(TopLevelDestination.Account) },
                    onSignInClick = { navController.navigate(AuthGraph) },
                    onMenuClick = { navController.navigate(MenuRoute) }
                )
            }
        },
        bottomBar = {
            if (currentTab != null) {
                DealBottomBar(selected = currentTab, onSelect = navController::navigateToTab)
            }
        }
    ) { padding ->
        Box(
            Modifier
                .padding(padding)
                // Under the header the status bar is already taken, so tab screens' own top bars skip it.
                .consumeWindowInsets(padding)
        ) {
            DealNavHost(navController)
            if (currentTab != null) {
                SupportButtons(Modifier.align(Alignment.BottomCenter))
            }
            val isCompareRoute = destination?.hasRoute(CompareRoute::class) == true
            if (compareCount > 0 && !isCompareRoute) {
                FloatingComparePill(
                    count = compareCount,
                    onClick = { navController.navigate(CompareRoute) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = DealSpacing.lg)
                )
            }
        }
    }
}

internal fun NavDestination.topLevelDestination(): TopLevelDestination? =
    TopLevelDestination.entries.firstOrNull { tab -> hierarchy.any { it.hasRoute(tab.routeClass) } }

/** Switches tabs keeping one back stack per tab: state is saved on leave and restored on return. */
internal fun NavHostController.navigateToTab(tab: TopLevelDestination) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
