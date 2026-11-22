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
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Data for the My Bookings screen: an Upcoming tab and a Past tab.
class MyBookingsViewModel(application: Application) : AndroidViewModel(application) {

    private val bookingRepository = (application as PitchBookingApp).bookingRepository
    private val venueRepository = (application as PitchBookingApp).venueRepository
    // only used to ask who is signed in, so the list only shows their bookings
    private val authRepository = (application as PitchBookingApp).authRepository

    // The signed in user's bookings, straight from Firestore so only bookings that are really there show.
    // Read once here, the ViewModel is made again after signing out and back in.
    // flowOf gives a Flow with just one value, an empty list when nobody is signed in
    private val myBookings: Flow<List<Booking>> = authRepository.currentUserId()
        ?.let { userId -> bookingRepository.getBookingsForUser(userId) }
        ?: flowOf(emptyList())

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
    fun canCancel(booking: Booking): Boolean =
        BookingLists.canCancel(
            booking,
            authRepository.currentUserId(),
            DateTimeHelper.todayAsText(),
            DateTimeHelper.currentHour()
        )

    // Whether the screen should show an Edit button on this booking, tested in BookingLists
    fun canEdit(booking: Booking): Boolean =
        BookingLists.canEdit(
            booking,
            authRepository.currentUserId(),
            DateTimeHelper.todayAsText(),
            DateTimeHelper.currentHour()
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
