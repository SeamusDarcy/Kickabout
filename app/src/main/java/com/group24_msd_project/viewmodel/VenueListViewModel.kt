package com.group24_msd_project.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.group24_msd_project.PitchBookingApp
import com.group24_msd_project.data.Venue
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

// Data for the map and venue list screens.
// class extends androidViewModel
class VenueListViewModel(application: Application) : AndroidViewModel(application) {
    // as is just kotlin syntax for cast
    private val venueRepository = (application as PitchBookingApp).venueRepository

    // All venues, ordered by name. Empty until Room answers. Filters and ranking come later.
    val venues: StateFlow<List<Venue>> = venueRepository.getAllVenues()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
}