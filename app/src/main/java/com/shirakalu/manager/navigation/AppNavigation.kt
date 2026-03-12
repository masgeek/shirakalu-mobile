package com.shirakalu.manager.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.shirakalu.manager.data.store.AuthDataStore
import com.shirakalu.manager.ui.auth.LoginScreen
import com.shirakalu.manager.ui.main.MainScreen

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Main  : Screen("main")
}

@Composable
fun AppNavigation(
    navController: NavHostController,
    authDataStore: AuthDataStore,
) {
    val token by authDataStore.token.collectAsState(initial = null)
    val startDestination = if (token != null) Screen.Main.route else Screen.Login.route

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
            )
        }
        composable(Screen.Main.route) {
            MainScreen(
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Main.route) { inclusive = true }
                    }
                },
            )
        }
    }
}
