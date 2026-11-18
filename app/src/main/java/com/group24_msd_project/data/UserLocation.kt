package com.group24_msd_project.data

// The user's position on the map. Latitude and longitude travel together in one object,
// so one can never be updated without the other.
// Not a Room entity and never saved, because the position changes as the user moves.
data class UserLocation(
    val latitude: Double,
    val longitude: Double
)
