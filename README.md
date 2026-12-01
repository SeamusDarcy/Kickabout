# Kickabout
By Seamus D'Arcy and Jonah Cran, Group 24, Mobile Software Development, TU Dublin

Kickabout is an Android app for booking sports pitches and courts around Dublin. Venues are shown on a map, free hours can be booked in a couple of taps, and a host can open a booking so other players can join it.

**Built with:** Kotlin, Jetpack Compose, Room, Firebase Auth and Firestore, Google Maps for Compose. Minimum SDK 24.

<p>
  <img src="docs/images/map-screenshot.png" width="200" alt="Map of venues">
  <img src="docs/images/venue-detail-screenshot.png" width="200" alt="Booking a time at a venue">
  <img src="docs/images/open-games-screenshot.png" width="200" alt="List of open games">
  <img src="docs/images/my-bookings-screenshot.png" width="200" alt="My Bookings">
</p>

## Features
- **Map:** every venue, with sport and distance filters, search, and View all as a text list
- **Booking:** taken hours are greyed out live on every phone
- **Quick Book:** suggests one free slot, from the map button or by shaking the phone
- **Open Games:** join a free spot in one tap without the game overfilling
- **My Bookings:** upcoming and past bookings, with change and cancel for the host
- **Rain warning:** for outdoor venues at the picked hour, using Open-Meteo
- **Notifications:** the host is told when someone joins their game
- **Accessibility and style:** content descriptions, light and dark mode, English and Irish

## Who built what
**Seamus D'Arcy**
- Room database, Firestore and Firestore security rules
- Authentication
- Booking validation and ranking
- Quick Book, including the shake sensor
- Weather API

**Jonah Cran**
- Screens, including My Bookings with cancel and change booking
- Map and navigation
- Theme and accessibility

Testing, notifications and documentation were shared.

## Running it
Two files are git ignored because they hold keys, and are shared privately:
1. `app/google-services.json` from the Firebase project
2. `MAPS_API_KEY=...` in `local.properties` in the project root

Then open the project in Android Studio and run the `app` configuration. Unit tests are in `app/src/test`, and run with `./gradlew test`.

## Documentation
- [Design document](docs/Kickabout_Design_Document.pdf)
- [Firestore security rules](firestore.rules)
