package com.example.servd.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.servd.ui.auth.AuthScreen
import com.example.servd.ui.screens.MainShell
import com.example.servd.ui.screens.StaffDetailScreen
import com.google.firebase.auth.FirebaseAuth

object Routes {
    const val AUTH = "auth"
    const val MAIN = "main"
    const val STAFF = "staff"
}

@Composable
fun ServdNavGraph() {
    val navController = rememberNavController()

    // Skip the auth gate when a Firebase session already exists.
    val start = if (FirebaseAuth.getInstance().currentUser != null) Routes.MAIN else Routes.AUTH

    NavHost(navController = navController, startDestination = start) {

        composable(Routes.AUTH) {
            AuthScreen(onAuthenticated = {
                navController.navigate(Routes.MAIN) {
                    popUpTo(Routes.AUTH) { inclusive = true }
                }
            })
        }

        composable(Routes.MAIN) {
            MainShell(
                onNavigateToStaff = { username -> navController.navigate("${Routes.STAFF}/$username") },
                onSignOut = {
                    navController.navigate(Routes.AUTH) {
                        // Clear the whole back stack — signed-out users start fresh at the gate.
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "${Routes.STAFF}/{username}",
            arguments = listOf(navArgument("username") { type = NavType.StringType })
        ) {
            StaffDetailScreen(onBack = { navController.popBackStack() })
        }
    }
}
