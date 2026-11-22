package com.group24_msd_project.data

import com.group24_msd_project.viewmodel.MAX_DISTANCE_KM
import kotlinx.coroutines.flow.MutableStateFlow

// Holds the map filters for the whole app, same idea as LocationRepository holding the position
// PitchBookingApp makes one copy so the Map and the View all list share the same ticks and distance
// without this each screen gets its own VenueListViewModel and its own filters, so the list would ignore what you picked on the map
// no rules in here, VenueListViewModel still does the toggling and clamping, this just keeps the values
class MapFilters {

    // Sports the user has ticked. null = untouched, which means every sport is ticked
    // Set so theres no duplicates
    val selectedSports = MutableStateFlow<Set<String>?>(null)

    // null means no indoor filter, true is indoor only, false is outdoor only
    val indoor = MutableStateFlow<Boolean?>(null)

    // How far away venues can be in km, starts at MAX_DISTANCE_KM which means no limit
    // MAX_DISTANCE_KM stays in VenueListViewModel.kt because jonahs MapScreen already imports it from there
    val maxDistanceKm = MutableStateFlow(MAX_DISTANCE_KM)

    // What's typed in the search bar, shared so the map and the View all list search the same thing
    val searchText = MutableStateFlow("")
}
