package com.group24_msd_project.data

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

// The only way the rest of the app reads and changes bookings.
// Reads come from Room on the phone. Writes go to Firestore first, then to Room, so Firestore is the real copy
// and Room is just the phones local copy the screens watch through Flow
class BookingRepository(
    private val bookingDao: BookingDao, // room, the local copy
    private val firestore: FirebaseFirestore // the shared online copy every phone books against
    // same layout as AuthRepository, both get passed in from PitchBookingApp, the repository does not make them
) {

    // Live list of every booking stored on this phone.
    fun getAllBookings(): Flow<List<Booking>> = bookingDao.getAllBookings()

    // Live list of CONFIRMED bookings for one venue on one date. Used to work out free slots.
    fun getConfirmedBookingsForVenueOnDate(venueId: String, date: String): Flow<List<Booking>> =
        bookingDao.getConfirmedBookingsForVenueOnDate(venueId, date)

    // One time list of CONFIRMED bookings at a date and hour. The local double booking checks in BookingViewModel use it.
    suspend fun getConfirmedBookingsAtTime(date: String, slotHour: Int): List<Booking> =
        bookingDao.getConfirmedBookingsAtTime(date, slotHour)

    // Saves a booking to Firestore in a transaction, then to Room.
    // booking.id has to be BookingIds.bookingDocId(venueId, date, slotHour) so there is only one doc per slot
    // the transaction reads that doc first, if its there and CONFIRMED someone else got the slot first so we give back SlotTaken
    // if its missing or CANCELLED we write ours, a cancelled slot can be booked again
    // two phones booking the same slot at the same moment cant both win, firestore reruns the slower one and it then sees the CONFIRMED doc
    suspend fun createBookingOnline(booking: Booking): BookingResult {
        val bookingRef = firestore.collection("bookings").document(booking.id)

        try {
            // runTransaction takes a lambda, transaction is the object we read and write through so it all counts as one go
            // whatever the lambda gives back (the Boolean) is what the transaction gives back once its done
            val saved = firestore.runTransaction { transaction ->
                val existing = transaction.get(bookingRef)
                // getString gives String? so its null if the doc doesnt exist, == on a null is just false so no crash
                val existingStatus = existing.getString("status")
                if (existingStatus == BookingStatus.CONFIRMED.name) {
                    false // slot already taken online, write nothing
                } else {
                    // firestore turns the data class into a doc using its fields, enums get saved as their name, "CONFIRMED"
                    // this is why every field on Booking has a default and no boolean starts with is
                    transaction.set(bookingRef, booking)
                    true
                }
            }.await() // await is from kotlinx coroutines play services, it waits for the firebase Task without blocking the thread

            if (!saved) {
                return BookingResult.SlotTaken
            }

            // only saved to Room once Firestore said yes, so the phone never shows a booking that isnt really there
            // insert is REPLACE so if this phone had an old CANCELLED row for this slot it gets overwritten
            bookingDao.insert(booking)
            return BookingResult.Success(booking)
        } catch (e: CancellationException) {
            // A cancelled coroutine must keep cancelling, same as in AuthRepository, so it is thrown again
            throw e
        } catch (e: Exception) {
            return resultForError(e)
        }
    }

    // Cancels a booking in Firestore, then in Room. Gives back true if it worked.
    // Done in a transaction too, so with no network it fails straight away and doesnt sit waiting to sync later
    // cancelling keeps the doc and the row and only changes the status, so booking history stays intact
    // the firestore rules only let the host do this
    suspend fun cancelBookingOnline(bookingId: String): Boolean {
        val bookingRef = firestore.collection("bookings").document(bookingId)

        try {
            val cancelled = firestore.runTransaction { transaction ->
                val existing = transaction.get(bookingRef)
                if (!existing.exists()) {
                    // nothing online to cancel, for example an old test booking made before Firestore was added
                    false
                } else {
                    // update only changes the one field, the rest of the doc stays as it was
                    transaction.update(bookingRef, "status", BookingStatus.CANCELLED.name)
                    true
                }
            }.await()

            if (cancelled) {
                bookingDao.updateStatus(bookingId, BookingStatus.CANCELLED)
            }
            return cancelled
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // TODO My Bookings has no screen for cancel yet, once it does it can show NoNetwork the same way booking does
            return false
        }
    }

    // Turns a Firebase exception into the BookingResult the screen understands, same idea as resultForError in AuthRepository
    private fun resultForError(error: Exception): BookingResult {
        // offline transactions fail with a FirebaseFirestoreException whose code is UNAVAILABLE
        // as is kotlin syntax for cast, as? is a safe cast that gives null instead of throwing if its a different exception
        val firestoreCode = (error as? FirebaseFirestoreException)?.code
        if (firestoreCode == FirebaseFirestoreException.Code.UNAVAILABLE) {
            return BookingResult.NoNetwork
        }
        if (error is FirebaseNetworkException) {
            return BookingResult.NoNetwork
        }
        // anything else, PERMISSION_DENIED from the rules for example
        return BookingResult.UnknownError
    }
}
