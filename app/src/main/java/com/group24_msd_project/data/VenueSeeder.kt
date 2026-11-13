package com.group24_msd_project.data

// Made up demo venues for the app. Names are generic and coordinates are approximate for each area.
// Named arguments are used for every field because several fields share a type,
// so a mix up like latitude and longitude would still compile without them.
object VenueSeeder {

    // Adds the starter venues, but only if the venues table is empty.
    // Safe to call on every app start.
    suspend fun seedIfEmpty(venueDao: VenueDao) {
        val venueCount = venueDao.countVenues()
        if (venueCount == 0) {
            venueDao.insertAll(starterVenues())
        }
    }

    // The 13 starter venues. Every outdoor sport also has an indoor venue, so the rain switch always has options.
    fun starterVenues(): List<Venue> {
        return listOf(
            Venue(
                id = "stoneybatter-astro",
                name = "Stoneybatter Astro Pitch",
                sports = listOf("Football"),
                indoor = false,
                latitude = 53.3510,
                longitude = -6.2800,
                address = "Stoneybatter, Dublin 7",
                openingHour = 9,
                closingHour = 22
            ),
            Venue(
                id = "phoenix-park-gaa",
                name = "Phoenix Park GAA Pitch",
                sports = listOf("GAA"),
                indoor = false,
                latitude = 53.3559,
                longitude = -6.3298,
                address = "Phoenix Park, Dublin 8",
                openingHour = 10,
                closingHour = 20
            ),
            Venue(
                id = "smithfield-courts",
                name = "Smithfield Outdoor Courts",
                sports = listOf("Basketball"),
                indoor = false,
                latitude = 53.3480,
                longitude = -6.2780,
                address = "Smithfield, Dublin 7",
                openingHour = 8,
                closingHour = 21
            ),
            Venue(
                id = "drumcondra-sports-hall",
                name = "Drumcondra Sports Hall",
                sports = listOf("Basketball", "Badminton", "Futsal"),
                indoor = true,
                latitude = 53.3702,
                longitude = -6.2560,
                address = "Drumcondra, Dublin 9",
                openingHour = 7,
                closingHour = 23
            ),
            Venue(
                id = "rathmines-tennis",
                name = "Rathmines Tennis Courts",
                sports = listOf("Tennis"),
                indoor = false,
                latitude = 53.3226,
                longitude = -6.2653,
                address = "Rathmines, Dublin 6",
                openingHour = 9,
                closingHour = 21
            ),
            Venue(
                id = "ranelagh-indoor",
                name = "Ranelagh Indoor Arena",
                sports = listOf("Football", "Futsal"),
                indoor = true,
                latitude = 53.3269,
                longitude = -6.2560,
                address = "Ranelagh, Dublin 6",
                openingHour = 9,
                closingHour = 23
            ),
            Venue(
                id = "clontarf-pitch",
                name = "Clontarf Seafront Pitch",
                sports = listOf("Football"),
                indoor = false,
                latitude = 53.3640,
                longitude = -6.2120,
                address = "Clontarf, Dublin 3",
                openingHour = 9,
                closingHour = 21
            ),
            Venue(
                id = "phibsborough-hall",
                name = "Phibsborough Community Hall",
                sports = listOf("Badminton", "Basketball"),
                indoor = true,
                latitude = 53.3600,
                longitude = -6.2740,
                address = "Phibsborough, Dublin 7",
                openingHour = 10,
                closingHour = 22
            ),
            Venue(
                id = "blanchardstown-astro",
                name = "Blanchardstown Astro Pitch",
                sports = listOf("Football", "GAA"),
                indoor = false,
                latitude = 53.3880,
                longitude = -6.3770,
                address = "Blanchardstown, Dublin 15",
                openingHour = 9,
                closingHour = 22
            ),
            Venue(
                id = "tallaght-tennis-dome",
                name = "Tallaght Tennis Dome",
                sports = listOf("Tennis"),
                indoor = true,
                latitude = 53.2890,
                longitude = -6.3730,
                address = "Tallaght, Dublin 24",
                openingHour = 8,
                closingHour = 22
            ),
            Venue(
                id = "dun-laoghaire-pitch",
                name = "Dún Laoghaire Seafront Pitch",
                sports = listOf("Football"),
                indoor = false,
                latitude = 53.2940,
                longitude = -6.1350,
                address = "Dún Laoghaire, Co. Dublin",
                openingHour = 9,
                closingHour = 21
            ),
            Venue(
                id = "santry-gaa",
                name = "Santry GAA Grounds",
                sports = listOf("GAA"),
                indoor = false,
                latitude = 53.3960,
                longitude = -6.2450,
                address = "Santry, Dublin 9",
                openingHour = 10,
                closingHour = 21
            ),
            // The indoor option for GAA as a backup for rainy day gaa
            Venue(
                id = "finglas-indoor-dome",
                name = "Finglas Indoor Sports Dome",
                sports = listOf("GAA", "Football"),
                indoor = true,
                latitude = 53.3900,
                longitude = -6.2980,
                address = "Finglas, Dublin 11",
                openingHour = 8,
                closingHour = 22
            )
        )
    }
}