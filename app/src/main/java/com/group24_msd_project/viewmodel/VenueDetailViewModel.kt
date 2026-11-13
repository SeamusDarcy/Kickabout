package com.group24_msd_project.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.group24_msd_project.PitchBookingApp
import com.group24_msd_project.data.Slot
import com.group24_msd_project.data.Venue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Data for the Venue Detail screen. The screen calls loadVenue and selectDate when it opens.
class VenueDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val venueRepository = (application as PitchBookingApp).venueRepository

    private val _venue = MutableStateFlow<Venue?>(null)
    val venue: StateFlow<Venue?> = _venue

    // Date as year first text, for example "2026-12-03".
    private val _selectedDate = MutableStateFlow("")
    val selectedDate: StateFlow<String> = _selectedDate

    // Placeholder. Stays empty until the free slot logic step fills it in.
    private val _slots = MutableStateFlow<List<Slot>>(emptyList())
    val slots: StateFlow<List<Slot>> = _slots

    fun loadVenue(venueId: String) {
        viewModelScope.launch {
            _venue.value = venueRepository.getVenueById(venueId)
        }
    }

    fun selectDate(date: String) {
        _selectedDate.value = date
    }
}