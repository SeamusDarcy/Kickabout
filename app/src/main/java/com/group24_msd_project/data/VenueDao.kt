package com.group24_msd_project.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// The questions the app can ask the venues table.
// at runtime room will automatically create the code for all the functions with the actual code needed
@Dao
interface VenueDao {

    // Saves a list of venues. A venue with an id that already exists is replaced.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(venues: List<Venue>)

    // Every venue, A to Z by name. The list updates by itself when the table changes.
    @Query("SELECT * FROM venues ORDER BY name ASC")
    fun getAllVenues(): Flow<List<Venue>>
    // flow provides a stream of venues one at a time instead of all at once

    // One venue by id, or null if there is no match. Venue Detail uses this.
    @Query("SELECT * FROM venues WHERE id = :venueId")
    suspend fun getVenueById(venueId: String): Venue?
    // suspend allows the function to run without freezing the screen since query can take time
    // Venue? allows venue to be null if no venue found

    // How many venues are stored. Used to decide if the seed data has been added yet.
    @Query("SELECT COUNT(*) FROM venues")
    suspend fun countVenues(): Int
}