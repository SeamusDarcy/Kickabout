package com.group24_msd_project.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// The questions the app can ask the bookings table.
// at runtime room will automatically create the code for all the functions with the actual code needed
@Dao
interface BookingDao {

    // Saves a booking. If the id already exists, the old row is replaced, so this also works as an update.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(booking: Booking)

    // Saves a whole list in one go. The Firestore listener uses it, it hands over every changed booking in one batch.
    // same REPLACE idea as insert, a booking we already have just gets overwritten with the newer copy
    // room accepts a List here and writes every row in one transaction, so no loop needed like in plain JDBC
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(bookings: List<Booking>)

    // Empties the whole table. Sign out uses it so the next person to sign in does not see the old cache.
    // @Query with no parameters, the sql is just run as it is
    @Query("DELETE FROM bookings")
    suspend fun deleteAll()

    // Every booking in the table, soonest first. My Bookings uses this.
    @Query("SELECT * FROM bookings ORDER BY date ASC, slotHour ASC")
    fun getAllBookings(): Flow<List<Booking>>

    // Confirmed bookings at one venue on one date. The slot grid disables these hours.
    @Query("SELECT * FROM bookings WHERE venueId = :venueId AND date = :date AND status = 'CONFIRMED'")
    fun getConfirmedBookingsForVenueOnDate(venueId: String, date: String): Flow<List<Booking>>
    // flow working as a stream here, allows update if booking is added

    // Confirmed bookings at one date and hour, at any venue. Used to stop a user booking two places at once.
    @Query("SELECT * FROM bookings WHERE date = :date AND slotHour = :slotHour AND status = 'CONFIRMED'")
    suspend fun getConfirmedBookingsAtTime(date: String, slotHour: Int): List<Booking>

    // One booking by its id, or null if this phone does not have it. Joining a game uses it to look up the date and hour.
    // Booking? nullable because a query for one row gives nothing back when theres no match
    @Query("SELECT * FROM bookings WHERE id = :bookingId")
    suspend fun getBookingById(bookingId: String): Booking?

    // Changes the status of one booking. Cancel uses this, and change booking sets the old slot to MOVED with it.
    @Query("UPDATE bookings SET status = :status WHERE id = :bookingId")
    suspend fun updateStatus(bookingId: String, status: BookingStatus)
}