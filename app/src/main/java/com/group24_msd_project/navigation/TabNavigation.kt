package com.group24_msd_project.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination

// Switches to a tab the way the bottom bar should. Each tab keeps its own state
// (like where the map was scrolled to) and tapping the same tab twice doesn't stack copies of it
fun NavController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
