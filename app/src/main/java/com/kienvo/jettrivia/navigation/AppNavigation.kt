package com.kienvo.jettrivia.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.kienvo.jettrivia.screens.TriviaHome
import com.kienvo.jettrivia.screens.auth.AuthScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            AuthScreen(
                isLogin = true,
                onNavigate = { navController.navigate("register") },
                onAuthSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("register") {
            AuthScreen(
                isLogin = false,
                onNavigate = { navController.popBackStack() },
                onAuthSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("home") {
            TriviaHome(
                onQuit = {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true } // Clear entire back stack and go to login
                    }
                }
            )
        }
    }
}
