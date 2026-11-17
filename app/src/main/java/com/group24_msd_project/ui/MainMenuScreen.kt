package com.group24_msd_project.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.group24_msd_project.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainMenuScreen(onGoToLogin: () -> Unit) {
    val tabNavController = rememberNavController()

    val backStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val pageTitle = when (currentRoute) {
        TabRoutes.MAP -> stringResource(R.string.title_map)
        TabRoutes.GAMES -> stringResource(R.string.title_games)
        TabRoutes.BOOKINGS -> stringResource(R.string.title_bookings)
        TabRoutes.FRIENDS -> stringResource(R.string.title_friends)
        TabRoutes.SETTINGS -> stringResource(R.string.title_settings)
        else -> ""
    }
    Scaffold(
        topBar =
            {
            CenterAlignedTopAppBar(
                title = { Text(pageTitle) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                navigationIcon = { Text("Booker", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(start = 16.dp)) },
                actions = {
                    IconButton(
                        onClick = { tabNavController.navigate(TabRoutes.SETTINGS) {
                        popUpTo(tabNavController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                        } }) { Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        bottomBar =
            {
            NavigationBar()
            {
                //Map navigation bar item
                NavigationBarItem(
                    selected = currentRoute == TabRoutes.MAP,
                    onClick = {
                        tabNavController.navigate(TabRoutes.MAP) {
                            popUpTo(tabNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Default.Map, contentDescription = "Map")},
                    label = { Text("Map", textAlign = TextAlign.Center)})
                //Open games navigation bar item
                NavigationBarItem(selected = currentRoute == TabRoutes.GAMES,
                    onClick = {
                        tabNavController.navigate(TabRoutes.GAMES) {
                            popUpTo(tabNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Default.SportsTennis, contentDescription = "Open Games")},
                    label = { Text("Open Games", textAlign = TextAlign.Center)})
                //Bookings navigation bar item
                NavigationBarItem(selected = currentRoute == TabRoutes.BOOKINGS,
                    onClick = {
                        tabNavController.navigate(TabRoutes.BOOKINGS) {
                            popUpTo(tabNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Default.DateRange, contentDescription = "My Bookings")},
                    label = { Text("My Bookings", textAlign = TextAlign.Center)})
                //Friends navigation bar item
                NavigationBarItem(selected = currentRoute == TabRoutes.FRIENDS,
                    onClick = {
                        tabNavController.navigate(TabRoutes.FRIENDS) {
                            popUpTo(tabNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Default.People, contentDescription = "Friends")},
                    label = { Text("Friends", textAlign = TextAlign.Center)})
            }
        }
    )
    { innerPadding ->
        NavHost(
            navController = tabNavController,
            startDestination = TabRoutes.MAP,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(TabRoutes.MAP) { MapScreen(onVenueClick = { }) }
            composable(TabRoutes.GAMES) { OpenGamesScreen() }
            composable(TabRoutes.BOOKINGS) { MyBookingsScreen() }
            composable(TabRoutes.FRIENDS) { FriendsScreen() }
            composable(TabRoutes.SETTINGS) { SettingsScreen(onGoToLogin) }
        }
    }
}

object TabRoutes {
    const val MAP = "tab_map"
    const val GAMES = "tab_games"
    const val BOOKINGS = "tab_bookings"
    const val FRIENDS = "tab_friends"
    const val SETTINGS = "settings"
}