package com.group24_msd_project.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.group24_msd_project.ui.LoginScreen
import com.group24_msd_project.ui.RegisterScreen

@Composable
fun AppNavigation() {
    //Create a navigation screen that controls what the user sees
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN
    ) {
        composable(Routes.REGISTER) {
            RegisterScreen(
                onGoToLogin = { navController.navigate(Routes.LOGIN) }
            )
        }
        composable(Routes.LOGIN) {
            LoginScreen(
                onGoToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }
    }
}

// Stores the name of each screen
object Routes {
    const val REGISTER = "register"
    const val LOGIN = "login"
}