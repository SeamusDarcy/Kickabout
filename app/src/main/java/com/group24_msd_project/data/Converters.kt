package com.group24_msd_project.data

import androidx.room.TypeConverter

// Room can only store simple values like text and numbers not List<String>.
// These two functions turn a list of strings into one piece of text and back again.
// Used for Venue.sports and Booking.playerIds.
class Converters {

    // listOf("Football", "GAA") becomes "Football,GAA"
    @TypeConverter
    fun listToText(list: List<String>): String {
        return list.joinToString(separator = ",")
    }

    // "Football,GAA" becomes listOf("Football", "GAA")
    @TypeConverter
    fun textToList(text: String): List<String> {
        // Splitting "" would give a list with one empty string in it, so handle it first
        if (text.isEmpty()) {
            return emptyList()
        }
        return text.split(",")
    }
}