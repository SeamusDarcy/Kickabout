package com.group24_msd_project

import android.app.Application
import com.group24_msd_project.data.AppDatabase
import com.group24_msd_project.data.VenueSeeder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Android creates this once when the app starts, before any screen. because it's added to the XML in AndroidManifest
// It gets the shared database and adds the made up starter venues if the table is empty.
class PitchBookingApp : Application() {

    override fun onCreate() {
        super.onCreate()

        val database = AppDatabase.getInstance(this)

        // gets database from database class
        // launch used to start in background so app start isn't held up by seeding
        // CoroutineScope and Dispatcher.IO used to run the seeding on a background thread
        CoroutineScope(Dispatchers.IO).launch {
            VenueSeeder.seedIfEmpty(database.venueDao())
        }
    }
}