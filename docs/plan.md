**Status labels:** [Not started], [In progress], [Done], [Cut]

## Seamus

- [In progress] Room: entities, DAOs and the database, holding the offline cache of venues and bookings
- [In progress] Firestore: booking listener into Room (done), instant join with the transaction that stops overfilling (to do)
- [In progress] Auth: email and password sign up, sign in and sign out, username check, password reset (backend done, Jonah's Forgot password link and text to do)
- [In progress] Booking validation: no double booking, no clashing bookings for one user
- [Done] Ranking for venues and open games
- [Done] Open Games leaves out the games the signed in user hosts or has joined
- [Done] My Bookings and change booking backend: My Bookings reads Room, cancel, move a booking, make a private game open (device checks to do)
- [Done] Quick Book suggestion (last booking a week on, or the nearest free slot), one Quick Book button by the map search bar opens the booking form filled in (phone tests to do)
- [In progress] Weather: Open-Meteo rain line at the picked hour (no key), the rain decision and the quiet failure path (backend done, Jonah's rain line text and phone test to do)
- [In progress] firestore.rules
- [Cut] Play habits calculation
- [Not started] Performance measures for Room and Firestore
- [Done] Username for the Settings screen, read from the user's document
- [Not started] A flag so the venue screen can tell an unknown venue from one that is still loading
- [Done] Tidy the theme settings files into the backend style
## Jonah

- [Not started] All screens: Map, Venue Detail (also the booking screen, Booking and Confirmation merged into it), Open Bookings, Game Detail, My Bookings, Friends, Settings
- [Not started] The map itself, with GPS location and markers
- [Not started] Navigation between screens, passing IDs
- [Not started] Theme and dark mode
- [Not started] Accessibility
- [Not started] NFC friend adding, or the backup sensor
- [Not started] Loading, empty and error composables, and landscape checks
- [Not started] Stable keys in every LazyColumn and LazyRow
- [Not started] Play habits card layout
- [Not started] Wireframes
## Both

- [In progress] Notifications (one: someone joined your game, to the host), code done, device test open
- [In progress] Testing
- [Not started] Documentation entries as each file is finished
- [In progress] Continuous commits from the first week to the last