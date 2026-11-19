package com.group24_msd_project.util

import com.group24_msd_project.data.Venue
import com.group24_msd_project.data.VenueWithDistance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// Tests for the map filter sheet rules, one test per rule and its boundary
class VenueFiltersTest {

    // same three venues as VenueRankingTest so its easy to compare
    private val nearFootball = Venue(id = "near-football", sports = listOf("Football"))
    private val midBasketball = Venue(id = "mid-basketball", sports = listOf("Basketball", "Badminton"))
    private val farFootball = Venue(id = "far-football", sports = listOf("Football", "Futsal"))

    // not in A to Z order on purpose so the allSports test proves the sort actually happened
    private val allVenues = listOf(farFootball, nearFootball, midBasketball)

    // filterBySports

    @Test
    fun sportsNull_keepsEveryVenue() {
        // null is the untouched checkboxes case so nothing should be removed
        assertEquals(allVenues, VenueFilters.filterBySports(allVenues, null))
    }

    @Test
    fun severalTickedSports_keepsVenuesWithAnyOfThem() {
        // both venues only match through their second sport, so this also proves every sport on a venue is checked
        // setOf makes a Set, like Set.of in java
        val result = VenueFilters.filterBySports(allVenues, setOf("Badminton", "Futsal"))
        assertEquals(listOf(farFootball, midBasketball), result)
    }

    @Test
    fun emptySet_givesEmptyList() {
        // user unticked everything so no venue should be left
        assertTrue(VenueFilters.filterBySports(allVenues, emptySet()).isEmpty())
    }

    // filterByDistance

    @Test
    fun noLimit_keepsEveryVenue() {
        val items = listOf(VenueWithDistance(venue = farFootball, distanceMetres = 50000.0))
        assertEquals(items, VenueFilters.filterByDistance(items, null))
    }

    @Test
    fun exactlyOnTheLimit_isKept_andJustOver_isRemoved() {
        // the boundary test, 1000 is inside the 1000 metre limit and 1000.1 is not
        val onLimit = VenueWithDistance(venue = nearFootball, distanceMetres = 1000.0)
        val justOver = VenueWithDistance(venue = farFootball, distanceMetres = 1000.1)

        val result = VenueFilters.filterByDistance(listOf(onLimit, justOver), 1000.0)

        assertEquals(listOf(onLimit), result)
    }

    @Test
    fun unknownDistance_isKept() {
        // null distance means location is off, the venue has to stay or the map would be empty
        val noDistance = VenueWithDistance(venue = midBasketball, distanceMetres = null)
        assertEquals(listOf(noDistance), VenueFilters.filterByDistance(listOf(noDistance), 1000.0))
    }

    // allSports

    @Test
    fun allSports_eachSportOnce_inAToZOrder() {
        // Football is at two venues but should only show up once
        assertEquals(
            listOf("Badminton", "Basketball", "Football", "Futsal"),
            VenueFilters.allSports(allVenues)
        )
    }
}
