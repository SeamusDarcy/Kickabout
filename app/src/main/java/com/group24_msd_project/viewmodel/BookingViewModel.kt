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

            // null for ignoreBookingId because a new booking has nothing of its own to leave out
            val problem = localCheck(userId, venueId, date, slotHour, ignoreBookingId = null)
            if (problem != null) {
                _bookingResult.value = problem // shows SlotInPast, SlotTaken or AlreadyHasBooking and nothing is saved
                return@launch
            }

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
                playerIds = listOf(userId)
            )
            // waits for firestore, then gives back Success, SlotTaken if another phone got there first, or NoNetwork
            // whatever comes back goes straight to the screen, bookingMessage picks the words
            _bookingResult.value = bookingRepository.createBookingOnline(booking)
        }
    }

    // Changes a booking from My Bookings to a new date / time, or makes a private game open.
    // Same pre checks as bookSlot, the result goes into the same bookingResult so the same messages show
    // the real guard is the transaction in changeBookingOnline, same idea as bookSlot and createBookingOnline
    fun changeBooking(old: Booking, date: String, slotHour: Int, openGame: Boolean, totalSpots: Int) {
        viewModelScope.launch {
            val userId = authRepository.currentUserId()
            if (userId == null) {
                _bookingResult.value = BookingResult.NotSignedIn
                return@launch
            }

            // old.id is left out of the checks, otherwise keeping the same hour would clash with the booking itself
            val problem = localCheck(userId, old.venueId, date, slotHour, ignoreBookingId = old.id)
            if (problem != null) {
                _bookingResult.value = problem
                return@launch
            }

            val changed = BookingChanges.changedBooking(old, date, slotHour, openGame, totalSpots)
            _bookingResult.value = bookingRepository.changeBookingOnline(old, changed)
        }
    }

    // Joins an open game from the Open Games tab. bookingId is the id of the game, the Booking inside each card.
    // Same shape as bookSlot and changeBooking, quick checks on this phone first, then Firestore does the real check
    // the result goes into the same bookingResult, so the screen shows it with bookingMessage like every other result
    fun joinGame(bookingId: String) {
        viewModelScope.launch {
            val userId = authRepository.currentUserId()
            if (userId == null) {
                _bookingResult.value = BookingResult.NotSignedIn
                return@launch
            }

            // the game as this phone has it, Room mirrors every booking so this should always be there
            // null means it isnt, so what the user was looking at is out of date
            val game = bookingRepository.getBookingById(bookingId)
            if (game == null) {
                _bookingResult.value = BookingResult.BookingChanged
                return@launch
            }

            // the game itself is left out of the checks, otherwise it would count as a clash with itself
            // so this refuses a game that has started, and a user who has another booking at that date and hour
            val problem = localCheck(userId, game.venueId, game.date, game.slotHour, ignoreBookingId = bookingId)
            if (problem != null) {
                _bookingResult.value = problem
                return@launch
            }

            // the real check, GameFull and the rest are decided inside the transaction by GameJoin.checkJoin
            _bookingResult.value = bookingRepository.joinGameOnline(bookingId, userId)
        }
    }

    // The three local checks bookSlot, changeBooking and joinGame all do, written once so they can never drift apart.
    // Gives back the problem, or null if all three pass, null as a signal for nothing wrong
    // suspend because getConfirmedBookingsAtTime is a room query and has to wait for it
    // ignoreBookingId is the booking being changed so it doesnt count against itself, null for a new booking
    private suspend fun localCheck(
        userId: String,
        venueId: String,
        date: String,
        slotHour: Int,
        ignoreBookingId: String?
    ): BookingResult? {
        // Checked first. The grid already hides started hours, but the screen may have been open past the hour.
        val started = DateTimeHelper.slotHasStarted(
            date = date,
            slotHour = slotHour,
            today = DateTimeHelper.todayAsText(),
            currentHour = DateTimeHelper.currentHour()
        )
        if (started) {
            return BookingResult.SlotInPast
        }

        // One query gives every confirmed booking at this date and hour, at any venue. Both rules use it.
        // the loop copies them across except the one being changed, when ignoreBookingId is null nothing matches so all are kept
        val bookingsAtTime = mutableListOf<Booking>()
        for (booking in bookingRepository.getConfirmedBookingsAtTime(date, slotHour)) {
            if (booking.id != ignoreBookingId) {
                bookingsAtTime.add(booking)
            }
        }

        if (BookingValidator.slotTaken(venueId, bookingsAtTime)) {
            return BookingResult.SlotTaken
        }
        if (BookingValidator.userAlreadyBooked(userId, bookingsAtTime)) {
            return BookingResult.AlreadyHasBooking
        }
        return null // all three passed
    }

    // The screen calls this after it has shown the result, so it is not shown twice.
    fun clearResult() {
        _bookingResult.value = null
    }
}