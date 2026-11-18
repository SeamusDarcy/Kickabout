package com.group24_msd_project.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// Holds the user's last known position for the whole app.
// PitchBookingApp creates one copy, so the Map tab writes the position and every ViewModel reads it.
// Without this each tab's ViewModel would be a separate copy and only the map's would know the position.
class LocationRepository {

    // Private and writable here only. null means the position is not known yet,
    // for example while waiting for a GPS fix, or if location permission was refused.
    private val currentLocation = MutableStateFlow<UserLocation?>(null)

    // Read only view for ViewModels. A ViewModel that is already running updates by itself
    // when the position arrives, because it is a StateFlow and not a plain variable.
    val location: StateFlow<UserLocation?> = currentLocation

    // Called when the map gets a position from the phone.
    fun setLocation(latitude: Double, longitude: Double) {
        currentLocation.value = UserLocation(latitude = latitude, longitude = longitude)
    }
}
