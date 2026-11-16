package com.group24_msd_project.data

// One venue plus how far it is from the user, for the ranked venue list and the map.
// Not a Room entity and never saved, because the distance changes every time the user moves.
data class VenueWithDistance(
    val venue: Venue,
    val distanceMetres: Double
)
