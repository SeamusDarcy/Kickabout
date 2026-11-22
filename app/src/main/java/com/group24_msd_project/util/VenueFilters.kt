package com.group24_msd_project.util

import com.group24_msd_project.data.Venue
import com.group24_msd_project.data.VenueWithDistance

// The filter rules for the map filter sheet, ticked sports and max distance
// replaces the map logic Jonah wrote in viewmodel with same features
// moved here out of the viewmodel so its plain kotlin with no room or android and can be unit tested like VenueRanking
// object again so theres only ever one of it, same as a class full of static methods in java
object VenueFilters {

    // keeps the venues that offer at least one of the ticked sports
    // sports is a HashSet which is just a list with no duplicates, same as HashSet in java
    // null means the user hasnt touched the checkboxes yet so every sport counts as ticked and nothing gets removed
    // an empty set means they unticked everything so nothing is kept
    fun filterBySports(venues: List<Venue>, sports: Set<String>?): List<Venue> {
        if (sports == null) {
            return venues // nothing to filter on so just give back the full list
        }
        val result = mutableListOf<Venue>()
        for (venue in venues) {
            // any is true if at least one of the venues sports is in the ticked set, like anyMatch on a java stream
            // in is just kotlin syntax for sports.contains(sport)
            val offersATickedSport = venue.sports.any { sport -> sport in sports }
            if (offersATickedSport) {
                result.add(venue)
            }
        }
        return result
    }

    // keeps the venues that are close enough
    // maxMetres null means no limit, the viewmodel sends null when the slider is at the top (any distance)
    // takes metres not km so this file doesnt need to know about MAX_DISTANCE_KM in the viewmodel
    fun filterByDistance(items: List<VenueWithDistance>, maxMetres: Double?): List<VenueWithDistance> {
        if (maxMetres == null) {
            return items
        }
        val result = mutableListOf<VenueWithDistance>()
        for (item in items) {
            val distance = item.distanceMetres
            // distance null means we dont know where the user is, keep it otherwise every venue would vanish when location is off
            // <= so a venue exactly on the limit still counts as inside it
            if (distance == null || distance <= maxMetres) {
                result.add(item)
            }
        }
        return result
    }

    // every sport offered by at least one venue, each one only once and A to Z, used for the filter checkboxes to list all sports
    // flatMap turns the list of sports lists into one long list, distinct drops the duplicates, sorted puts it A to Z
    // same as stream().flatMap().distinct().sorted() in java
    //flatMap is just like a normal map, but it returns everything it goes through together in one return list
    fun allSports(venues: List<Venue>): List<String> {
        return venues.flatMap { venue -> venue.sports }.distinct().sorted()
    }

    // keeps the venues whose name, address or any of its sports has the search text in it, ignoring capitals
    // blank search means the user hasn't typed anything so every venue is kept
    // search bar text is shared through MapFilters so the map and the View all list search the same thing
    fun filterBySearch(venues: List<Venue>, search: String): List<Venue> {
        // trim drops spaces at the start and end, same as trim() in java, so a stray space doesn't hide everything
        val text = search.trim()
        if (text.isEmpty()) {
            return venues
        }
        val result = mutableListOf<Venue>()
        for (venue in venues) {
            if (matchesSearch(venue, text)) {
                result.add(venue)
            }
        }
        return result
    }

    // True if the venues name, address or one of its sports has the text in it
    // ignoreCase = true is like equalsIgnoreCase in java but for contains, so "astro" finds "Astro"
    private fun matchesSearch(venue: Venue, text: String): Boolean {
        if (venue.name.contains(text, ignoreCase = true)) {
            return true
        }
        if (venue.address.contains(text, ignoreCase = true)) {
            return true
        }
        // check each sport, stops at the first one that matches
        for (sport in venue.sports) {
            if (sport.contains(text, ignoreCase = true)) {
                return true
            }
        }
        return false // nothing matched
    }
}
