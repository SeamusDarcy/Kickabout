**Status labels:** [Not started], [In progress], [Done], [Cut]

## Seamus

- [Done] Room: entities, DAOs and the database, holding the offline cache of venues and bookings
- [Done] Firestore: booking listener into Room, instant join with the transaction that stops overfilling
- [Done] Auth: email and password sign up, sign in and sign out, username check, password reset, with the Forgot password link on Login
- [Done] Booking validation: no double booking, no clashing bookings for one user
- [Done] Ranking for venues and open games
- [Done] Open Games leaves out the games the signed in user hosts or has joined
- [Done] My Bookings and change booking backend: My Bookings reads Room, cancel, move a booking, make a private game open (device checks to do)
- [Done] Quick Book suggestion (last booking a week on, or the nearest free slot), one Quick Book button by the map search bar opens the booking form filled in (phone tests to do)
- [In progress] Weather: Open-Meteo rain line at the picked hour (no key), the rain decision and the quiet failure path (backend and the rain line on Venue Detail done, phone test to do)
- [Done] firestore.rules
- [Cut] Play habits calculation
- [Not started] Performance measures for Room and Firestore
- [Done] Username for the Settings screen, read from the user's document and shown at the top of Settings
- [Done] A flag so the venue screen can tell an unknown venue from one that is still loading
- [Done] Tidy the theme settings files into the backend style
## Jonah

- [Done] All screens: Sign In, Sign Up, Map, View all, Venue Detail (also the booking screen, Booking and Confirmation merged into it), Open Games, My Bookings with the Edit booking sheet, Settings
- [Cut] Game Detail, not needed once joining became one tap from the Open Games card
- [Cut] Friends screen, cut with friends
- [Done] The map itself, with GPS location and markers
- [Done] Navigation between screens, passing IDs
- [Done] Theme and dark mode, with System, Light and Dark in Settings
- [Done] Accessibility: content descriptions, View all as a text version of the map
- [Cut] NFC friend adding, the second sensor is the accelerometer shake (Seamus)
- [In progress] Loading, empty and error composables done, Sign In and Sign Up scroll in landscape, landscape checks on a phone to do
- [Done] Stable keys in every LazyColumn (the app has no LazyRow)
- [Cut] Play habits card layout
- [Not started] Wireframes
## Both

- [In progress] Notifications (one: someone joined your game, to the host), code done, device test open
- [In progress] Testing
- [Done] Documentation entries, every Kotlin file has its section 4 entry in the design doc
- [In progress] Continuous commits from the first week to the last