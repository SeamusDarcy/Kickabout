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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

// Data for the map and venue list screens.
// class extends androidViewModel
const val MAX_DISTANCE_KM = 25

class VenueListViewModel(application: Application) : AndroidViewModel(application) {
    // as is just kotlin syntax for cast
    private val venueRepository = (application as PitchBookingApp).venueRepository

    // The shared position. The Map tab writes it, and other ViewModels such as open games read the same one.
    private val locationRepository = (application as PitchBookingApp).locationRepository

    // All venues, ordered by name. Filters and ranking come later.
    // null means Room has not answered yet, so the screen shows loading.
    // An empty list means Room answered and there are no venues, so the screen shows the empty state.
    val venues: StateFlow<List<Venue>?> = venueRepository.getAllVenues()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // inputs the ranking logic needs, gps added and working so setUserLocation below will give position

    private val sportFilter = MutableStateFlow<String?>(null)
    private val indoorFilter = MutableStateFlow<Boolean?>(null)

    // Called by the map when it gets a position. It goes into the shared holder, so every tab sees it.
    fun setUserLocation(latitude: Double, longitude: Double) {
        locationRepository.setLocation(latitude, longitude)
    }

    // method for storing the selected sports where null just means any sport
    fun setSportFilter(sport: String?) {
        sportFilter.value = sport
    }

    // method for when the indoor toggle is pressed, using null to act as a rest
    fun setIndoorFilter(indoor: Boolean?) {
        indoorFilter.value = indoor
    }


    // rankedVenues val is build fully with the inline lambda method below
    // rankedVenues is a stateFlow of venues with dist combined, use combine to take the info from the 4 flows and it waits until it has all of them
    // When view model is created combine flow is built and wraps it in stateIn then stores in rankedVenues
    // ^ Ranked venues sits as a live stateflow and every time venues, position or filter changes combine runs again and pushes new list into stateFlow
    val rankedVenues: StateFlow<List<VenueWithDistance>?> = combine(
        venueRepository.getAllVenues(),
        locationRepository.location,
        sportFilter,
        indoorFilter
    ) {
    // the lambda method for making the combined flow, lambda used here since combine only waits you can add an operation so just add it in here as lambda
        allVenues, location, sport, indoor ->
        if (location == null) {
            // this allows the code to still run if location is off or cant be received -> shows just the filter Venues in name order, no distance
            VenueRanking.filterVenues(allVenues, sport, indoor)
                .map { venue -> VenueWithDistance(venue = venue, distanceMetres = null) } // second lambda for map runs once for each venue
        } else {
            VenueRanking.rankVenues(allVenues, sport, indoor, location.latitude, location.longitude)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    ) // stateIn to turn the flow from getAllVenues() into a stateFlow so there's always a value
      // started set so it will keep running for 5 seconds after screen stops watching works for rotation aswell
      // initial value = null since room takes a while just a placeholder value for still loading, same idea as before empty list is loaded and no result

    // Every sport offered by at least one venue, no duplicates, A-Z. Used for the filter checkboxes
    val availableSports: StateFlow<List<String>> = rankedVenues
        .map { venues ->
            venues.orEmpty()
                .flatMap { it.venue.sports }
                .distinct()
                .sorted()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Sports the user has ticked. null = untouched, which means every sport is ticked
    private val _selectedSports = MutableStateFlow<Set<String>?>(null)

    // What the checkboxes show: the user's choice, or all sports if they haven't changed anything
    val selectedSports: StateFlow<Set<String>> =
        combine(_selectedSports, availableSports) { selected, all ->
            selected ?: all.toSet() // later: use the user's preferred sports here instead of all
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    // Ticks the sport if it isn't ticked, unticks it if it is
    fun toggleSport(sport: String) {
        val current = _selectedSports.value ?: availableSports.value.toSet()
        _selectedSports.value = if (sport in current) current - sport else current + sport
    }

    // How far away venues can be. MAX_DISTANCE_KM = unlimited
    private val _maxDistanceKm = MutableStateFlow(MAX_DISTANCE_KM)
    val maxDistanceKm: StateFlow<Int> = _maxDistanceKm

    // Every control calls this, so out-of-range values are fixed in one place
    fun setMaxDistance(km: Int) {
        _maxDistanceKm.value = km.coerceIn(1, MAX_DISTANCE_KM)
    }

    // Venues with at least one ticked sport. Nothing ticked = nothing shown
    // Venues matching both the sport and distance filters. Stays null while Room is loading
    val filteredVenues: StateFlow<List<VenueWithDistance>?> =
        combine(rankedVenues, _selectedSports, _maxDistanceKm) { venues, selected, maxKm ->
            venues?.filter { item ->
                val sportOk = selected == null || item.venue.sports.any { it in selected }
                // No distance (location refused) = keep it, otherwise everything would vanish
                val distance = item.distanceMetres
                val distanceOk = maxKm >= MAX_DISTANCE_KM || distance == null || distance <= maxKm * 1000
                sportOk && distanceOk
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}