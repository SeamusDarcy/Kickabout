package com.group24_msd_project.data

import kotlinx.coroutines.flow.Flow

// The only way the rest of the app reads and changes bookings.
class BookingRepository(private val bookingDao: BookingDao) {

    // Live list of every booking stored on this phone.
    fun getAllBookings(): Flow<List<Booking>> = bookingDao.getAllBookings()

    // Live list of CONFIRMED bookings for one venue on one date. Used to work out free slots.
    fun getConfirmedBookingsForVenueOnDate(venueId: String, date: String): Flow<List<Booking>> =
        bookingDao.getConfirmedBookingsForVenueOnDate(venueId, date)

    // One time list of CONFIRMED bookings at a date and hour. Used later to stop a user double booking.
    suspend fun getConfirmedBookingsAtTime(date: String, slotHour: Int): List<Booking> =
        bookingDao.getConfirmedBookingsAtTime(date, slotHour)

    // Saves a new booking. Validation will be added in front of this in a later step.
    suspend fun insertBooking(booking: Booking) {
        bookingDao.insert(booking)
    }

    // Cancelling keeps the row and changes its status, so booking history stays intact.
    suspend fun cancelBooking(bookingId: String) {
        bookingDao.updateStatus(bookingId, BookingStatus.CANCELLED)
    }
}