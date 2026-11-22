package com.group24_msd_project.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.group24_msd_project.R
import com.group24_msd_project.components.AppBottomBar
import com.group24_msd_project.components.AppIconButton
import com.group24_msd_project.components.AppNavBarItem
import com.group24_msd_project.components.AppTopBar
import com.group24_msd_project.navigation.navigateToTab

@Composable
fun MainMenuScreen(onGoToLogin: () -> Unit) {
    // Displays the main app with the top bar, bottom tabs, and whichever tab is open in between
    val tabNavController = rememberNavController()

    val backStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val pageTitle = when (currentRoute) {
        TabRoutes.MAP -> stringResource(R.string.title_map)
        TabRoutes.GAMES -> stringResource(R.string.title_games)
        TabRoutes.BOOKINGS -> stringResource(R.string.title_bookings)
        TabRoutes.FRIENDS -> stringResource(R.string.title_friends)
        TabRoutes.SETTINGS -> stringResource(R.string.title_settings)
        TabRoutes.VENUE_DETAIL -> stringResource(R.string.title_venue)
        TabRoutes.VENUE_LIST -> stringResource(R.string.title_venue_list)
        else -> ""
    }
    Scaffold(
        topBar = {
            AppTopBar(pageTitle, actions = {
                //Settings button in the top right
                AppIconButton(Icons.Default.Settings, stringResource(R.string.title_settings)) {
                    tabNavController.navigateToTab(TabRoutes.SETTINGS)
                }
            })
        },
        bottomBar = {
            AppBottomBar {
                //Map tab, also lit up while looking at a venue or the View all list opened from the map
                AppNavBarItem(stringResource(R.string.title_map), Icons.Default.Map,
                    currentRoute == TabRoutes.MAP || currentRoute == TabRoutes.VENUE_DETAIL || currentRoute == TabRoutes.VENUE_LIST) { tabNavController.navigateToTab(TabRoutes.MAP) }
                //Open games tab
                AppNavBarItem(stringResource(R.string.title_games), Icons.Default.SportsTennis,
                    currentRoute == TabRoutes.GAMES) { tabNavController.navigateToTab(TabRoutes.GAMES) }
                //Bookings tab
                AppNavBarItem(stringResource(R.string.title_bookings), Icons.Default.DateRange,
                    currentRoute == TabRoutes.BOOKINGS) { tabNavController.navigateToTab(TabRoutes.BOOKINGS) }
                //Friends tab
                AppNavBarItem(stringResource(R.string.title_friends), Icons.Default.People,
                    currentRoute == TabRoutes.FRIENDS) { tabNavController.navigateToTab(TabRoutes.FRIENDS) }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = tabNavController,
            startDestination = TabRoutes.MAP,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(TabRoutes.MAP) {
                MapScreen(
                    onVenueClick = { venueId ->
                        tabNavController.navigate(TabRoutes.venueDetail(venueId))
                    },
                    onViewAllClick = { tabNavController.navigate(TabRoutes.venueList(focusSearch = false)) },
                    // the map's search bar opens View all with the cursor already in its search box
                    onSearchClick = { tabNavController.navigate(TabRoutes.venueList(focusSearch = true)) }
                )
            }
            // View all, the same venues as the map as a list. A row opens the same venue screen
            // navArgument says what focusSearch is, a true / false that's false if the route leaves it out
            composable(
                TabRoutes.VENUE_LIST,
                arguments = listOf(navArgument("focusSearch") {
                    type = NavType.BoolType
                    defaultValue = false
                })
            ) { entry ->
                VenueListScreen(
                    focusSearch = entry.arguments?.getBoolean("focusSearch") ?: false,
                    onVenueClick = { venueId ->
                        tabNavController.navigate(TabRoutes.venueDetail(venueId))
                    },
                    // the list is only opened from the map, so going back one step lands on the map, same as the venue screen
                    onBackToMap = { tabNavController.popBackStack() }
                )
            }
            // Reads the venueId back out of the route and hands it to the screen
            composable(TabRoutes.VENUE_DETAIL) { entry ->
                VenueDetailScreen(
                    venueId = entry.arguments?.getString("venueId") ?: "",
                    onBackToMap = { tabNavController.popBackStack() }
                )
            }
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
    // {venueId} is a placeholder that gets swapped for a real id when we navigate
    const val VENUE_DETAIL = "venue_detail/{venueId}"
    // View all, opened from the map. ?focusSearch= is an optional extra, true when it was opened from the map's search bar
    const val VENUE_LIST = "venue_list?focusSearch={focusSearch}"

    // Builds the real route, e.g. "venue_list?focusSearch=true"
    fun venueList(focusSearch: Boolean) = "venue_list?focusSearch=$focusSearch"

    // Builds the real route for one venue, e.g. "venue_detail/abc123"
    fun venueDetail(venueId: String) = "venue_detail/$venueId"
}
