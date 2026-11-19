package com.group24_msd_project.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.group24_msd_project.ui.LoginScreen
import com.group24_msd_project.ui.MainMenuScreen
import com.group24_msd_project.ui.RegisterScreen

@Composable
fun AppNavigation() {
    //Create a navigation screen that controls what the user sees
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        // ToDo : authViewModel.currentUserId() to pick start, null means login anything else straight to menu, Firebase set up to keep user logged in so dont need to see login again
        startDestination = Routes.LOGIN
    ) {
        composable(Routes.REGISTER) {
            RegisterScreen(
                onGoToLogin = { navController.navigate(Routes.LOGIN) },
                onGoToMenu = { navController.navigate(Routes.MENU)}
            )
        }
        composable(Routes.LOGIN) {
            LoginScreen(
                onGoToRegister = { navController.navigate(Routes.REGISTER)},
                onGoToMenu = { navController.navigate(Routes.MENU)}
            )
        }
        composable(Routes.MENU) {
            MainMenuScreen (
                onGoToLogin = { navController.navigate(Routes.LOGIN) {
                    popUpTo(Routes.LOGIN) { inclusive = true }
                } }
            )
        }
    }
}

// Stores the name of each screen
object Routes {
    const val REGISTER = "register"
    const val LOGIN = "login"
    const val MENU = "menu"
}