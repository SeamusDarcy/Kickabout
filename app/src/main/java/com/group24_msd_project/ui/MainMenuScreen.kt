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
import com.group24_msd_project.components.AskNotificationPermission
import com.group24_msd_project.navigation.navigateToTab

@Composable
fun MainMenuScreen(onGoToLogin: () -> Unit) {
    // MainMenuScreen only shows once someone is signed in, so the notification question comes after sign in, not on the login screen
    AskNotificationPermission()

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
                    // the Quick Book button hands back the suggestion and we open the venue screen with it already picked
                    onQuickBookClick = { suggestion ->
                        tabNavController.navigate(
                            TabRoutes.quickBook(suggestion.venueId, suggestion.date, suggestion.slotHour, suggestion.sport)
                        )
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
            // date hour and sport are the optional Quick Book extras after the ?, each navArgument gives its type
            // and the default it takes when the route leaves it out, so a normal venueDetail(venueId) gets "" -1 ""
            // and the screen knows it wasnt opened from Quick Book. Same idea as focusSearch on View all above
            composable(
                TabRoutes.VENUE_DETAIL,
                arguments = listOf(
                    navArgument("date") {
                        type = NavType.StringType
                        defaultValue = "" // empty means no date picked, the screen falls back to today like before
                    },
                    navArgument("hour") {
                        type = NavType.IntType
                        defaultValue = -1 // -1 because 0 is a real hour (midnight), so it cant be the "nothing" value
                    },
                    navArgument("sport") {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                )
            ) { entry ->
                // arguments is a Bundle (like a Map of the route values), ?. because it could be null and
                // ?: gives the same default as the navArgument if it is
                VenueDetailScreen(
                    venueId = entry.arguments?.getString("venueId") ?: "",
                    onBackToMap = { tabNavController.popBackStack() },
                    quickDate = entry.arguments?.getString("date") ?: "",
                    quickHour = entry.arguments?.getInt("hour") ?: -1,
                    quickSport = entry.arguments?.getString("sport") ?: ""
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
    // everything after the ? is optional, only Quick Book fills them in. venueId is in the path so its always needed
    // like @PathVariable vs @RequestParam(required = false) in springboot
    const val VENUE_DETAIL = "venue_detail/{venueId}?date={date}&hour={hour}&sport={sport}"
    // View all, opened from the map. ?focusSearch= is an optional extra, true when it was opened from the map's search bar
    const val VENUE_LIST = "venue_list?focusSearch={focusSearch}"

    // Builds the real route, e.g. "venue_list?focusSearch=true"
    fun venueList(focusSearch: Boolean) = "venue_list?focusSearch=$focusSearch"

    // Builds the real route for one venue, e.g. "venue_detail/abc123"
    // still works with the new VENUE_DETAIL because the ? extras can be left out and take their defaults
    fun venueDetail(venueId: String) = "venue_detail/$venueId"

    // Builds the route the Quick Book button opens, e.g. "venue_detail/abc123?date=2026-12-03&hour=19&sport=Football"
    // the values go straight in with string templates, fine because dates ids and our sport names never have
    // spaces & or ? in them (same no commas rule as Converters.kt, see the seeder)
    fun quickBook(venueId: String, date: String, hour: Int, sport: String) =
        "venue_detail/$venueId?date=$date&hour=$hour&sport=$sport"
}
