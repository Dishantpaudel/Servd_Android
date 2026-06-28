package com.example.servd.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.servd.ui.theme.ServdCard
import com.example.servd.ui.theme.ServdDark
import com.example.servd.ui.theme.ServdGold
import com.example.servd.ui.theme.ServdGoldBorder
import com.example.servd.ui.theme.ServdTextDim

private data class NavTab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    NavTab("home", "Home", Icons.Filled.Home),
    NavTab("rankings", "Rankings", Icons.Filled.Star),
    NavTab("search", "Search", Icons.Filled.Search),
    NavTab("profile", "Profile", Icons.Filled.Person)
)

@Composable
fun MainShell(
    onNavigateToStaff: (String) -> Unit,
    onSignOut: () -> Unit = {}
) {
    val innerNav = rememberNavController()
    val backStackEntry by innerNav.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        containerColor = ServdDark,
        bottomBar = {
            NavigationBar(containerColor = ServdCard) {
                tabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            innerNav.navigate(tab.route) {
                                popUpTo(innerNav.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = if (selected) ServdGold else ServdTextDim
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                color = if (selected) ServdGold else ServdTextDim,
                                fontSize = 11.sp
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = ServdGoldBorder,
                            selectedIconColor = ServdGold,
                            unselectedIconColor = ServdTextDim
                        )
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = innerNav,
            startDestination = "home",
            modifier = Modifier.padding(padding)
        ) {
            composable("home") {
                // Landing is now the Home tab — navbar stays visible. Its CTA jumps to Rankings.
                LandingScreen(onEnter = {
                    innerNav.navigate("rankings") {
                        popUpTo(innerNav.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                })
            }
            composable("rankings") {
                RankingsScreen(onNavigateToStaff = onNavigateToStaff)
            }
            composable("search") {
                SearchScreen(onNavigateToStaff = onNavigateToStaff)
            }
            composable("profile") {
                ProfileScreen(onSignOut = onSignOut)
            }
        }
    }
}
