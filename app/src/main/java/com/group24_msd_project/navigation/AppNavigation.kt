package com.group24_msd_project.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.group24_msd_project.ui.LoginScreen
import com.group24_msd_project.ui.MainMenuScreen
import com.group24_msd_project.ui.RegisterScreen
import com.group24_msd_project.viewmodel.AuthViewModel

@Composable
fun AppNavigation(authViewModel: AuthViewModel = viewModel()) {
    //Create a navigation screen that controls what the user sees
    val navController = rememberNavController()
    // Firebase keeps the user signed in between launches, so skip login if someone already is
    // remember so it is only worked out once on launch and not every redraw
    val startRoute = remember { if (authViewModel.currentUserId() != null) Routes.MENU else Routes.LOGIN }

    NavHost(
        navController = navController,
        startDestination = startRoute
    ) {
        composable(Routes.REGISTER) {
            RegisterScreen(
                onGoToLogin = { navController.navigate(Routes.LOGIN) },
                // popUpTo removes login and register from the back stack so back doesnt reopen them
                onGoToMenu = { navController.navigate(Routes.MENU) {
                    popUpTo(Routes.LOGIN) { inclusive = true }
                } }
            )
        }
        composable(Routes.LOGIN) {
            LoginScreen(
                onGoToRegister = { navController.navigate(Routes.REGISTER)},
                onGoToMenu = { navController.navigate(Routes.MENU) {
                    popUpTo(Routes.LOGIN) { inclusive = true }
                } }
            )
        }
        composable(Routes.MENU) {
            MainMenuScreen (
                // pops menu, login is no longer on the stack once signed in
                onGoToLogin = { navController.navigate(Routes.LOGIN) {
                    popUpTo(Routes.MENU) { inclusive = true }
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
