package com.group24_msd_project

import android.app.Application
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.group24_msd_project.data.AppDatabase
import com.group24_msd_project.data.AuthRepository
import com.group24_msd_project.data.BookingRepository
import com.group24_msd_project.data.JoinNotifier
import com.group24_msd_project.data.LocationRepository
import com.group24_msd_project.data.MapFilters
import com.group24_msd_project.data.ThemeSettings
import com.group24_msd_project.data.VenueRepository
import com.group24_msd_project.data.VenueSeeder
import com.group24_msd_project.data.WeatherRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Android creates this once when the app starts, before any screen. because it's added to the XML in AndroidManifest
// It gets the shared database, builds the venue, booking, location, auth and weather repositories, the shared MapFilters,
// ThemeSettings and the JoinNotifier, and adds the made up starter venues if the table is empty.
class PitchBookingApp : Application() {

    // Screens and ViewModels read these. Only this class can set them.
    // lateinit is a field with no value yet but will be filled before anything reads it
    // private set means only this class can assign it, any class can read
    lateinit var venueRepository: VenueRepository
        private set
    lateinit var bookingRepository: BookingRepository
        private set
    // The one shared copy of the user's position, so every tab's ViewModel sees the same value
    lateinit var locationRepository: LocationRepository
        private set
    // The one shared copy of the map filters, so the map and the View all list show the same venues
    lateinit var mapFilters: MapFilters
        private set
    // The one shared copy that talks to Firebase for sign up and sign in, AuthViewModel reaches it through here
    lateinit var authRepository: AuthRepository
        private set
    // The saved light / dark mode choice, MainActivity reads it and the Settings screen changes it
    lateinit var themeSettings: ThemeSettings
        private set
    // The one shared copy that asks Open-Meteo for the rain forecast, VenueDetailViewModel reaches it through here
    lateinit var weatherRepository: WeatherRepository
        private set

    override fun onCreate() {
        super.onCreate()

        val database = AppDatabase.getInstance(this)

        // getInstance() gives the one shared Firebase object, same singleton idea as AppDatabase.getInstance
        // got once here and handed to both repositories that need it, they do not make it themselves
        val firestore = FirebaseFirestore.getInstance()

        venueRepository = VenueRepository(database.venueDao()) //creates new venueRep object passing in the venueDao from instance of database and saved it to this class
        // the join notification, the channel has to exist before the first notification so it is made here at app start
        val joinNotifier = JoinNotifier(this)
        joinNotifier.createChannel()

        // bookings need room for the local copy, firestore for the shared online copy and the notifier to tell the host about joins
        bookingRepository = BookingRepository(database.bookingDao(), firestore, joinNotifier)
        locationRepository = LocationRepository()
        mapFilters = MapFilters()
        themeSettings = ThemeSettings(this)
        weatherRepository = WeatherRepository() // no key and nothing to pass in, so it is just made
        val firebaseAuth = FirebaseAuth.getInstance()
        authRepository = AuthRepository(firebaseAuth, firestore)

        // AuthStateListener is firebases way of telling us whenever the signed in user changes, lambda gets called with the auth object
        // it runs once straight away when its added (so after an app restart with a remembered user we still start the booking listener)
        // and again on every sign in, sign up and sign out, wherever in the app they happen, so Settings and the auth screens need no changes
        // very similar to a login success handler and a logout handler in spring security but all in one
        // never removed on purpose, the Application object lives as long as the app does
        firebaseAuth.addAuthStateListener { auth ->
            // copied into a local val first so kotlin can smart cast it, auth.currentUser could change between the check and the use
            // so kotlin wont smart cast it straight, a local val cant change so after the null check user is a plain FirebaseUser
            val user = auth.currentUser
            if (user != null) {
                // signed in, start copying every booking into room, the uid is so the listener knows which games are this users
                bookingRepository.startBookingListener(user.uid)
            } else {
                bookingRepository.stopBookingListenerAndClear() // signed out (or never signed in), stop and empty room
            }
        }

        // launch used to start in background so app start isn't held up by seeding
        // CoroutineScope and Dispatcher.IO used to run the seeding on a background thread
        CoroutineScope(Dispatchers.IO).launch {
            VenueSeeder.seedIfEmpty(database.venueDao())
        }
    }
}