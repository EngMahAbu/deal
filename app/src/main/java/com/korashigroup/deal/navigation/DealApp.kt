package com.korashigroup.deal.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.korashigroup.deal.core.designsystem.theme.DealTheme

/** Root of the UI: the nav host, with the bottom bar shown only on the five tab screens. */
@Composable
fun DealApp(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentTab = backStackEntry?.destination?.topLevelDestination()

    Scaffold(
        containerColor = DealTheme.colors.paper,
        // Screens draw their own top bars, which handle the status bar; only the bottom inset is left here.
        contentWindowInsets = WindowInsets.navigationBars,
        bottomBar = {
            if (currentTab != null) {
                DealBottomBar(selected = currentTab, onSelect = navController::navigateToTab)
            }
        }
    ) { padding ->
        DealNavHost(navController, Modifier.padding(padding))
    }
}

private fun NavDestination.topLevelDestination(): TopLevelDestination? =
    TopLevelDestination.entries.firstOrNull { tab -> hierarchy.any { it.hasRoute(tab.routeClass) } }

/** Switches tabs keeping one back stack per tab: state is saved on leave and restored on return. */
private fun NavHostController.navigateToTab(tab: TopLevelDestination) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
