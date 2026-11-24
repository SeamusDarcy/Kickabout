package com.group24_msd_project.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.group24_msd_project.PitchBookingApp
import com.group24_msd_project.data.Booking
import com.group24_msd_project.data.Slot
import com.group24_msd_project.data.Venue
import com.group24_msd_project.util.BookingForm
import com.group24_msd_project.util.DateTimeHelper
import com.group24_msd_project.util.RainCheck
import com.group24_msd_project.util.SlotCalculator
import com.group24_msd_project.util.VenueRanking
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Data for the Venue Detail screen, which is the one and only place bookings are made (plan change 21 Nov).
// The screen calls loadVenue when it opens, and selectDate when the user picks another day. Either order is fine.
// Holds what the user has picked so far (date, slot, sport, open game, spots) so it survives a rotation
// and so Quick Book can fill it in later by calling the same functions.
class VenueDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val venueRepository = (application as PitchBookingApp).venueRepository
    private val bookingRepository = (application as PitchBookingApp).bookingRepository
    // the shared copy of the user's position, the map writes it and this reads it, same as VenueListViewModel
    private val locationRepository = (application as PitchBookingApp).locationRepository
    // asks Open-Meteo for the rain forecast, only used for outdoor venues
    private val weatherRepository = (application as PitchBookingApp).weatherRepository

    private val _venue = MutableStateFlow<Venue?>(null)
    val venue: StateFlow<Venue?> = _venue

    // false while loading and once the venue is found, true only when Room answered and had nothing for that id
    // so the screen can stop spinning, null on venue cant tell still loading from not there
    private val _venueNotFound = MutableStateFlow(false)
    val venueNotFound: StateFlow<Boolean> = _venueNotFound

    // Date as year first text, for example "2026-12-03".
    private val _selectedDate = MutableStateFlow("")
    val selectedDate: StateFlow<String> = _selectedDate

    // Hourly slots for the selected venue and date, each marked free or taken. Updates live.
    private val _slots = MutableStateFlow<List<Slot>>(emptyList())
    val slots: StateFlow<List<Slot>> = _slots

    // The hour the user tapped, 19 means 19:00. null means nothing selected, same null as a signal idea as before.
    private val _selectedHour = MutableStateFlow<Int?>(null)
    val selectedHour: StateFlow<Int?> = _selectedHour

    // The sport the user picked for this booking. null until they pick, the Book button waits for it.
    private val _selectedSport = MutableStateFlow<String?>(null)
    val selectedSport: StateFlow<String?> = _selectedSport

    // The open game switch, off means a normal private booking
    private val _openGame = MutableStateFlow(false)
    val openGame: StateFlow<Boolean> = _openGame

    // Total spots for an open game including the host, only used when openGame is on
    private val _totalSpots = MutableStateFlow(BookingForm.MIN_SPOTS)
    val totalSpots: StateFlow<Int> = _totalSpots

    // Straight line distance from the user to this venue in metres, null if the venue has not loaded
    // or the position is not known (location refused or still waiting for a fix). The screen shows nothing for null.
    // combine waits until it has both flows, then the lambda runs again whenever either one changes
    val distanceMetres: StateFlow<Double?> = combine(_venue, locationRepository.location) { venue, location ->
        if (venue == null || location == null) {
            null // last line of the lambda is what it gives back, so null here means no distance
        } else {
            VenueRanking.distanceInMetres(
                location.latitude, location.longitude,
                venue.latitude, venue.longitude
            )
        }
    }.stateIn(
        scope = viewModelScope, // stops with the ViewModel
        started = SharingStarted.WhileSubscribed(5000), // only runs while the screen is watching, 5 seconds grace for a rotation
        initialValue = null
    )

    // The rain chance for every hour of the picked date, empty until the forecast arrives, for an indoor venue,
    // or when the call failed. Empty is the same as nothing to show, so a weather problem never blocks a booking
    private val _hourlyRain = MutableStateFlow<List<Int?>>(emptyList())

    // true when the picked hour is outdoors and has a 60 percent or higher chance of rain, the screen shows a rain line then.
    // combine reruns the lambda whenever the forecast or the picked hour changes, so tapping another slot updates it with no new call
    // false while no hour is picked, same null as a signal idea as selectedHour
    val rainLikely: StateFlow<Boolean> = combine(_hourlyRain, _selectedHour) { hourly, hour ->
        if (hour == null) {
            false
        } else {
            RainCheck.rainLikelyAtHour(hourly, hour)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000), // same as distanceMetres, 5 seconds grace for a rotation
        initialValue = false
    )

    // The running forecast call, kept so a new date or venue can cancel the old one, same idea as slotsJob
    private var rainJob: Job? = null

    // Fetches the forecast for the current venue and date. Called from watchSlots so it follows every venue or date change.
    private fun loadRain(venue: Venue, date: String) {
        rainJob?.cancel() // an old answer for another date must not land after the new one
        _hourlyRain.value = emptyList() // clear it so the old date's rain cant show on the new date while waiting
        // indoor venues are not checked (22 Nov plan), no call at all
        if (venue.indoor) {
            return
        }
        rainJob = viewModelScope.launch {
            // ?: is the elvis operator, if the call failed (null) use an empty list, which means no rain line
            _hourlyRain.value = weatherRepository.getHourlyRain(venue.latitude, venue.longitude, date) ?: emptyList()
        }
    }

    // The booking being changed from My Bookings, null on the normal venue screen.
    // Its own slot is left out of the slots so it shows as free, the user can keep the same time
    private var editingBookingId: String? = null

    // Fills the form in with an existing booking, for the Edit booking sheet on My Bookings.
    // Does nothing if this booking is already being edited, so a rotation doesn't wipe what the user picked
    fun startEditing(booking: Booking) {
        if (editingBookingId == booking.id) {
            return
        }
        editingBookingId = booking.id
        // stop watching the last venue and clear its slots, so they cant show for a moment while the new venue loads
        // setting _venue to null on its own doesnt stop the old watch, slotsJob keeps running until it is cancelled
        // ?. because there might not be a watch yet, same as in watchSlots
        slotsJob?.cancel()
        _slots.value = emptyList()
        _venue.value = null // loadVenue fills it in again then starts a fresh watch for this booking's venue and date
        _selectedDate.value = booking.date
        _selectedHour.value = booking.slotHour
        _selectedSport.value = booking.sport
        _openGame.value = booking.openGame
        _totalSpots.value = if (booking.openGame) booking.totalSpots else BookingForm.MIN_SPOTS
        loadVenue(booking.venueId)
    }

    // Called when the Edit booking sheet closes, so opening it again starts fresh
    fun stopEditing() {
        editingBookingId = null
    }

    // true once Quick Book has filled the form in, so it only happens the first time the screen opens
    // var because it changes, private so only this viewmodel can flip it
    private var quickBookStarted = false

    // Fills the form in with the Quick Book suggestion from the map button, then loads the venue like normal.
    // The screen calls this instead of loadVenue when it was opened from the Quick Book button.
    // A rotation runs the screens LaunchedEffect again but the viewmodel survives, so the flag stops it
    // wiping whatever the user changed after it opened, same idea as the editingBookingId check in startEditing
    fun startQuickBook(venueId: String, date: String, hour: Int, sport: String) {
        if (quickBookStarted) {
            loadVenue(venueId) // still load the venue and slots, just dont touch what the user picked
            return
        }
        quickBookStarted = true
        _selectedDate.value = date
        _selectedHour.value = hour
        // an empty sport means the venue had none to suggest, so leave it null and the user picks one
        _selectedSport.value = if (sport.isEmpty()) null else sport
        // loadVenue keeps the date above because its not empty, then watchSlots starts
        // if someone took the hour meanwhile keepSelectionIfFree in watchSlots drops it, so no extra check needed here
        loadVenue(venueId)
    }

    // The running watch on the bookings table. Kept so it can be stopped when the venue or date changes.
    private var slotsJob: Job? = null

    fun loadVenue(venueId: String) {
        viewModelScope.launch {
            // read into a local val first so the same answer sets both the venue and the not found flag
            val found = venueRepository.getVenueById(venueId)
            _venue.value = found
            // found == null is a Boolean expression, so it can be stored straight into the flag
            _venueNotFound.value = found == null
            // Default to today the first time. If the user already picked a date (or we come back after a rotation) keep it.
            if (_selectedDate.value.isEmpty()) {
                _selectedDate.value = DateTimeHelper.todayAsText()
            }
            // Only start watching once the venue has actually loaded
            watchSlots()
        }
    }

    fun selectDate(date: String) {
        _selectedDate.value = date
        // a slot picked on the old day means nothing on the new day
        _selectedHour.value = null
        watchSlots()
    }

    // The user tapped a slot. The screen only lets free slots be tapped.
    fun selectSlot(hour: Int) {
        _selectedHour.value = hour
    }

    fun selectSport(sport: String) {
        _selectedSport.value = sport
    }

    fun setOpenGame(on: Boolean) {
        _openGame.value = on
    }

    // Plus and minus buttons for the spots, BookingForm keeps it between 2 and 10
    fun increaseSpots() {
        _totalSpots.value = BookingForm.changeSpots(_totalSpots.value, 1)
    }

    fun decreaseSpots() {
        _totalSpots.value = BookingForm.changeSpots(_totalSpots.value, -1)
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

        // the forecast follows the same venue and date as the slots
        loadRain(venue, date)

        slotsJob = viewModelScope.launch {
            bookingRepository.getConfirmedBookingsForVenueOnDate(venue.id, date).collect { bookings ->
                // when editing, the booking's own slot doesn't count as taken
                val others = bookings.filter { it.id != editingBookingId }
                // "Now" is read each time the bookings change, so hours that have started are left out
                val today = DateTimeHelper.todayAsText()
                val currentHour = DateTimeHelper.currentHour()
                val allSlots = SlotCalculator.buildSlots(
                    venue = venue,
                    date = date,
                    bookings = others,
                    today = today,
                    currentHour = currentHour
                )
                // hours already started are hidden, taken ones stay in and get greyed out on screen
                _slots.value = SlotCalculator.withoutStarted(allSlots, date, today, currentHour)
                // If the slot the user picked was just booked by someone else, or its hour started, drop the selection
                _selectedHour.value = BookingForm.keepSelectionIfFree(_selectedHour.value, _slots.value)
            }
        }
    }
}
