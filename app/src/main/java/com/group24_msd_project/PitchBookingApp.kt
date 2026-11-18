package com.group24_msd_project

import android.app.Application
import com.group24_msd_project.data.AppDatabase
import com.group24_msd_project.data.BookingRepository
import com.group24_msd_project.data.LocationRepository
import com.group24_msd_project.data.VenueRepository
import com.group24_msd_project.data.VenueSeeder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Android creates this once when the app starts, before any screen. because it's added to the XML in AndroidManifest
// It gets the shared database, builds the two repositories and adds the made up starter venues if the table is empty.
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

    override fun onCreate() {
        super.onCreate()

        val database = AppDatabase.getInstance(this)

        venueRepository = VenueRepository(database.venueDao()) //creates new venueRep object passing in the venueDao from instance of database and saved it to this class
        bookingRepository = BookingRepository(database.bookingDao())
        locationRepository = LocationRepository()

        // launch used to start in background so app start isn't held up by seeding
        // CoroutineScope and Dispatcher.IO used to run the seeding on a background thread
        CoroutineScope(Dispatchers.IO).launch {
            VenueSeeder.seedIfEmpty(database.venueDao())
        }
    }
}