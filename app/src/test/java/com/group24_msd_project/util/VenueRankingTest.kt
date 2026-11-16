package com.group24_msd_project.util

import com.group24_msd_project.data.Venue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// Tests for the venue filters, the distance formula and the nearest first ranking.
class VenueRankingTest {

    // Pretend the user stands here. Every test venue is straight north of this point,
    // so a bigger latitude means further away.
    private val userLatitude = 53.35
    private val userLongitude = -6.26

    private val nearFootball = Venue(id = "near-football", sports = listOf("Football"), indoor = false, latitude = 53.351, longitude = -6.26)
    private val midBasketball = Venue(id = "mid-basketball", sports = listOf("Basketball", "Badminton"), indoor = true, latitude = 53.36, longitude = -6.26)
    private val farFootball = Venue(id = "far-football", sports = listOf("Football", "Futsal"), indoor = true, latitude = 53.40, longitude = -6.26)

    // Given in the wrong order on purpose, so a sort that did nothing would fail the tests
    private val allVenues = listOf(farFootball, nearFootball, midBasketball)

    // distanceInMetres

    @Test
    fun samePoint_distanceIsZero() {
        assertEquals(0.0, VenueRanking.distanceInMetres(53.35, -6.26, 53.35, -6.26), 0.001)
    }

    @Test
    fun oneDegreeOfLatitude_isAbout111Kilometres() {
        // One degree of latitude is about 111.2 km anywhere on Earth
        val distance = VenueRanking.distanceInMetres(53.0, -6.26, 54.0, -6.26)
        assertEquals(111195.0, distance, 100.0)
    }

    @Test
    fun distance_isTheSameInBothDirections() {
        val there = VenueRanking.distanceInMetres(53.35, -6.26, 53.40, -6.20)
        val back = VenueRanking.distanceInMetres(53.40, -6.20, 53.35, -6.26)
        assertEquals(there, back, 0.001)
    }

    // filterVenues

    @Test
    fun noFilters_keepsEveryVenue() {
        assertEquals(allVenues, VenueRanking.filterVenues(allVenues, null, null))
    }

    @Test
    fun sportFilter_keepsOnlyVenuesWithThatSport() {
        val result = VenueRanking.filterVenues(allVenues, "Football", null)
        assertEquals(listOf(farFootball, nearFootball), result)
    }

    @Test
    fun sportFilter_matchesAVenueThatOffersSeveralSports() {
        // Badminton is the second sport listed at midBasketball
        val result = VenueRanking.filterVenues(allVenues, "Badminton", null)
        assertEquals(listOf(midBasketball), result)
    }

    @Test
    fun indoorTrue_keepsOnlyIndoorVenues() {
        val result = VenueRanking.filterVenues(allVenues, null, true)
        assertEquals(listOf(farFootball, midBasketball), result)
    }

    @Test
    fun indoorFalse_keepsOnlyOutdoorVenues() {
        val result = VenueRanking.filterVenues(allVenues, null, false)
        assertEquals(listOf(nearFootball), result)
    }

    @Test
    fun sportAndIndoorTogether_bothMustMatch() {
        val result = VenueRanking.filterVenues(allVenues, "Football", true)
        assertEquals(listOf(farFootball), result)
    }

    @Test
    fun sportNobodyOffers_givesEmptyList() {
        assertTrue(VenueRanking.filterVenues(allVenues, "Tennis", null).isEmpty())
    }

    // rankVenues

    @Test
    fun rankVenues_nearestFirst() {
        val result = VenueRanking.rankVenues(allVenues, null, null, userLatitude, userLongitude)
        assertEquals(listOf(nearFootball, midBasketball, farFootball), result.map { it.venue })
    }

    @Test
    fun rankVenues_distancesGrowDownTheList() {
        val result = VenueRanking.rankVenues(allVenues, null, null, userLatitude, userLongitude)
        assertTrue(result[0].distanceMetres!! < result[1].distanceMetres!!)
        assertTrue(result[1].distanceMetres!! < result[2].distanceMetres!!)
    }

    @Test
    fun rankVenues_storesTheRealDistance() {
        // 0.001 degrees of latitude is about 111 metres
        val result = VenueRanking.rankVenues(allVenues, null, null, userLatitude, userLongitude)
        assertEquals(111.2, result[0].distanceMetres!!, 1.0)
    }

    @Test
    fun rankVenues_filtersBeforeRanking() {
        val result = VenueRanking.rankVenues(allVenues, "Football", null, userLatitude, userLongitude)
        assertEquals(listOf(nearFootball, farFootball), result.map { it.venue })
    }

    @Test
    fun rankVenues_sameDistance_keepsTheOrderGiven() {
        val first = Venue(id = "first", latitude = 53.36, longitude = -6.26)
        val second = Venue(id = "second", latitude = 53.36, longitude = -6.26)

        val result = VenueRanking.rankVenues(listOf(first, second), null, null, userLatitude, userLongitude)

        assertEquals(listOf(first, second), result.map { it.venue })
    }

    @Test
    fun rankVenues_noVenues_givesEmptyList() {
        assertTrue(VenueRanking.rankVenues(emptyList(), null, null, userLatitude, userLongitude).isEmpty())
    }
}
