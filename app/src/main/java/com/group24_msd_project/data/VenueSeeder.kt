package com.group24_msd_project.data

// Starter venues for the app. This is demo data not real we just made it up for testing purposes
// Names are made up and coordinates are approximate for each area.
object VenueSeeder {

    // Adds the starter venues, but only if the venues table is empty.
    // Safe to call on every app start.
    suspend fun seedIfEmpty(venueDao: VenueDao) {
        val venueCount = venueDao.countVenues()
        if (venueCount == 0) {
            venueDao.insertAll(starterVenues())
        }
    }

    // The 12 starter venues. A mix of indoor and outdoor so the rain switch has options.
    fun starterVenues(): List<Venue> {
        return listOf(
            Venue(
                "stoneybatter-astro",
                "Stoneybatter Astro Pitch",
                listOf("Football"),
                false,
                3.3510,
                -6.2800,
                "Stoneybatter, Dublin 7",
                9,
                22
            ),
            Venue(
                "phoenix-park-gaa",
                "Phoenix Park GAA Pitch",
                listOf("GAA"),
                false,
                3.3559,
                -6.3298,
                "Phoenix Park, Dublin 8",
                10,
                20
            ),
            Venue(
                "smithfield-courts",
                "Smithfield Outdoor Courts",
                listOf("Basketball"),
                false,
                3.3480,
                -6.2780,
                "Smithfield, Dublin 7",
                8,
                21
            ),
            Venue(
                "drumcondra-sports-hall",
                "Drumcondra Sports Hall",
                listOf("Basketball", "Badminton", "Futsal"),
                true,
                3.3702,
                -6.2560,
                "Drumcondra, Dublin 9",
                7,
                23
            ),
            Venue(
                "rathmines-tennis",
                "Rathmines Tennis Courts",
                listOf("Tennis"),
                false,
                3.3226,
                -6.2653,
                "Rathmines, Dublin 6",
                9,
                21
            ),
            Venue(
                "ranelagh-indoor",
                "Ranelagh Indoor Arena",
                listOf("Football", "Futsal"),
                true,
                3.3269,
                -6.2560,
                "Ranelagh, Dublin 6",
                9,
                23
            ),
            Venue(
                "clontarf-pitch",
                "Clontarf Seafront Pitch",
                listOf("Football"),
                false,
                3.3640,
                -6.2120,
                "Clontarf, Dublin 3",
                9,
                21
            ),
            Venue(
                "phibsborough-hall",
                "Phibsborough Community Hall",
                listOf("Badminton", "Basketball"),
                true,
                3.3600,
                -6.2740,
                "Phibsborough, Dublin 7",
                10,
                22
            ),
            Venue(
                "blanchardstown-astro",
                "Blanchardstown Astro Pitch",
                listOf("Football", "GAA"),
                false,
                3.3880,
                -6.3770,
                "Blanchardstown, Dublin 15",
                9,
                22
            ),
            Venue(
                "tallaght-tennis-dome",
                "Tallaght Tennis Dome",
                listOf("Tennis"),
                true,
                3.2890,
                -6.3730,
                "Tallaght, Dublin 24",
                8,
                22
            ),
            Venue(
                "dun-laoghaire-pitch",
                "Dún Laoghaire Seafront Pitch",
                listOf("Football"),
                false,
                3.2940,
                -6.1350,
                "Dún Laoghaire, Co. Dublin",
                9,
                21
            ),
            Venue(
                "santry-gaa",
                "Santry GAA Grounds",
                listOf("GAA"),
                false,
                3.3960,
                -6.2450,
                "Santry, Dublin 9",
                10,
                21
            )
        )
    }
}