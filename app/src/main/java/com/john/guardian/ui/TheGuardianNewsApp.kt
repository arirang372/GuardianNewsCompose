package com.john.guardian.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.john.guardian.ui.components.GuardianBottomNavigation
import com.john.guardian.ui.navigation.NewsTab
import com.john.guardian.ui.navigation.TheGuardianNewsNavHost
import com.john.guardian.ui.theme.NightMode

@Composable
fun TheGuardianNewsApp(
    nightMode: NightMode,
    onNightModeSelected: (NightMode) -> Unit,
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentTab = NewsTab.values().firstOrNull { tab ->
        backStackEntry?.destination?.hierarchy?.any { it.route == tab.route } == true
    } ?: NewsTab.Home

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Box(modifier = Modifier.weight(1f)) {
            TheGuardianNewsNavHost(
                navController = navController,
                nightMode = nightMode,
                onNightModeSelected = onNightModeSelected
            )
        }
        GuardianBottomNavigation(
            currentTab = currentTab,
            onTabSelected = { tab ->
                if (tab == currentTab) {
                    navController.popBackStack(tab.dashboardRoute, inclusive = false)
                } else {
                    navController.navigate(tab.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            }
        )
    }
}
