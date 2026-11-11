package com.group24_msd_project.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Room data class for bookable pitch / court that user will see on map and be able to book, stored locally in Room as the offline cache
Note very similar layout to JPA in springboot */
// Every field has a default value so Firestore can build a Venue from a document later.
@Entity(tableName = "venues")
data class Venue(
    @PrimaryKey val id: String = "", //String as key to match firestore
    val name: String = "",
    val sports: List<String> = emptyList(), // list for type of sports allowed here e.g (basketball, football)
    val indoor: Boolean = false,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val address: String = "",
    val openingHour: Int = 0, // 24-hour clock system
    val closingHour: Int = 0 // 22 means the last slot is 21:00 to 22:00
)