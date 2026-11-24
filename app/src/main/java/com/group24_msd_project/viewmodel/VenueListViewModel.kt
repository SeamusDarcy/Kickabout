package com.group24_msd_project.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.group24_msd_project.PitchBookingApp
import com.group24_msd_project.data.QuickBookSuggestion
import com.group24_msd_project.data.Venue
import com.group24_msd_project.data.VenueWithDistance
import com.group24_msd_project.util.BookingLists
import com.group24_msd_project.util.DateTimeHelper
import com.group24_msd_project.util.QuickBook
import com.group24_msd_project.util.VenueFilters
import com.group24_msd_project.util.VenueRanking
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

// Data for the map and the View all venue list screens.
// class extends androidViewModel

// top of the distance slider, 25 means no limit at all
// const val is a compile time constant, outside the class so jonahs MapScreen and filter sheet can import it on its own
const val MAX_DISTANCE_KM = 25

class VenueListViewModel(application: Application) : AndroidViewModel(application) {
    // as is just kotlin syntax for cast
    private val venueRepository = (application as PitchBookingApp).venueRepository

    // The shared position. The Map tab writes it, and other ViewModels such as open games read the same one.
    private val locationRepository = (application as PitchBookingApp).locationRepository

    // for the map's Quick Book button, who's signed in and their bookings
    private val authRepository = (application as PitchBookingApp).authRepository
    private val bookingRepository = (application as PitchBookingApp).bookingRepository

    // All venues, ordered by name.
    // null means Room has not answered yet, so the screen shows loading.
    // An empty list means Room answered and there are no venues, so the screen shows the empty state.
    val venues: StateFlow<List<Venue>?> = venueRepository.getAllVenues()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // inputs the ranking logic needs, gps added and working so setUserLocation below will give position
    // the filter sheet on the map sets the sports and distance ones, indoor has no chip yet but kept for when there is one

    // The shared filters. The map and the View all list each get their own copy of this viewmodel
    // but both point at this one holder, so ticking a sport on the map changes the list too
    private val mapFilters = (application as PitchBookingApp).mapFilters

    // these three used to be made here, now theyre just private names for the shared ones so the rest of the class didnt change
    // private so only this viewmodel can change them, screens still go through toggleSport and setMaxDistance

    // Sports the user has ticked. null = untouched, which means every sport is ticked
    private val _selectedSports: MutableStateFlow<Set<String>?> = mapFilters.selectedSports

    // null means no indoor filter, true is indoor only, false is outdoor only
    private val indoorFilter: MutableStateFlow<Boolean?> = mapFilters.indoor

    // How far away venues can be in km, MAX_DISTANCE_KM means no limit
    private val _maxDistanceKm: MutableStateFlow<Int> = mapFilters.maxDistanceKm

    // Called by the map when it gets a position. It goes into the shared holder, so every tab sees it.
    fun setUserLocation(latitude: Double, longitude: Double) {
        locationRepository.setLocation(latitude, longitude)
    }

    // method for when the indoor toggle is pressed, using null to act as a rest
    fun setIndoorFilter(indoor: Boolean?) {
        indoorFilter.value = indoor
    }

    // Every sport offered by at least one venue, no duplicates, A-Z. Used for the filter checkboxes
    // reads every venue straight from room not the filtered list, otherwise unticking a sport would make its checkbox vanish
    // map on a flow runs once every time room sends a new venue list, allSports is the tested rule in util
    val availableSports: StateFlow<List<String>> = venueRepository.getAllVenues()
        .map { allVenues -> VenueFilters.allSports(allVenues) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList() // no sports until room answers so no checkboxes yet
        )

    // What the checkboxes show: the user's choice, or all sports if they haven't changed anything
    // combine waits until it has both flows then runs the lambda, ?: is elvis so if selected is null use every sport
    val selectedSports: StateFlow<Set<String>> =
        combine(_selectedSports, availableSports) { selected, all ->
            selected ?: all.toSet() // later: use the user's preferred sports here instead of all
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    // Ticks the sport if it isn't ticked, unticks it if it is
    // first time its pressed _selectedSports is null so start from every sport ticked
    // + and - on a set just give back a new set with it added or taken away, the old one isnt changed
    fun toggleSport(sport: String) {
        val current = _selectedSports.value ?: availableSports.value.toSet()
        if (sport in current) {
            _selectedSports.value = current - sport
        } else {
            _selectedSports.value = current + sport
        }
    }

    // read only view of the distance for the slider, same idea as location in LocationRepository
    val maxDistanceKm: StateFlow<Int> = _maxDistanceKm

    // What's in the search bar, the map and the View all list both show and change the same text
    // read only view of the shared text in MapFilters, same idea as maxDistanceKm above
    val searchText: StateFlow<String> = mapFilters.searchText

    // the search bar calls this every time the user types, it writes into MapFilters so the other screen sees it too
    fun setSearchText(text: String) {
        mapFilters.searchText.value = text
    }

    // true once the user has changed any filter, the filter button is filled in then so they can see it's on
    // combine waits for all three flows then runs again when any of them change, same as filteredVenues below
    val filtersOn: StateFlow<Boolean> =
        combine(selectedSports, availableSports, _maxDistanceKm) { selected, all, km ->
            // toSet turns the list of every sport into a set so it can be compared with the ticked sports
            // two sets are equal if they have the same items, whatever order, same as new HashSet<>(list) in java
            val everySportTicked = selected == all.toSet()
            val distanceLimited = km < MAX_DISTANCE_KM // slider at the top means no limit
            // on if a sport has been unticked or the distance has been lowered
            // last line of the lambda is what combine gives back
            !everySportTicked || distanceLimited
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    // The three map filters Quick Book follows, put together into one flow so quickBook below still only needs 5 flows,
    // same trick as searchedVenues. Triple just holds three values, the lambda below unpacks it straight back into three names
    private val quickBookFilters: Flow<Triple<Set<String>?, Boolean?, Int>> = combine(
        _selectedSports, // the raw one not selectedSports, null means every sport ticked and filterBySports already knows that
        indoorFilter,
        _maxDistanceKm
    ) { sports, indoor, maxKm ->
        Triple(sports, indoor, maxKm)
    }

    // The one Quick Book suggestion for the map's Quick Book button. null means the button shows a popup instead, either Room hasnt answered yet or nothing is free anywhere
    // combine waits until it has all 5 flows then runs the lambda again whenever any of them change, 5 is the most combine takes with names
    // so a new booking on another phone, a new position, ticking a sport or moving the distance slider all give a fresh suggestion straight away
    val quickBook: StateFlow<QuickBookSuggestion?> = combine(
        bookingRepository.getAllBookings(), // every booking in room, all statuses, QuickBook only counts CONFIRMED ones through buildSlots
        venueRepository.getAllVenues(),
        locationRepository.location, // null until the first gps fix, then nearest free slot goes by name order
        quickBookFilters // ticked sports, indoor choice and distance limit, see above
    ) {
        // the names are the flows values in the same order as above, (sports, indoor, maxKm) unpacks the Triple
        allBookings, allVenues, location, (sports, indoor, maxKm) ->

        // the user is read in here so its always whoever is signed in now, nobody signed in gives an empty list
        val myBookings = BookingLists.forUser(allBookings, authRepository.currentUserId())

        // "now" is read every time the lambda runs, same as watchSlots in VenueDetailViewModel
        // so a started hour is skipped, but only when some data changes (limit for 3.6)
        QuickBook.suggest(
            myBookings = myBookings,
            allBookings = allBookings,
            venues = allVenues,
            sports = sports,
            indoor = indoor,
            latitude = location?.latitude, // ?. safe call, if location is null this is just null instead of a crash
            longitude = location?.longitude,
            today = DateTimeHelper.todayAsText(),
            currentHour = DateTimeHelper.currentHour(),
            maxMetres = maxMetres(maxKm) // same limit as the map, and ignored inside QuickBook when location is null
        ) // last line of the lambda is what combine gives back
    }.stateIn(
        scope = viewModelScope, // stops when the viewmodel is cleared
        started = SharingStarted.WhileSubscribed(5000), // only runs while the map is watching, 5 seconds grace for a rotation
        initialValue = null // nothing to suggest until room answers
    )

    // true once we know where the user is, the distance slider only works then.
    // The map asks for location itself, the View all list uses this instead so it doesn't ask again
    // location is null until the first position comes in, so a map turns it into true or false
    val hasLocation: StateFlow<Boolean> = locationRepository.location
        .map { location -> location != null }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    // The distance slider in metres for VenueFilters and QuickBook. The slider at the top means no limit so it gives null,
    // otherwise km turned into metres. One function so the map and Quick Book always use the same limit
    private fun maxMetres(maxKm: Int): Double? {
        return if (maxKm >= MAX_DISTANCE_KM) null else maxKm * 1000.0
    }

    // Every control calls this (slider, arrows and the text box), so out of range values are fixed in one place
    // coerceIn clamps it, under 1 becomes 1 and over 25 becomes 25, like Math.max(1, Math.min(km, 25)) in java
    fun setMaxDistance(km: Int) {
        _maxDistanceKm.value = km.coerceIn(1, MAX_DISTANCE_KM)
    }

    // step 0 for filteredVenues, the venues that match whats typed in the search bar
    // its own val so filteredVenues below still only needs 5 flows, combine takes up to 5 named ones
    // combine waits until it has both flows then runs again whenever the venues or the search text change
    // has to be above filteredVenues because vals in a class are set up top to bottom, same as fields in java
    private val searchedVenues: Flow<List<Venue>> = combine(
        venueRepository.getAllVenues(),
        mapFilters.searchText
    ) { allVenues, search ->
        VenueFilters.filterBySearch(allVenues, search) // last line of the lambda is what it gives back
    }

    // filteredVenues is what the map shows, it used to be called rankedVenues but now does the filters as well
    // its a val built once with the lambda below, not a method, when view model is created combine flow is built and wrapped in stateIn
    // combine takes the info from the 5 flows and waits until it has all of them
    // ^ it sits as a live stateflow and every time the searched venues, position, ticks, indoor or distance changes combine runs again and pushes the new list out
    val filteredVenues: StateFlow<List<VenueWithDistance>?> = combine(
        searchedVenues, // the venues already cut down by the search bar, see above
        locationRepository.location,
        _selectedSports,
        indoorFilter,
        _maxDistanceKm
    ) {
    // the lambda for making the combined flow, the 5 names are the 5 flows values in the same order as above
        allVenues, location, sports, indoor, maxKm ->

        // step 1 drop venues with no ticked sport first so we dont work out distances for venues being thrown away
        val sportMatches = VenueFilters.filterBySports(allVenues, sports)

        // step 2 the ranking i already had, sport passed as null now since step 1 already did the sports
        val ranked = if (location == null) {
            // this allows the code to still run if location is off or cant be received -> shows just the filter Venues in name order, no distance
            VenueRanking.filterVenues(sportMatches, null, indoor)
                .map { venue -> VenueWithDistance(venue = venue, distanceMetres = null) } // second lambda for map runs once for each venue
        } else {
            VenueRanking.rankVenues(sportMatches, null, indoor, location.latitude, location.longitude)
        }

        // step 3 distance limit last since distances only exist after ranking
        // maxMetres below turns the slider into metres, null when its at the top (no limit)
        VenueFilters.filterByDistance(ranked, maxMetres(maxKm)) // last line of the lambda is what it gives back
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    ) // stateIn to turn the combined flow into a stateFlow so there's always a value
      // started set so it will keep running for 5 seconds after screen stops watching works for rotation aswell
      // initial value = null since room takes a while just a placeholder value for still loading, same idea as before empty list is loaded and no result
}
