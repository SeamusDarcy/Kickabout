package com.group24_msd_project.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.group24_msd_project.PitchBookingApp
import com.group24_msd_project.data.BookingWithVenueName
import com.group24_msd_project.util.BookingLists
import com.group24_msd_project.util.DateTimeHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Data for the My Bookings screen: an Upcoming tab and a Past tab.
class MyBookingsViewModel(application: Application) : AndroidViewModel(application) {

    private val bookingRepository = (application as PitchBookingApp).bookingRepository
    private val venueRepository = (application as PitchBookingApp).venueRepository

    // Every booking paired with its venue name.
    // combine runs again whenever either table changes, so a new booking or a cancel shows straight away.
    private val cards: Flow<List<BookingWithVenueName>> = combine(
        bookingRepository.getAllBookings(),
        venueRepository.getAllVenues()
    ) { bookings, venues ->
        BookingLists.addVenueNames(bookings, venues)
    }

    // Confirmed bookings that have not ended, soonest first.
    // null means Room has not answered yet, so the screen shows loading.
    val upcoming: StateFlow<List<BookingWithVenueName>?> = cards
        .map { allCards ->
            BookingLists.upcoming(allCards, DateTimeHelper.todayAsText(), DateTimeHelper.currentHour())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // Ended, cancelled and completed bookings, newest first. null means loading, as above.
    val past: StateFlow<List<BookingWithVenueName>?> = cards
        .map { allCards ->
            BookingLists.past(allCards, DateTimeHelper.todayAsText(), DateTimeHelper.currentHour())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // Cancels in Firestore then Room, so the slot is free again for every phone, not just this one
    // no screen calls this yet, My Bookings is still blank
    fun cancelBooking(bookingId: String) {
        viewModelScope.launch {
            // TODO gives back false on no network, keep it and show a message once My Bookings has a cancel button
            bookingRepository.cancelBookingOnline(bookingId)
        }
    }
}
