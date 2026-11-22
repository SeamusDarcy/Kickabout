package com.group24_msd_project.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.group24_msd_project.PitchBookingApp
import com.group24_msd_project.data.OpenGameWithDistance
import com.group24_msd_project.util.DateTimeHelper
import com.group24_msd_project.util.OpenGameRanking
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

// Data for the Open Bookings tab: the games a player can still join, nearest first.
class OpenGamesViewModel(application: Application) : AndroidViewModel(application) {

    private val bookingRepository = (application as PitchBookingApp).bookingRepository
    private val venueRepository = (application as PitchBookingApp).venueRepository

    // only used to ask who is signed in, so the games they host or already joined are left out of the list
    private val authRepository = (application as PitchBookingApp).authRepository

    // The same shared position the Map tab writes. It is null until the position is known.
    private val locationRepository = (application as PitchBookingApp).locationRepository

    // Joinable open games with their venue name and distance, nearest first.
    // combine runs again whenever the bookings, the venues or the position change.
    // null means Room has not answered yet, so the screen shows loading.
    // An empty list means there are no open games to join, so the screen shows the empty state.
    // "Now" is read each time the data changes, so a game that starts while the screen stays open
    // disappears the next time the data changes or the screen is opened again.
    val openGames: StateFlow<List<OpenGameWithDistance>?> = combine(
        bookingRepository.getAllBookings(),
        venueRepository.getAllVenues(),
        locationRepository.location
    ) { bookings, venues, location ->
        // A null location is fine here, rankOpenGames then gives null distances and sorts by date and hour.
        OpenGameRanking.rankOpenGames(
            bookings = bookings,
            venues = venues,
            userLatitude = location?.latitude,
            userLongitude = location?.longitude,
            today = DateTimeHelper.todayAsText(),
            currentHour = DateTimeHelper.currentHour(),
            // read here inside the lambda so it is whoever is signed in right now, signing out empties Room which runs this again
            userId = authRepository.currentUserId()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )
}
