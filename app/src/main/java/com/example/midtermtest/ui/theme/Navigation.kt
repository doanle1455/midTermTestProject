package com.example.midtermtest.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavigation(startDestination: String = "login") {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable("login") {
            LoginScreen(navController)
        }
        composable("signup") {
            SignUpScreen(navController)
        }
        composable("home_user") {
            HomeBaseScreen(navController = navController, isAdmin = false)
        }
        composable("home_admin") {
            HomeBaseScreen(navController = navController, isAdmin = true)
        }
        composable("manage") { ManageScreen(navController) }
        composable("shopping") { ShoppingScreen(navController = navController)}
    }
}
