# Kickabout
By Jonah Cran and Seamus D'Arcy, Group 24, Mobile Software Development, TU Dublin

Kickabout is an Android app for booking sports pitches and courts around Dublin. Venues are shown on a map, free hours can be booked in a couple of taps, and a host can open a booking so other players can join it.

## Features
- Map of every venue, with sport and distance filters, search, and View all as a text list
- Booking on Venue Detail, with taken hours greyed out live on every phone
- Quick Book, one suggested free slot, from the map button or by shaking the phone
- Open Games, join a free spot in one tap without the game overfilling
- My Bookings, with Upcoming and Past, and change or cancel for the host
- A rain warning for outdoor venues at the picked hour (Open-Meteo)
- A notification to the host when someone joins their game
- Light and dark mode, English and Irish

## Built with
Kotlin, Jetpack Compose, Room, Firebase Auth and Firestore, Google Maps for Compose. Minimum SDK 24.

## Running it
Two files are git ignored because they hold keys, and are shared privately:
1. `app/google-services.json` from the Firebase project
2. `MAPS_API_KEY=...` in `local.properties` in the project root

Then open the project in Android Studio and run the `app` configuration. Unit tests are in `app/src/test`, and run with `./gradlew test`.

## Documentation
- [Design document](docs/Kickabout_Design_Document.pdf)
- [Plan and status](docs/plan.md)
- Firestore security rules: [firestore.rules](firestore.rules)
