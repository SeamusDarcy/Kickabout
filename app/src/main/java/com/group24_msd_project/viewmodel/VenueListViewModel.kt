package com.group24_msd_project.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.group24_msd_project.PitchBookingApp
import com.group24_msd_project.data.Venue
import com.group24_msd_project.data.VenueWithDistance
import com.group24_msd_project.util.VenueRanking
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

// Data for the map and venue list screens.
// class extends androidViewModel
class VenueListViewModel(application: Application) : AndroidViewModel(application) {
    // as is just kotlin syntax for cast
    private val venueRepository = (application as PitchBookingApp).venueRepository

    // All venues, ordered by name. Filters and ranking come later.
    // null means Room has not answered yet, so the screen shows loading.
    // An empty list means Room answered and there are no venues, so the screen shows the empty state.
    val venues: StateFlow<List<Venue>?> = venueRepository.getAllVenues()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // this will hold all the methods for inputs the ranking logic needs, will add once jonah finishes gps build
    // below are suggestions for what methods and vars i think would work best

    // use a state flow for Lat and Long that can be watched and always has one value, Double for now and can be null where null is start
    private val userLatitude = MutableStateFlow<Double?>(null)
    private val userLongitude = MutableStateFlow<Double?>(null)

    private val sportFilter = MutableStateFlow<String?>(null)
    private val indoorFilter = MutableStateFlow<Boolean?>(null)

    // these are just proposed method will change based on how you write the gps so ignore for now
    fun setUserLocation(latitude: Double, longitude: Double) {
        userLatitude.value = latitude
        userLongitude.value = longitude
    }

    // method for storing the selected sports where null just means any sport
    fun setSportFilter(sport: String?) {
        sportFilter.value = sport
    }

    // method for when the indoor toggle is pressed, using null to act as a rest
    fun setIndoorFilter(indoor: Boolean?) {
        indoorFilter.value = indoor
    }



    // rankedVenues is a stateFlow of venues with dist combined, use combine to take the info from the 5 flows and it waits until it has all of them
    val rankedVenues: StateFlow<List<VenueWithDistance>?> = combine(
        venueRepository.getAllVenues(),
        userLatitude,
        userLongitude,
        sportFilter,
        indoorFilter
    ) {
    // the lambda method for making the combined flow, lambda used here since combine only waits you can add an operation so just add it in here as lambda
        allVenues, latitude, longitude, sport, indoor ->
        if (latitude == null || longitude == null) {
            // TODO: dont have position yet. in the no position branch just list filtered venues in name order with no distance
            // this allows the code to still run if location is off or cant be received
            VenueRanking.filterVenues(allVenues, sport, indoor)
                .map { venue -> VenueWithDistance(venue = venue, distanceMetres = null) } // second lambda for map runs once for each venue
        } else {
            VenueRanking.rankVenues(allVenues, sport, indoor, latitude, longitude)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    ) // stateIn to turn the flow from getAllVenues() into a stateFlow so there's always a value
      // started set so it will keep running for 5 seconds after screen stops watching works for rotation aswell
      // initial value = null since room takes a while just a placeholder value for still loading, same idea as before empty list is loaded and no result
}