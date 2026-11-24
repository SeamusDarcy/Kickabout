package com.group24_msd_project.data

import android.util.Log
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import com.group24_msd_project.util.GameJoin
import com.group24_msd_project.util.JoinNotification
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.concurrent.Executors

// The only way the rest of the app reads and changes bookings.
// Reads come from Room on the phone. Writes go to Firestore first, then to Room, so Firestore is the real copy
// and Room is just the phones local copy the screens watch through Flow
// It uses two rules from util (GameJoin and JoinNotification), those are plain Kotlin with no Room or Android in them,
// so data using them does not tie anything to a screen, same as the ViewModels using them
class BookingRepository(
    private val bookingDao: BookingDao, // room, the local copy
    private val firestore: FirebaseFirestore, // the shared online copy every phone books against
    private val joinNotifier: JoinNotifier // shows "Someone joined your game" to the host, the listener below decides when
    // same layout as AuthRepository, all get passed in from PitchBookingApp, the repository does not make them
) {

    // The firestore callback below is not a coroutine so it cant call the suspend room functions straight away
    // this scope is what it launches them in, SupervisorJob means one failed write does not cancel the scope for every later write
    // the dispatcher is ONE single thread, same as Executors.newSingleThreadExecutor() in java, asCoroutineDispatcher just wraps it for coroutines
    // single thread so writes run in the order they were launched, otherwise a late insertAll could land after the deleteAll
    // on sign out and put the old bookings back in room (Dispatchers.IO is a pool of threads so it cant promise the order)
    private val roomWriteScope = CoroutineScope(
        SupervisorJob() + Executors.newSingleThreadExecutor().asCoroutineDispatcher()
    )

    // The running listener, null when there isnt one. Holding it is how we can switch it off again later.
    // ListenerRegistration is the receipt firestore gives back, calling remove() on it stops the updates
    private var bookingListener: ListenerRegistration? = null

    // Starts copying every booking in Firestore into Room, and keeps doing it live while the user is signed in.
    // This is what makes phone B see phone As booking, screens already read Room through Flow so they update by themselves
    // watches every status not just CONFIRMED, so when someone cancels the change comes in as CANCELLED and the slot frees up
    // it also tells the host when someone joins one of their games, thats why it needs the signed in userId
    // PitchBookingApp calls this when somebody signs in, safe to call twice
    fun startBookingListener(userId: String) {
        if (bookingListener != null) {
            return // already running, a second one would write every change twice
        }

        // addSnapshotListener takes a lambda that firestore calls once straight away and then again every time a booking changes
        // snapshot is what is in the collection, error is set if it could not read, for example the rules said no
        // the lambda can use userId from up here even though it runs later, kotlin keeps hold of it for us (same as a java lambda using an effectively final variable)
        bookingListener = firestore.collection("bookings").addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) {
                // return@addSnapshotListener is just kotlin for return from this lambda, a plain return would try to leave startBookingListener
                // Firestore stops a listener itself after a permission error, nothing to do here, a new sign in starts a fresh one
                return@addSnapshotListener
            }

            val changedBookings = mutableListOf<Booking>() // every booking that changed, all of these go into room
            val modifiedBookings = mutableListOf<Booking>() // only the ones that were already there and got edited, these might be a join
            // documentChanges is ONLY what changed since last time, the first call has every doc as ADDED, later calls just the ones that changed
            // so we never rewrite the whole table for one booking, that is the performance point of using it
            for (change in snapshot.documentChanges) {
                try {
                    // toObject builds a Booking from the doc using the empty constructor, this is why every field has a default
                    val booking = change.document.toObject(Booking::class.java)
                    // a Booking with a blank id means the fields did not get filled in, so it is skipped rather than saved as a junk row
                    if (booking.id.isNotBlank()) {
                        changedBookings.add(booking)
                        // change.type is an enum firestore gives us, ADDED, MODIFIED or REMOVED
                        // a join is an update to a game that already exists so it always comes in as MODIFIED
                        // ADDED is left out on purpose, the first call after opening the app is all ADDED and we dont want a pile of old joins popping up
                        if (change.type == DocumentChange.Type.MODIFIED) {
                            modifiedBookings.add(booking)
                        }
                    }
                } catch (e: RuntimeException) {
                    // toObject throws if a doc has something we cant read, for example a status that is not in BookingStatus
                    // skipped so one bad doc cant crash the app for everyone
                }
            }

            if (changedBookings.isNotEmpty()) {
                // launch gives the list to the single writer thread, the order of the launches is the order of the writes
                roomWriteScope.launch {
                    // has to look at the OLD rows before insertAll replaces them, otherwise there is nothing to compare the player count with
                    val joinedGames = mutableListOf<Booking>()
                    for (booking in modifiedBookings) {
                        val before = bookingDao.getBookingById(booking.id) // null if room never had it
                        // the rule lives in util so it has its own unit tests, this just asks it
                        if (JoinNotification.shouldNotify(before = before, after = booking, userId = userId)) {
                            joinedGames.add(booking)
                        }
                    }

                    bookingDao.insertAll(changedBookings)

                    // after the insert so if the host taps the notification the app already shows the new spots
                    for (game in joinedGames) {
                        joinNotifier.showJoined(game)
                    }
                }
            }
        }
    }

    // Stops the listener and empties the cached bookings. PitchBookingApp calls this on sign out.
    // so the next person to sign in on this phone does not see the last persons bookings
    fun stopBookingListenerAndClear() {
        bookingListener?.remove() // safe call, does nothing if there was no listener
        bookingListener = null
        // goes through the same single thread as the inserts, so it always runs AFTER any insert that was launched before it
        roomWriteScope.launch {
            bookingDao.deleteAll()
        }
    }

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
    // An open game is cancelled for everyone in it, the whole doc goes to CANCELLED.
    // the other players in the game are not told, only one notification exists (the join one, 22 Nov cut) and the cancel dialog
    // already warns the host they lose their place (cancel_confirm_text_open)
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
            // Log.w is the same Android call as in java, w is warning. It writes a line to Logcat in Android Studio
            // first thing is a tag to search for, then a message, then the exception so the full error shows up there
            // never shows to the user and never has a password or email in it, only the error
            Log.w("BookingRepository", "Cancel failed", e)
            return false
        }
    }

    // Saves a change made from My Bookings, built by BookingChanges.changedBooking. Gives back a BookingResult like booking does.
    // Two kinds of change:
    // same id, the date and time didn't change so only the open game fields are updated (private made open)
    // new id, the booking moved, so in one transaction the new slot is booked and the old one set to MOVED.
    // Both happen or neither does, so the user never ends up with two bookings or none
    // same shape as createBookingOnline, the transaction works out the result and room only changes after firestore said yes
    suspend fun changeBookingOnline(old: Booking, changed: Booking): BookingResult {
        val oldRef = firestore.collection("bookings").document(old.id)
        val newRef = firestore.collection("bookings").document(changed.id)
        val moved = changed.id != old.id

        try {
            // this time the lambda gives back a BookingResult not a Boolean, because there are three ways it can end
            // Success, SlotTaken or BookingChanged, whatever the last line of the lambda is becomes the result
            val result: BookingResult = firestore.runTransaction { transaction ->
                // firestore wants every read in a transaction done before any write, so both reads are up here
                val oldDoc = transaction.get(oldRef)
                // toObject builds a Booking from the doc, same as the listener does. null if the doc isnt there
                val oldOnline = oldDoc.toObject(Booking::class.java)
                // only read the new slot if the booking moved, otherwise its the same doc as the old one
                val newSlotTaken = moved &&
                    transaction.get(newRef).getString("status") == BookingStatus.CONFIRMED.name

                if (oldOnline == null || oldOnline.status != BookingStatus.CONFIRMED || oldOnline.playerIds.size > 1) {
                    // Firestore is the real copy and it doesnt match what this phone showed, it was cancelled on another phone
                    // or someone joined since (canEdit on the phone only saw the room copy), so nothing is written
                    BookingResult.BookingChanged
                } else if (newSlotTaken) {
                    BookingResult.SlotTaken // someone else has the new slot, nothing is written so the old booking stays
                } else if (!moved) {
                    // update takes a map of field name to its new value, so only these three fields change and the rest of the doc stays
                    // same mutableMapOf and map[key] = value as namesById in BookingLists, just Any as the value type because the fields are a Boolean and two Ints
                    // the rules only let the host change these three, and only from private to open
                    val openGameFields = mutableMapOf<String, Any>()
                    openGameFields["openGame"] = changed.openGame
                    openGameFields["totalSpots"] = changed.totalSpots
                    openGameFields["filledSpots"] = changed.filledSpots
                    transaction.update(oldRef, openGameFields)
                    BookingResult.Success(changed)
                } else {
                    transaction.set(newRef, changed)
                    // MOVED not CANCELLED, so the old time doesn't show up as a cancelled booking in Past
                    transaction.update(oldRef, "status", BookingStatus.MOVED.name)
                    BookingResult.Success(changed)
                }
            }.await()

            // Room only changes once Firestore said yes, same as booking
            // it copies exactly what firestore now has, old row MOVED and the new row added, so room and firestore match
            // the listener would bring the same change in a moment later anyway, this just makes it show straight away
            if (result is BookingResult.Success) {
                if (moved) {
                    bookingDao.updateStatus(old.id, BookingStatus.MOVED)
                }
                bookingDao.insert(changed) // REPLACE, so when nothing moved this just overwrites the old row with the open game fields
            }
            return result
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return resultForError(e)
        }
    }

    // One booking from Room by its id, null if this phone does not have it. joinGame uses it for the local checks.
    suspend fun getBookingById(bookingId: String): Booking? = bookingDao.getBookingById(bookingId)

    // Joins an open game. One Firestore transaction reads the game, asks GameJoin.checkJoin if the user can join,
    // and if so adds them to playerIds and adds 1 to filledSpots, then Room is changed the same way.
    // The read and the write are in the same transaction, so if two phones go for the last spot at the same moment
    // Firestore reruns the slower one, which then sees the spots are full and gets GameFull. Same idea as createBookingOnline.
    suspend fun joinGameOnline(bookingId: String, userId: String): BookingResult {
        val bookingRef = firestore.collection("bookings").document(bookingId)

        try {
            val result: BookingResult = firestore.runTransaction { transaction ->
                // toObject builds a Booking from the doc, null if the doc is not there, same as in changeBookingOnline
                val online = transaction.get(bookingRef).toObject(Booking::class.java)
                val problem = GameJoin.checkJoin(online, userId)

                if (problem != null) {
                    problem // GameFull, AlreadyHasBooking or BookingChanged, nothing is written
                } else {
                    // !! because checkJoin gives a problem for a null game, so if there was none online is not null here
                    // kotlin cant see that itself, thats why the !! is needed
                    val joined = GameJoin.withPlayer(online!!, userId)
                    // the rules only let a joiner change these two fields, and only add themselves
                    val joinFields = mutableMapOf<String, Any>()
                    joinFields["playerIds"] = joined.playerIds
                    joinFields["filledSpots"] = joined.filledSpots
                    transaction.update(bookingRef, joinFields)
                    BookingResult.Success(joined)
                }
            }.await()

            // Room only changes once Firestore said yes, same as booking
            // the listener would bring the same change in a moment later anyway, this just makes it show straight away
            if (result is BookingResult.Success) {
                bookingDao.insert(result.booking)
            }
            return result
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return resultForError(e)
        }
    }

    // Turns a Firebase exception into the BookingResult the screen understands, same idea as resultForError in AuthRepository
    private fun resultForError(error: Exception): BookingResult {
        // shows the real reason in Logcat (search "BookingRepository"), the screen only gets a short message
        // so while testing on a phone this is where to look when a booking says Something went wrong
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
