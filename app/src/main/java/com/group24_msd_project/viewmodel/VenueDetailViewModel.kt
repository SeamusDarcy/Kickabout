package com.group24_msd_project.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.group24_msd_project.PitchBookingApp
import com.group24_msd_project.data.Slot
import com.group24_msd_project.data.Venue
import com.group24_msd_project.util.DateTimeHelper
import com.group24_msd_project.util.SlotCalculator
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Data for the Venue Detail screen. The screen calls loadVenue and selectDate when it opens, in either order.
class VenueDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val venueRepository = (application as PitchBookingApp).venueRepository
    private val bookingRepository = (application as PitchBookingApp).bookingRepository

    private val _venue = MutableStateFlow<Venue?>(null)
    val venue: StateFlow<Venue?> = _venue

    // Date as year first text, for example "2026-12-03".
    private val _selectedDate = MutableStateFlow("")
    val selectedDate: StateFlow<String> = _selectedDate

    // Hourly slots for the selected venue and date, each marked free or taken. Updates live.
    private val _slots = MutableStateFlow<List<Slot>>(emptyList())
    val slots: StateFlow<List<Slot>> = _slots

    // The running watch on the bookings table. Kept so it can be stopped when the venue or date changes.
    private var slotsJob: Job? = null

    fun loadVenue(venueId: String) {
        viewModelScope.launch {
            _venue.value = venueRepository.getVenueById(venueId)
            // Only start watching once the venue has actually loaded
            watchSlots()
        }
    }

    fun selectDate(date: String) {
        _selectedDate.value = date
        watchSlots()
    }

    // Watches the confirmed bookings for the current venue and date, and rebuilds the slots on every change.
    private fun watchSlots() {
        val venue = _venue.value
        val date = _selectedDate.value

        // Wait until both the venue and the date are known. The second call will start the watch.
        if (venue == null || date.isEmpty()) {
            return
        }

        // Stop watching the old venue or date, otherwise two watches would fight over _slots
        slotsJob?.cancel()

        slotsJob = viewModelScope.launch {
            bookingRepository.getConfirmedBookingsForVenueOnDate(venue.id, date).collect { bookings ->
                // "Now" is read each time the bookings change, so hours that have started show as not free
                _slots.value = SlotCalculator.buildSlots(
                    venue = venue,
                    date = date,
                    bookings = bookings,
                    today = DateTimeHelper.todayAsText(),
                    currentHour = DateTimeHelper.currentHour()
                )
            }
        }
    }
}
