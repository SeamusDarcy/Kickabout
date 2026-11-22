package com.group24_msd_project.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.group24_msd_project.PitchBookingApp
import com.group24_msd_project.data.Booking
import com.group24_msd_project.data.BookingResult
import com.group24_msd_project.data.BookingStatus
import com.group24_msd_project.util.BookingChanges
import com.group24_msd_project.util.BookingIds
import com.group24_msd_project.util.BookingValidator
import com.group24_msd_project.util.DateTimeHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Does the booking for the Venue Detail screen, which is the only booking screen (plan change 21 Nov).
// There is no separate Booking or Confirmation screen, the result shows as text on the venue screen.
class BookingViewModel(application: Application) : AndroidViewModel(application) {

    private val bookingRepository = (application as PitchBookingApp).bookingRepository

    // only used to ask who is signed in, the booking needs the real user id as host
    private val authRepository = (application as PitchBookingApp).authRepository

    // null means nothing has been tried yet. The screen watches this to show success or an error.
    private val _bookingResult = MutableStateFlow<BookingResult?>(null)
    val bookingResult: StateFlow<BookingResult?> = _bookingResult

    // Checks the slot has not started and the two double booking rules, then saves the booking if all pass.
    // the checks here only see bookings in Room on this phone, so theyre a quick pre check
    // the real guard is the Firestore transaction in createBookingOnline, it sees every phones bookings
    // openGame and totalSpots have defaults, so a normal private booking only needs the first four.
    fun bookSlot(
        venueId: String,
        date: String,
        slotHour: Int,
        sport: String,
        openGame: Boolean = false,
        totalSpots: Int = 0
    ) {
        viewModelScope.launch {
            // currentUserId() is String? so it can be null if nobody is signed in
            // checked first because every rule below needs a real user id
            val userId = authRepository.currentUserId()
            if (userId == null) {
                _bookingResult.value = BookingResult.NotSignedIn
                // return@launch leaves just this coroutine block, a plain return would try to leave bookSlot itself
                return@launch
            }
            // after the null check above kotlin knows userId is a plain String from here on, thats the smart cast

            // One query gives every confirmed booking at this date and hour, at any venue. Both rules use it.
            val bookingsAtTime = bookingRepository.getConfirmedBookingsAtTime(date, slotHour)

            // Checked first. The grid already disables started hours, but the screen may have been open past the hour.
            val started = DateTimeHelper.slotHasStarted(
                date = date,
                slotHour = slotHour,
                today = DateTimeHelper.todayAsText(),
                currentHour = DateTimeHelper.currentHour()
            )

            if (started) {
                _bookingResult.value = BookingResult.SlotInPast
            } else if (BookingValidator.slotTaken(venueId, bookingsAtTime)) {
                _bookingResult.value = BookingResult.SlotTaken
            } else if (BookingValidator.userAlreadyBooked(userId, bookingsAtTime)) {
                _bookingResult.value = BookingResult.AlreadyHasBooking
            } else {
                // The host takes the first spot of an open game. A private booking does not use spots.
                val filledSpots = if (openGame) 1 else 0

                val booking = Booking(
                    // id made from venue, date and hour, not a random UUID anymore, so Room and Firestore share one id per slot
                    id = BookingIds.bookingDocId(venueId, date, slotHour),
                    venueId = venueId,
                    hostId = userId,
                    sport = sport,
                    date = date,
                    slotHour = slotHour,
                    status = BookingStatus.CONFIRMED,
                    openGame = openGame,
                    totalSpots = totalSpots,
                    filledSpots = filledSpots,
                    playerIds = listOf(userId),
                    // the time right now, so the map's Open Recent knows which booking was made last
                    createdAt = System.currentTimeMillis()
                )
                // waits for firestore, then gives back Success, SlotTaken if another phone got there first, or NoNetwork
                // whatever comes back goes straight to the screen, bookingMessage picks the words
                _bookingResult.value = bookingRepository.createBookingOnline(booking)
            }
        }
    }

    // Changes a booking from My Bookings to a new date / time, or makes a private game open.
    // Same pre checks as bookSlot, the result goes into the same bookingResult so the same messages show
    fun changeBooking(old: Booking, date: String, slotHour: Int, openGame: Boolean, totalSpots: Int) {
        viewModelScope.launch {
            val userId = authRepository.currentUserId()
            if (userId == null) {
                _bookingResult.value = BookingResult.NotSignedIn
                return@launch
            }

            // The booking being changed is left out, otherwise keeping the same hour would clash with itself
            // filter keeps only the items where the lambda is true, like a stream filter in java
            val bookingsAtTime = bookingRepository.getConfirmedBookingsAtTime(date, slotHour)
                .filter { it.id != old.id }

            val started = DateTimeHelper.slotHasStarted(
                date = date,
                slotHour = slotHour,
                today = DateTimeHelper.todayAsText(),
                currentHour = DateTimeHelper.currentHour()
            )

            if (started) {
                _bookingResult.value = BookingResult.SlotInPast
            } else if (BookingValidator.slotTaken(old.venueId, bookingsAtTime)) {
                _bookingResult.value = BookingResult.SlotTaken
            } else if (BookingValidator.userAlreadyBooked(userId, bookingsAtTime)) {
                _bookingResult.value = BookingResult.AlreadyHasBooking
            } else {
                val changed = BookingChanges.changedBooking(old, date, slotHour, openGame, totalSpots)
                _bookingResult.value = bookingRepository.changeBookingOnline(old, changed)
            }
        }
    }

    // The screen calls this after it has shown the result, so it is not shown twice.
    fun clearResult() {
        _bookingResult.value = null
    }
}