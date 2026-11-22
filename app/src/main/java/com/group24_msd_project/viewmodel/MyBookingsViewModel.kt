package com.group24_msd_project.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.group24_msd_project.PitchBookingApp
import com.group24_msd_project.data.Booking
import com.group24_msd_project.data.BookingWithVenueName
import com.group24_msd_project.util.BookingLists
import com.group24_msd_project.util.DateTimeHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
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
    // only used to ask who is signed in, so the list only shows their bookings
    private val authRepository = (application as PitchBookingApp).authRepository

    // The signed in users bookings, read from Room like every other screen, the booking listener keeps Room up to date with Firestore
    // so a cancel or edit on another phone still shows up live here
    // map runs the lambda every time Room sends a new list, forUser keeps only the ones this user is in
    // currentUserId is read inside the lambda not once at the top, so after signing out and in as someone else its the new user
    private val myBookings: Flow<List<Booking>> = bookingRepository.getAllBookings()
        .map { allBookings ->
            BookingLists.forUser(allBookings, authRepository.currentUserId())
        }

    // Each booking paired with its venue name (venues still come from Room, they're the fixed seeded list).
    // combine runs again whenever either one changes, so a new booking, an edit or a cancel shows straight away
    private val cards: Flow<List<BookingWithVenueName>> = combine(
        myBookings,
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

    // true after a cancel didn't go through (no network for example), so the screen shows an error
    private val _cancelFailed = MutableStateFlow(false)
    val cancelFailed: StateFlow<Boolean> = _cancelFailed

    // Whether the screen should show a Cancel button on this booking, the rule itself is tested in BookingLists
    // all this does is pass in who is signed in and what time it is now, because BookingLists has no Android in it
    fun canCancel(booking: Booking): Boolean =
        BookingLists.canCancel(
            booking = booking,
            userId = authRepository.currentUserId(),
            today = DateTimeHelper.todayAsText(),
            currentHour = DateTimeHelper.currentHour()
        )

    // Whether the screen should show an Edit button on this booking, tested in BookingLists
    // same inputs as canCancel above
    fun canEdit(booking: Booking): Boolean =
        BookingLists.canEdit(
            booking = booking,
            userId = authRepository.currentUserId(),
            today = DateTimeHelper.todayAsText(),
            currentHour = DateTimeHelper.currentHour()
        )

    // Cancels in Firestore then Room, so the slot is free again for every phone, not just this one.
    // The card moves from Upcoming to Past by itself because the lists watch Room
    fun cancelBooking(bookingId: String) {
        _cancelFailed.value = false // hide an old error while trying again
        viewModelScope.launch {
            val cancelled = bookingRepository.cancelBookingOnline(bookingId)
            _cancelFailed.value = !cancelled
        }
    }

    // The screen calls this when the user moves on (switches tab), so an old error doesn't hang around
    fun clearCancelError() {
        _cancelFailed.value = false
    }
}
