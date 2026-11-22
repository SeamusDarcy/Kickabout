package com.group24_msd_project.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

// booking means a user holds a venue for one hour on one date
// open games will be available on any booking where openGame == true
@Entity(tableName = "bookings")
data class Booking(
    @PrimaryKey val id: String = "", //String as key to match firestore
    val venueId: String = "",
    val hostId: String = "",
    val sport: String = "",
    val date: String = "",        // format "YYYY-MM-DD" to allow date sorting as text
    val slotHour: Int = 0,        // 19 means 19:00 to 20:00
    val status: BookingStatus = BookingStatus.CONFIRMED,
    val openGame: Boolean = false,
    val totalSpots: Int = 0,
    val filledSpots: Int = 0,
    val playerIds: List<String> = emptyList(),   // user IDs, booking owner plus any other players
    // when the booking was made, milliseconds since 1970. 0 for bookings made before this was added.
    // defaultValue matches the DEFAULT 0 the database migration gives the column, Room checks they agree
    @ColumnInfo(defaultValue = "0") val createdAt: Long = 0
)