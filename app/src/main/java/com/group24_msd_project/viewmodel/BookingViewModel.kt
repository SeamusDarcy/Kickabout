package com.group24_msd_project.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.group24_msd_project.PitchBookingApp
import com.group24_msd_project.data.Booking
import com.group24_msd_project.data.BookingResult
import com.group24_msd_project.data.BookingStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID

// Data for the Booking and Confirmation screens.
class BookingViewModel(application: Application) : AndroidViewModel(application) {

    private val bookingRepository = (application as PitchBookingApp).bookingRepository

    // null means nothing has been tried yet. The screen watches this to show success or an error.
    private val _bookingResult = MutableStateFlow<BookingResult?>(null)
    val bookingResult: StateFlow<BookingResult?> = _bookingResult

    // No validation yet, so this always succeeds. The booking validation step adds the checks.
    fun bookSlot(venueId: String, date: String, slotHour: Int, sport: String) {
        viewModelScope.launch {
            val booking = Booking(
                id = UUID.randomUUID().toString(),
                venueId = venueId,
                hostId = TEMP_USER_ID,
                sport = sport,
                date = date,
                slotHour = slotHour,
                status = BookingStatus.CONFIRMED,
                playerIds = listOf(TEMP_USER_ID)
            )
            bookingRepository.insertBooking(booking)
            _bookingResult.value = BookingResult.SUCCESS
        }
    }

    // The screen calls this after it has shown the result, so it is not shown twice.
    fun clearResult() {
        _bookingResult.value = null
    }

    companion object {
        // Replaced by the signed-in user's id when Firebase Auth is added
        private const val TEMP_USER_ID = "local-user"
    }
}