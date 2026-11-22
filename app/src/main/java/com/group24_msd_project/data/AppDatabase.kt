package com.group24_msd_project.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// The Room database for the whole app.
// It lists the tables, plugs in the list converter and hands out the DAOs linking everything made earlier in data dir
@Database(
    entities = [Venue::class, Booking::class], // all these classes are the tables, Venue::class just means the class not the object
    version = 2, // 2 added createdAt to bookings, see MIGRATION_1_2
    exportSchema = false //stops build warning about saving files
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    // Room writes the code for these two at build time.
    abstract fun venueDao(): VenueDao
    abstract fun bookingDao(): BookingDao

    companion object {

        // Changing a table means the database version goes up, and Room needs to be told how to change
        // a phone's existing database, otherwise the app crashes on start. This adds the createdAt column to bookings,
        // old rows get 0. object : Migration(1, 2) is a one off class, like an anonymous class in java
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE bookings ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0")
            }
        }

        // The one shared copy of the database. null until the first time it is needed.
        private var instance: AppDatabase? = null

        // Returns the shared database, creating it the first time.
        // context is android object that give access to the app's files
        // synchronized mean only one thread so we dont get multiple copies of database
        fun getInstance(context: Context): AppDatabase {
            return synchronized(this) {
                val current = instance //copy shared variable into a local one that cant be changed
                if (current != null) {
                    current //if database already exists just return it, if else build one
                } else {
                    val created = Room.databaseBuilder( // Rooms db building tool, takes context, screen context that closes with screen, which class to build, name of db
                        context.applicationContext,
                        AppDatabase::class.java,
                        "pitch_booking.db"
                    ).addMigrations(MIGRATION_1_2).build()
                    instance = created //saves to shared varaible so next time current wont be null so every call after first one just returns in first if branch
                    created
                }
            }
        }
    }
}