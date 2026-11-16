package com.group24_msd_project.util

import com.group24_msd_project.data.Venue
import com.group24_msd_project.data.VenueWithDistance
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// Filters venues by sport and indoor or outdoor, then sorts them nearest first.
// Plain Kotlin with no Room or Android, so it can be unit tested on its own.
// The user's position is passed in rather than read here, so tests can pick any position.
object VenueRanking {

    // Radius of the Earth in metres, used by the distance formula.
    private const val EARTH_RADIUS_METRES = 6371000.0

    // Straight line distance over the Earth's surface between two points, in metres (haversine formula).
    // Written by hand because Android's Location.distanceBetween needs a device and cannot run in a unit test.
    fun distanceInMetres(
        latitude1: Double,
        longitude1: Double,
        latitude2: Double,
        longitude2: Double
    ): Double {
        val latitudeDifference = Math.toRadians(latitude2 - latitude1)
        val longitudeDifference = Math.toRadians(longitude2 - longitude1)

        val a = sin(latitudeDifference / 2) * sin(latitudeDifference / 2) +
                cos(Math.toRadians(latitude1)) * cos(Math.toRadians(latitude2)) *
                sin(longitudeDifference / 2) * sin(longitudeDifference / 2)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return EARTH_RADIUS_METRES * c
    }

    // Keeps the venues that match the filters. null for a filter means "do not filter on this".
    // sport: the venue must list this sport. indoor: true keeps indoor venues, false keeps outdoor venues.
    fun filterVenues(venues: List<Venue>, sport: String?, indoor: Boolean?): List<Venue> {
        val result = mutableListOf<Venue>()
        for (venue in venues) {
            val sportMatches = sport == null || venue.sports.contains(sport)
            val indoorMatches = indoor == null || venue.indoor == indoor
            if (sportMatches && indoorMatches) {
                result.add(venue)
            }
        }
        return result
    }

    // Filters the venues, works out each one's distance from the user, and returns them nearest first.
    // Venues at the same distance keep the order they came in, which is name order from the query.
    fun rankVenues(
        venues: List<Venue>,
        sport: String?,
        indoor: Boolean?,
        userLatitude: Double,
        userLongitude: Double
    ): List<VenueWithDistance> {
        val withDistance = mutableListOf<VenueWithDistance>()
        for (venue in filterVenues(venues, sport, indoor)) {
            val distance = distanceInMetres(userLatitude, userLongitude, venue.latitude, venue.longitude)
            withDistance.add(VenueWithDistance(venue = venue, distanceMetres = distance))
        }
        // Every distance here is real, so the ?: only satisfies the type. It is never used.
        return withDistance.sortedBy { it.distanceMetres ?: Double.MAX_VALUE }
    }
}
