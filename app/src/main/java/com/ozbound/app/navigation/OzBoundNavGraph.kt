package com.ozbound.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ozbound.app.ui.screens.ClippyScreen
import com.ozbound.app.ui.screens.CompanyResearchScreen
import com.ozbound.app.ui.screens.DashboardScreen
import com.ozbound.app.ui.screens.InterviewPrepScreen
import com.ozbound.app.ui.screens.NewJobScreen
import com.ozbound.app.ui.screens.ReferralFinderScreen
import com.ozbound.app.ui.screens.SettlingInScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OzBoundNavGraph(sharedUrl: String?) {
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val startDestination = if (sharedUrl.isNullOrBlank()) {
        OzBoundDestination.Dashboard.route
    } else {
        OzBoundDestination.NewJob.createRoute(sharedUrl)
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("OzBound") }) },
        bottomBar = {
            NavigationBar {
                val items = listOf(
                    BottomNavItem("Dashboard", OzBoundDestination.Dashboard.route, Icons.Default.Dashboard),
                    BottomNavItem("Network", OzBoundDestination.ReferralFinder.route, Icons.Default.Groups),
                    BottomNavItem("AI", OzBoundDestination.Clippy.route, Icons.Default.AutoAwesome),
                    BottomNavItem("Vault", OzBoundDestination.CompanyResearch.route, Icons.Default.AccountTree)
                )
                items.forEach { item ->
                    NavigationBarItem(
                        selected = currentRoute == item.route,
                        onClick = { navController.navigate(item.route) },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            composable(OzBoundDestination.Dashboard.route) {
                DashboardScreen(
                    contentPadding = padding,
                    onCreateJobClick = { navController.navigate(OzBoundDestination.NewJob.createRoute(null)) },
                    onAddStarClick = { navController.navigate(OzBoundDestination.InterviewPrep.route) },
                    onNewNoteClick = { navController.navigate(OzBoundDestination.CompanyResearch.route) },
                    onSettlingInClick = { navController.navigate(OzBoundDestination.SettlingIn.route) }
                )
            }
            composable(
                route = OzBoundDestination.NewJob.route,
                arguments = listOf(
                    navArgument("url") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = ""
                    }
                )
            ) { backStackEntry ->
                NewJobScreen(
                    contentPadding = padding,
                    sharedUrl = backStackEntry.arguments?.getString("url").orEmpty(),
                    onBack = { navController.popBackStack() }
                )
            }
            composable(OzBoundDestination.ReferralFinder.route) {
                ReferralFinderScreen(contentPadding = padding)
            }
            composable(OzBoundDestination.Clippy.route) {
                ClippyScreen(contentPadding = padding)
            }
            composable(OzBoundDestination.InterviewPrep.route) {
                InterviewPrepScreen(contentPadding = padding)
            }
            composable(OzBoundDestination.CompanyResearch.route) {
                CompanyResearchScreen(contentPadding = padding)
            }
            composable(OzBoundDestination.SettlingIn.route) {
                SettlingInScreen(contentPadding = padding)
            }
        }
    }
}

private data class BottomNavItem(
    val label: String,
    val route: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)
