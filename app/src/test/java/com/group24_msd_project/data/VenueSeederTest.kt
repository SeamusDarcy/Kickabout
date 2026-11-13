package com.group24_msd_project.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Checks the starter venue data for mistakes.
class VenueSeederTest {

    private val venues = VenueSeeder.starterVenues()

    @Test
    fun hasBetweenTenAndFifteenVenues() {
        assertTrue(venues.size >= 10 && venues.size <= 15)
    }

    @Test
    fun allIdsAreUnique() {
        val seenIds = mutableSetOf<String>()
        for (venue in venues) {
            val isNew = seenIds.add(venue.id)
            assertTrue("Duplicate id: ${venue.id}", isNew)
        }
    }

    @Test
    fun openingHoursAreValid() {
        for (venue in venues) {
            assertTrue("Bad opening hour: ${venue.id}", venue.openingHour >= 0)
            assertTrue("Bad closing hour: ${venue.id}", venue.closingHour <= 24)
            assertTrue("Opens after it closes: ${venue.id}", venue.openingHour < venue.closingHour)
        }
    }

    @Test
    fun everyVenueHasSportsWithoutCommas() {
        for (venue in venues) {
            assertTrue("No sports: ${venue.id}", venue.sports.isNotEmpty())
            for (sport in venue.sports) {
                assertFalse("Comma in sport name: $sport", sport.contains(","))
            }
        }
    }

    @Test
    fun everyVenueIsInTheDublinArea() {
        for (venue in venues) {
            assertTrue("Latitude outside Dublin: ${venue.id}", venue.latitude > 53.2 && venue.latitude < 53.45)
            assertTrue("Longitude outside Dublin: ${venue.id}", venue.longitude > -6.5 && venue.longitude < -6.0)
        }
    }

    // The rain switch moves an outdoor booking to an indoor venue for the same sport,
    // so every sport played outdoors must also be played somewhere indoors.
    @Test
    fun everyOutdoorSportHasAnIndoorVenue() {
        // First collect every sport that has at least one indoor venue
        val indoorSports = mutableSetOf<String>()
        for (venue in venues) {
            if (venue.indoor) {
                indoorSports.addAll(venue.sports)
            }
        }

        // Then check each outdoor venue's sports against that set
        for (venue in venues) {
            if (!venue.indoor) {
                for (sport in venue.sports) {
                    assertTrue("No indoor venue for $sport", indoorSports.contains(sport))
                }
            }
        }
    }
}