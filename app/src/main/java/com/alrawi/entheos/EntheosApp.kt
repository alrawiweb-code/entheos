package com.alrawi.entheos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.alrawi.entheos.data.StudyProgressManager
import com.alrawi.entheos.data.ThemeManager
import com.alrawi.entheos.navigation.EntheosNavHost
import com.alrawi.entheos.navigation.Routes
import com.alrawi.entheos.ui.components.EntheosTabBar
import com.alrawi.entheos.ui.components.TabItem
import com.alrawi.entheos.ui.theme.WarmMarble

private val tabs = listOf(
    TabItem("Meditate", Routes.MEDITATE),
    TabItem("Study", Routes.STUDY),
    TabItem("Lineage", Routes.LINEAGE),
    TabItem("Journal", Routes.JOURNAL),
    TabItem("You", Routes.YOU),
)

private val tabRoutes = tabs.map { it.route }.toSet()

@Composable
fun EntheosApp(
    studyProgressManager: StudyProgressManager,
    themeManager: ThemeManager,
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Routes.MEDITATE

    // Hide tab bar on session screen
    val showTabBar = currentRoute in tabRoutes

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmMarble)
            .systemBarsPadding(),
    ) {
        // Content area
        Box(modifier = Modifier.weight(1f)) {
            EntheosNavHost(
                navController = navController,
                studyProgressManager = studyProgressManager,
                themeManager = themeManager,
            )
        }

        // Tab bar at bottom
        if (showTabBar) {
            EntheosTabBar(
                tabs = tabs,
                selectedRoute = currentRoute,
                onTabSelected = { route ->
                    if (route != currentRoute) {
                        navController.navigate(route) {
                            popUpTo(Routes.MEDITATE) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
            )
        }
    }
}
