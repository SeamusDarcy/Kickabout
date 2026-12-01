package com.group24_msd_project.data

import kotlinx.coroutines.flow.Flow

// The only way the rest of the app reads venues.
// reads Room only, venues are never in firestore, VenueSeeder puts the starter venues into room on each phone
// (private val venueDao: VenueDao) is just a way of writing constructor and saves it as field in one line like -> this.venueDao = venue.Dao
class VenueRepository(private val venueDao: VenueDao) {

    // Live list of all venues, ordered by name. Updates on its own when Room changes.
    fun getAllVenues(): Flow<List<Venue>> = venueDao.getAllVenues() // the = here is a way of writing a function that is just one expression returns after the equals

    // One venue by id, or null if there is no such venue.
    suspend fun getVenueById(venueId: String): Venue? = venueDao.getVenueById(venueId)
}