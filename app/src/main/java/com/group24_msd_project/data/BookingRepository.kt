package com.group24_msd_project.data

import android.util.Log
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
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

    // Live list of every booking the user is in, read straight from Firestore, the real copy, not Room.
    // The host is always in playerIds (the rules make sure of it), so one array-contains query finds
    // the games they host and the open games they joined.
    // callbackFlow turns Firestore's listener (a callback) into a Flow the ViewModel can collect, the same way Room's Flows are used.
    // The listener runs again whenever any of these docs change, on any phone
    fun getBookingsForUser(userId: String): Flow<List<Booking>> = callbackFlow {
        val registration = firestore.collection("bookings")
            .whereArrayContains("playerIds", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    // nothing is sent so the list keeps what it last showed, the reason goes to Logcat
                    Log.w("BookingRepository", "Bookings listener failed", error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    // toObjects builds a Booking from each doc, using the field names and defaults on Booking
                    trySend(snapshot.toObjects(Booking::class.java))
                }
            }
        // runs when nothing is collecting any more (the screen closed), so the listener stops
        awaitClose { registration.remove() }
    }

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
    // An open game is cancelled for everyone in it, the whole doc goes to CANCELLED.
    // TODO once joining open games is built, tell the other players in playerIds their game was cancelled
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
            Log.w("BookingRepository", "Cancel failed", e)
            return false
        }
    }

    // Saves a change made from My Bookings, built by BookingChanges.changedBooking. Gives back a BookingResult like booking does.
    // Two kinds of change:
    // same id, the date and time didn't change so only the open game fields are updated (private made open)
    // new id, the booking moved, so in one transaction the new slot is booked and the old one cancelled.
    // Both happen or neither does, so the user never ends up with two bookings or none
    suspend fun changeBookingOnline(old: Booking, changed: Booking): BookingResult {
        val oldRef = firestore.collection("bookings").document(old.id)
        val newRef = firestore.collection("bookings").document(changed.id)
        val moved = changed.id != old.id

        try {
            val saved = firestore.runTransaction { transaction ->
                // Firestore is the real copy, so a booking that isn't there (or isn't CONFIRMED there) can't be changed.
                // Throwing stops the transaction with nothing written, the catch below turns it into an error message
                val oldDoc = transaction.get(oldRef)
                if (oldDoc.getString("status") != BookingStatus.CONFIRMED.name) {
                    throw FirebaseFirestoreException(
                        "Booking ${old.id} is not confirmed in Firestore",
                        FirebaseFirestoreException.Code.NOT_FOUND
                    )
                }

                if (!moved) {
                    // mapOf is like a java HashMap written in one go, field name to its new value
                    // the rules only let the host change these three, and only from private to open
                    transaction.update(
                        oldRef,
                        mapOf(
                            "openGame" to changed.openGame,
                            "totalSpots" to changed.totalSpots,
                            "filledSpots" to changed.filledSpots
                        )
                    )
                    true
                } else {
                    // firestore wants every read in a transaction done before any write, so this read comes before the writes too
                    val newDoc = transaction.get(newRef)
                    if (newDoc.getString("status") == BookingStatus.CONFIRMED.name) {
                        false // someone else has the new slot, nothing is written so the old booking stays
                    } else {
                        transaction.set(newRef, changed)
                        // MOVED not CANCELLED, so the old time doesn't show up as a cancelled booking in Past
                        transaction.update(oldRef, "status", BookingStatus.MOVED.name)
                        true
                    }
                }
            }.await()

            if (!saved) {
                return BookingResult.SlotTaken
            }

            // Room only changes once Firestore said yes, same as booking
            if (moved) {
                bookingDao.delete(old.id)
            }
            bookingDao.insert(changed)
            return BookingResult.Success(changed)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return resultForError(e)
        }
    }

    // Turns a Firebase exception into the BookingResult the screen understands, same idea as resultForError in AuthRepository
    private fun resultForError(error: Exception): BookingResult {
        // shows the real reason in Logcat (search "BookingRepository"), the screen only gets a short message
        Log.w("BookingRepository", "Booking write failed", error)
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
