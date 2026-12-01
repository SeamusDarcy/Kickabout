# Design Document: Pitch and Court Booking App

Jonah Cran and Seamus D'Arcy, Group 24
Mobile Software Development, TU Dublin, December 2026

_Rules for this file: short sentences, plain English, no instructions on how to use the app, no large code blocks (2 to 3 line snippets only). Every function in the code gets one line in section 4._

---

## 1. Overview

_Earns marks for Novelty (10%) and Usefulness (15%). Must match Milestone 1._

Kickabout is an Android app for booking sports pitches and courts around Dublin. Today a player checks several venue websites one at a time, cannot easily see which venues are close by, and once a slot is booked, filling the last few spots means messaging people. Kickabout puts every venue on one map, shows which hours are free, and lets a host open a booking so other players can join it.

**Objectives**
- Quick booking: Quick Book suggests one free slot, the user's last booking a week on or the nearest free hour, so a booking takes two taps.
- Map: every venue on a map around the user, filtered by sport and distance, with View all as a text list of the same venues.
- Open games: a host can open a booking to other players, and anyone can take a free spot in one tap without the game overfilling.
- Alerts: the host is notified when someone joins their game, and outdoor venues warn when rain is likely at the picked hour.

A player keeps the app because their most common booking, the same game next week, takes two taps, and because open games solve the problem of finding enough players. The rain warning lets them choose an indoor venue or a drier hour before they book rather than after. Taken slots grey out live on every phone, so the times shown stay up to date without a refresh.

Seamus built Room, Firestore, auth, booking validation, ranking, Quick Book, the weather API, the Firestore rules and the shake sensor. Jonah built the screens, the map, navigation, the theme, accessibility, and the My Bookings screen with cancel and change booking. Both worked on testing, notifications and documentation, and both committed throughout, see the git history in the submitted zip.

### Minimum requirements

| Requirement | How the app meets it |
|---|---|
| Navigation with shared data | Navigation Compose with two NavHosts, one for Sign In and Sign Up and one for the tabs. Venue Detail is passed the venueId, plus Quick Book's date, hour and sport as optional arguments. See 2.1. |
| Local database (Room) | Venues are seeded into Room on each phone, and every booking is copied into Room by a Firestore listener. See 3.3. |
| Multiple sensors | GPS for the map and distances, and the accelerometer for a shake that opens Quick Book. See 3.1. |
| Continuous GitHub use | Both members committed throughout, with feature branches merged into main. |
| Dark mode and accessibility | Light and dark colour sets that follow the phone, with a System, Light or Dark choice in Settings. Content descriptions on icons and markers, and View all as a text version of the map. See 2.6. |
| State management | Each screen's data is held in a ViewModel and exposed as StateFlow, so it survives rotation. Small screen state, such as which dialog or tab is open, uses rememberSaveable. |
| Notifications, security, performance | See 3.4, 3.3 and 3.2. |
| Multilanguage | English and Irish, in strings.xml and values-ga/strings.xml, with a language choice in Settings on Android 13 and later. See 2.6. |

---

## 2. UI Design

_Why the UI is designed the way it is. Most of the Documentation mark (15%) and feeds Design and User Experience (25%). Do not describe how to operate the app. Wireframes for the four main tabs, screenshots for everything._

### 2.1 Navigation

Sign In <-> Sign Up -> the main screen. Map -> Venue Detail (venueId), where every booking is made. Map -> View all -> Venue Detail. Map search bar -> View all with the cursor in its search box. Quick Book or a shake -> Venue Detail (venueId, date, hour, sport). Open Games and My Bookings have no detail screens, a game is joined from its card and a booking is changed in a sheet over My Bookings. Settings opens from the cog in the top bar. Booking and Confirmation are no longer separate screens, see 3.6.

The bottom navigation bar has three tabs, Map, Open Games and My Bookings, the three places people go most often, each one tap away. Settings is not a tab, it is a button in the top right, because it is used rarely and a fourth tab would take space from the daily screens. The Friends tab was removed on 24 November, see 3.6.

Sign In and Sign Up sit before the bottom bar. On launch the app opens on the main menu if Firebase still has a signed in user, and on Sign In otherwise. After signing in or up those screens are taken off the back stack, so Back does not return to a form, and Log out signs out of Firebase before going back to Sign In.

Quick Book opens the same Venue Detail route with three optional extras, the date, hour and sport. A plain venue tap leaves them out, so they take their empty defaults and the screen opens as normal.

View all opens from the button at the bottom of the map, or from the search bar at the top, and lists the same venues. A card's Open venue button opens Venue Detail, and Back returns to the list. The Map tab stays lit on the list and on Venue Detail, because both are reached from the map.

![Navigation diagram](images/navigation.png)

### 2.2 Map and Venue Detail

![Map wireframe](images/map-wireframe.png)
![Map screenshot](images/map-screenshot.png)
![Venue Detail screenshot](images/venue-detail-screenshot.png)

The map is the first tab because the first thing a player wants to know is what is near them. Every venue is a plain marker. Tapping one shows its name with its address and distance, and turns the button at the bottom from View all into Open venue, so opening a venue takes two deliberate taps and a stray tap on the map opens nothing. It is one button whose text changes rather than two buttons, so the main action is always in the same place, at the bottom within thumb reach. The filter button and the search bar float along the top. The filter button fills in while a filter is on, so the user can tell the map is not showing every venue. The map's search bar cannot be typed in. It opens View all with the cursor already in its search box, because the result of a search is a list of names, which reads better as a list than as markers.

On Venue Detail the times are chips that wrap onto new lines, so a whole day fits on the screen without scrolling sideways. Taken and started hours stay in their place but greyed out rather than hidden, so the day keeps its shape and the user can see how busy the venue is. The date sits in the venue card as underlined text with a pencil, beside the opening hours, because the date is picked before the time, and the date picker greys out past days.

Venue Detail is the one and only place a booking is made. The map, the View all list and Quick Book all open it, so the booking checks and the result messages live in one place. Under the venue's name, address, opening hours, sports, indoor or outdoor and distance, the booking area follows in the order the user decides: date, time, sport, open game, then Book. The times are chips so a taken or started hour is visible but cannot be tapped, and the sport is always picked so every booking records its sport. The open game switch shows the spots picker only when it is on, so a normal booking has nothing extra to fill in. Book stays disabled until a time and a sport are picked. The result shows above the booking summary, which is pinned just above the Back to map and Book buttons, so the user never leaves the screen. The page scrolls, so it also fits in landscape.

For an outdoor venue, one plain line, Rain likely at this time, shows under the time chips when the picked hour has a 60 percent or higher chance of rain. It sits right under the times because that is where the user decides the hour, so tapping another chip updates it at once. The screen only has one if, because the ViewModel already gives false for an indoor venue, no hour picked or a failed forecast. It is a warning only and never stops the user from booking.

Quick Book is one button on the right of the map's search bar, where Back to map sits on View all. It only says Quick Book, so it stays short and the search box keeps its width, and the user sees the venue, date and hour in the form it opens. It opens Venue Detail with the date, hour and sport already chosen, so booking the suggestion takes one more tap on Book, and the user can still change anything first. The button always shows. When there is no suggestion, tapping it opens a popup with one OK button saying there is no free slot to suggest and to try changing the filters, so the button never disappears and the user knows why nothing opened. Quick Book replaced an Open Recent button that was in the same place and only opened the venue of the last booking with nothing filled in. Shaking the phone while the Map is open does exactly what the button does, with a suggestion it opens Venue Detail and with none it opens the same popup. It is the same code for both, so they can never differ. It is a shortcut for when the button is out of thumb reach, and the button stays for users who cannot or do not want to shake the phone.

View all is a text version of the map, for users who would rather read a list than tap markers, and for screen readers. It shows the same filtered venues in the same order, nearest first once the position is known, each row giving the name, then the address and distance in the same words as the marker. The filters are shared with the map, so the list never shows a venue the map has filtered out. Each card has an Open venue button on the right, the same words as the map's button, so both open a venue the same way. A small bar stays at the top while the cards scroll under it, with the filter button, a search box that filters as the user types, and Back to map where Quick Book is on the map. While the venues load it shows a spinner, and if no venue matches the filters it shows the same empty message as the map.

### 2.3 Booking and Confirmation

The Booking and Confirmation screens were merged into Venue Detail, so the booking area and the success message are described in 2.2. See 3.6 for why.

### 2.4 Open Games

![Open Games wireframe](images/open-games-wireframe.png)
![Open Games screenshot](images/open-games-screenshot.png)

Each open game card has a Join button, and tapping it joins at once with no host approval, so the user is in the game with one tap. A problem shows as one line above the list, in the same words as the venue screen, because both read the same booking result: the game is full, it changed or was cancelled since the list loaded, the user already has a booking at that hour, or there is no network. A successful join shows no message. The card simply leaves the list, since the list never shows a game the user is already in, and the game appears in My Bookings. The error line is above the list rather than on the card so it stays visible when the list is long.

Open games are cards in a list, laid out like the My Bookings cards, because each game has several facts that are read together: the venue and its distance, the date and hour, the sport and how many spots are filled. They are sorted nearest first, then soonest, because a player looking for a game wants one they can get to. The list leaves out games the user hosts or has already joined, full games and games that have started, so everything on it can be joined. It does not use the map's filters, so a sport unticked on the map never hides a game. Joining is one tap with no approval step, because a host who opened a game has already said they want players, and an approval step would leave the player waiting without knowing if they can play.

### 2.5 My Bookings and Settings

![Settings screenshot](images/settings-screenshot.png)

My Bookings has two tabs, Upcoming and Past, because a user mostly wants what is coming next, and Past keeps a record that includes cancelled games. Edit and Cancel sit on the card they change. They only show to the host and only before the game starts, and Edit is also hidden once another player has joined, because moving the game would change it for someone who agreed to that time. Cancel asks first in a popup, with a stronger warning for an open game, because it cannot be undone and it cancels the game for everyone in it. Edit opens a sheet over the list with the same time chips as Venue Detail, so changing a booking looks and works like making one.

Settings shows who is signed in at the top, then the theme (System, Light or Dark) and the language (on Android 13 and later) as the same chips used for times and sports. Log out is on its own at the bottom, away from the other choices, so it is not pressed by mistake. There are no saved sport or time preferences, because Quick Book works from the user's last booking and the map's filters instead, see 3.6.

### 2.6 Common choices, dark mode, accessibility and languages

- Consistency: every list uses the same card, with the facts on the left and its buttons on the right. The main buttons are the same width on every screen and sit along the bottom, within thumb reach. Every list and Venue Detail has its own loading and empty state, see 3.4.
- Dark mode: light and dark colour sets built from one five colour palette, plus one red for errors in each mode, darker on the light background and lighter on the dark one so both stay readable. The app follows the phone by default, and Settings can force Light or Dark. The map switches to Google's dark style with the app, and in dark mode cards and sheets get a thin border, because they are the same colour as the background behind them.
- Accessibility: icons, map markers, the bottom bar tabs and the plus and minus buttons have content descriptions for TalkBack. Text uses Material's type scale, so it grows with the phone's font size setting, and buttons and checkboxes keep Material's 48dp touch targets. A sport's whole row in the filter sheet is tappable, not only the box. View all is a text version of the map for screen reader users. Errors are written out as words and shown in red, so they stand out without relying on colour alone.
- Languages: all text is in strings.xml, English by default and Irish in values-ga. Sport names are stored in English and only translated for display, so filters and bookings still match between phones in different languages. In the language picker, English and Gaeilge are each written in their own language, so a user can find theirs even if the app is in the wrong one.

![Dark mode screenshot](images/dark-mode-screenshot.png)
![Irish language screenshot](images/irish-screenshot.png)

---

## 3. Data and Integration

_The four part model from the brief: Input, Processing, Storage, Output. Earns marks for Integration and Technical Understanding (10%) and Robustness (25%)._

A booking passes through all four: the user picks a date, hour and sport on Venue Detail (input), the slot and clash rules check it (processing), a Firestore transaction saves it and the booking listener copies it into Room (storage), and the slot greys out on every phone, with a notification to the host when someone joins an open game (output).

### 3.1 Input

- GPS: used for the map, distance to venues and ranking. Requested at runtime when the Map tab first opens. The position is kept in one shared LocationRepository, so the Map tab writes it and the Open Games and Quick Book ViewModels read the same value. If permission is refused the position stays null and the app still works, with no distances. The system permission popup is shown once, the first time the Map tab opens, with no explanation screen before it. A remembered flag stops it asking again on a rotation.
- Notification permission: Android 13 and later need POST_NOTIFICATIONS before the app can show the join notification. It is in the manifest, and the app asks once, right after sign in, through AskNotificationPermission (4.71). Before Android 13 nothing is asked. If the user says no, the app works the same and shows no notification.
- Accelerometer: a shake on the Map opens Quick Book, the same as tapping the button. ShakeEffect (4.74) listens only while the Map is open and hands the three readings to ShakeDetector (4.72), which counts 2.5 g or more as a shake, with one second between shakes. A phone with no accelerometer just never shakes, nothing breaks. It replaced the planned NFC friend adding, which was cut along with friends. See 3.6.
- User input and validation, Sign Up: before Firebase is called, the app checks that the email has text, one @ and a dot with text after it, that the password is at least 6 characters (Firebase's own minimum), that both password fields match, and that the username is 3 to 20 letters or numbers. Each rule is checked on its own so the screen can show an error under each field that fails. Whether the username is already taken needs Firestore, so it is checked later by the auth repository. Booking form: the date picker only allows today or later, the Book button stays disabled until a time and a sport are picked, a picked time is dropped if it becomes taken or starts, and open game spots are kept between 2 and 10. Booking validation is described in 3.2. Settings has no text fields, only chips, so there is nothing to validate there. On Sign Up and Sign In each failed rule shows its own message under its field, and the messages are worked out again on the next press, so the user fixes that field and presses again.

### 3.2 Processing

- Free slots: every whole hour between a venue's opening and closing hour is a slot. A slot is taken if a Confirmed booking holds it for that venue and date. Cancelled bookings free the slot again. A slot is also not free once its hour has started, or if its date is before today. Dates are year first text, so a plain text comparison gives date order.
- Venue ranking: venues are filtered by sport and by indoor or outdoor, where no choice means no filter. The ones left are sorted nearest first by straight line distance from the user's GPS position, worked out with the haversine formula. Venues at the same distance keep their name order. The optional bonus for preferred sports and slots free soon is left out to keep the rule easy to explain.
- Map filters: the map runs three steps in order each time the venues, position or a filter changes. First it keeps venues that offer at least one ticked sport. Untouched checkboxes mean every sport is ticked, and nothing ticked shows no venues. Then it ranks the venues as above. Last it removes venues further than the chosen distance. The slider top of 25 km means no limit, a venue exactly on the limit is kept, and a venue with no known distance is always kept so the map still works with location off. The sport filter runs first so no distance is worked out for a venue that is about to be removed. The checkbox list is every sport offered by any venue, once each, A to Z, taken from all venues so a sport's checkbox never disappears when it is unticked. The ticked sports, indoor choice and distance are kept in one shared MapFilters object, so the map and the View all list always apply the same filters.
- Open game ranking: a booking is shown only if it is an open game, is Confirmed, has a free spot, and its hour has not started. Full, cancelled and started games are hidden. The games are sorted nearest first by the same haversine distance as venues, then by date, then by hour. If the user's position is unknown, every distance is null and the order is date then hour. A game whose venue cannot be found shows its venueId and goes last.
- Quick Book: the map gives one suggestion. If the user has booked before, their latest booking by date then hour is taken, skipping Moved ones. Its date is moved on a week at a time until it is after today, so the suggestion is always the same weekday and never today. The same venue and sport are kept, at the same hour if it is free or the next free hour that day. If there is no booking, its sport is unticked, its venue is gone, hidden by the indoor choice or past the distance limit, or nothing is free from that hour on, the nearest venue offering a ticked sport, with the indoor choice applied, is suggested at its first free hour today, leaving out venues past the distance limit. With no position the venues go in name order and the distance limit is not applied, the same as the map. The sport is the venue's first ticked sport. The free hour check reuses SlotCalculator, so taken and started hours follow the same rule as the slot grid, and the filters reuse VenueFilters and VenueRanking, so the suggestion never names a venue the map has filtered out. If nothing is free anywhere today there is no suggestion. Quick Book reads the map filters instead of saved preferences, see 3.6.
- Double booking: two rules are checked against every Confirmed booking at the chosen date and hour. A slot is taken if one of them is at the same venue. A user is already booked if they are the host or a player in one of them, at any venue, so joining an open game counts too. Cancelled bookings never block. Before either rule, a slot that has already started is refused. Then the slot rule is checked, and the booking is only saved if both rules pass. An open game is saved with one filled spot, the host. These checks read Room, which the booking listener keeps up to date with every phone's bookings, so they catch most clashes without a network call. They are only a quick pre check, because there is a short gap before a new booking from another phone reaches Room. The real guard is a Firestore transaction on the booking document, whose ID is venueId_date_slotHour so there is only one document per slot. The transaction reads that document, and if it exists and is Confirmed it returns SlotTaken. Otherwise it writes the booking, so a cancelled slot can be booked again. If two phones book the same slot at once, Firestore reruns the slower transaction, which then sees the Confirmed document. The booking is saved to Room only after Firestore accepts it.
- Changing a booking: the host can move a booking to another date or time, or make a private game open, but an open game never goes back to private. The same local checks as a new booking run first, leaving out the booking being changed so keeping the same hour does not clash with itself. Then one Firestore transaction reads the booking and, if it moved, the new slot. It refuses the change with BookingChanged if the booking is no longer Confirmed or another player has joined, because the phone's copy may be a moment behind, and with SlotTaken if the new slot is taken. A move books the new slot and sets the old one to Moved in the same transaction, so the user never ends up with two bookings or none.
- My Bookings lists: a booking is Upcoming if it is Confirmed and its slot has not ended. Everything else is Past, including cancelled bookings, so the user keeps a record of them. Upcoming is soonest first and Past is newest first. A slot has ended once the next hour begins, so a game in progress still shows as Upcoming. This differs from the free slot rule, where a slot stops being bookable as soon as it starts.
- Joining and overfill: joining an open game is instant, there is no request for the host to approve. Quick checks on the phone come first. A game that has started is refused, and so is a user who already has another booking at that date and hour, which also stops them joining a second game at the same time. Then one Firestore transaction reads the game and asks GameJoin.checkJoin. A game that is missing, cancelled or not open gives BookingChanged, a user who is already in it gives AlreadyHasBooking, and a game with every spot taken gives GameFull. Otherwise the user is added to the players and one is added to the filled spots. Because the read and the write are in the same transaction, two users going for the last spot at once cannot both get it, Firestore reruns the slower one and it sees the game is full. The Firestore rules check the same things again, so a changed app cannot add other players or overfill a game.
- Weather: for an outdoor venue, once a date is picked, the app fetches the hourly rain probability for that date at the venue coordinates. The venue screen's ViewModel keeps the 24 numbers and reads the one for the picked hour, so tapping another time needs no new call. RainCheck says rain is likely at 60% or more, and an hour with no number gives no warning. The ViewModel exposes this as one true or false value for the screen to show a rain line under the time chips. Indoor venues make no call. If the call fails, times out or the date is past the forecast range, the list stays empty, nothing is shown and booking still works. A new date or venue cancels the old call, so an old answer cannot land on the new date.
- Performance: the booking listener handles only the documents that changed (documentChanges) and writes them to Room in one batch, instead of rewriting the table on every update. It is removed on sign out, so no listener is held open for a user who has left. The Room writes run on one background thread, so database work never blocks the screen and sign out always empties the table after any earlier write. Every LazyColumn (View all, Open Games and both My Bookings tabs) gives each card a stable key, the venue or booking ID, so Compose keeps the right card when the list reorders or a booking moves to Past. The map markers are keyed by venue ID in the same way. The app has no LazyRow. The accelerometer listener is registered only while the Map is open and removed when it closes, and the position is read once rather than tracked.

### 3.3 Storage

| Entity | Fields | Stored in |
|---|---|---|
| User | id (the Firebase Auth ID), username, preferredSports (list), preferredTimes (list of hours), indoorPreference (true, false or null for no preference). No email. The three preference fields are kept but unused, see 3.6 | Firestore only |
| Venue | id, name, sports (list), indoor, latitude, longitude, address, openingHour, closingHour | Room only, the same 13 venues seeded on every phone |
| Booking | id, venueId, hostId, sport, date, slotHour, status, openGame, totalSpots, filledSpots, playerIds | Firestore, every booking cached in Room |
| Username | document ID is the lower case username, field userId. Reserved in a transaction so two people cannot take the same name | Firestore only (usernames collection) |

Dates are stored as text in the form 2026-12-03. This works on Android 7 (API 24), sorts in date order and is easy to query. Booking keeps its own sport because one venue can host several sports.

Each venue has one opening hour and one closing hour, the same every day. Every whole hour in between is a one hour slot, stored as slotHour (19 means 19:00 to 20:00). A slot is free if no Confirmed booking exists for that venue, date and slot.

A booking's ID is built from its venue, date and hour, for example stoneybatter-astro_2026-12-03_19. Room and Firestore use the same ID, so the two copies always match and a slot can only ever have one booking document. Cancelling changes the status and keeps the document, so the history stays. Moving a booking works the same way, the old slot's document is kept with the status Moved and the new slot gets its own document.

Booking has no field for when it was made. A created time was tried on 22 November for the Open Recent button, since replaced by Quick Book, but removed, because it needed a Room migration and the database stays at version 1. The latest booking is found by date and hour instead.

The light, dark or system theme choice is saved in SharedPreferences, a small private key and value file on the phone. It is one setting for the phone and not for a user, so it does not need Room or Firestore and stays after sign out.

Room cannot store lists, so a TypeConverter saves Venue.sports and Booking.playerIds as comma separated text and splits them back when reading.

AppDatabase is a single Room database holding the venues and bookings tables. It is created once and shared by the whole app, so every screen reads the same data. Screens and ViewModels reach Room only through two repository classes, VenueRepository and BookingRepository. This keeps the storage layer in one place so the Firestore listener sits behind them and no screen needed to change.

The venues table is filled with 13 starter venues the first time the app runs. Sport names are stored as plain words such as Football and GAA, and venue ids are fixed names such as stoneybatter-astro, so the same venues can be moved to Firestore later without duplicates.

Why Room and Firestore together: Firestore holds anything shared between users and gives live updates. Room holds an offline cache of venues and bookings so the app opens with no signal. A Firestore listener copies every booking change into Room, and screens read Room through Flow, so a booking made on one phone greys the slot on another with no refresh. The listener starts when a user is signed in, including at app start, and stops on sign out, when the bookings table is also emptied so the next user on that phone does not see the last user's cache. The Room database is also left out of Android's automatic backup and device to device transfer (two rules files, data_extraction_rules.xml and backup_rules.xml), because it is only a copy of Firestore and a restored copy could bring back another user's cached bookings. The theme choice is still backed up. Neither Room nor Firestore alone would give both sharing and offline use.

Security: every Firestore read and write needs a signed in user, and the rules are in firestore.rules in the repository. Users sign up with an email and password through Firebase Auth, which stores passwords hashed. The app never saves or logs a password and never copies an email into Firestore or Room, so other users only see the chosen username. A user can read any user document but can only create or change their own, and its id field must match their Firebase ID. The document may only hold the five User fields, so an email can never be written to Firestore even by mistake. A username document can only be created by the signed in user, for their own ID, with a lower case name, and can never be changed or deleted from the app. Any signed in user can read bookings, because other phones need them to show taken slots and open games. A booking can only be created by its host, must start Confirmed with the host as the only player, filledSpots can never be above totalSpots, and its document ID must match its own venueId, date and slotHour. An update is allowed in four cases: the host cancels or moves a booking, where only the status may change and only to Cancelled or Moved, and a move is refused once other players have joined, a slot that is no longer Confirmed is booked again with the same checks as a new booking, the host makes a private game open, where only openGame, totalSpots and filledSpots may change and openGame can only go from false to true, or any signed in user joins an open game, where only playerIds and filledSpots may change, the user is added once at the end of the players, and filledSpots goes up by exactly one and never past totalSpots. Bookings are never deleted. Anything not matched is refused.

### 3.4 Output

| Notification | Trigger | Who receives it |
|---|---|---|
| Someone joined your game, with how many spots are filled | A player is added to an open game the user hosts | Host |

The notification comes from the booking listener that already copies Firestore into Room, so no extra network call is needed. For each booking Firestore reports as modified, the listener reads the old Room row before replacing it, and JoinNotification.shouldNotify compares the two. The notification is shown after Room is updated, so tapping it opens the app with the new spot count already there. It counts players rather than filled spots, because the host making a private game open also changes the filled spots. Bookings that arrive as added, such as everything in the first snapshot after the app opens, never notify, so old joins do not pile up. A second join on the same game replaces the first notification instead of adding another. The notification belongs to its own channel, so the user can turn it off in the phone settings, and if notifications are off the app shows nothing and carries on.

Every list shows a spinner while its data is still null and its own empty message once it loads empty: the map and View all (no venues match the filters), Open Games (no open games to join) and each My Bookings tab. Venue Detail shows a spinner, a Venue not found message with Back to map, or a line saying every hour that day has started. With location refused, distances are left blank and the distance filter is greyed out with a note saying why. There is no snackbar. A booking, join, change or cancel that fails shows its message as text on the same screen, and offline every screen keeps showing Room's cached copy.

Sign up and sign in show their state from AuthViewModel. A loading flag is true while Firebase answers, so the screen can show a spinner and turn the button off. The sign up fields have their own errors, one for each of email, password length, matching passwords and username, shown under the field. The last result is null until something is tried, then Success or one of the error cases, which the screen turns into a message from strings.xml. One function, authErrorMessage, picks the strings.xml message for each Firebase case, so Register and Login show the same words. The Forgot password answer has its own result, so a sent link never looks like a sign in. Success says the same words whether or not the email has an account. Email in use and username taken show under their field, and no network or an unknown error show above the button.

The venue list starts as null rather than an empty list. Null means Room has not answered yet, so the screen shows loading. An empty list means Room answered with no venues, so the screen shows the empty state. Without this the two cases look the same and the empty message would flash on every launch. The Upcoming and Past lists on My Bookings follow the same rule, so each tab can show loading, its own empty state, or its cards. A booking attempt returns a BookingResult: Success, SlotTaken, AlreadyHasBooking, SlotInPast, NotSignedIn, NoNetwork, UnknownError, BookingChanged or GameFull. Success carries the saved booking so Venue Detail can show a booked message with the venue, date and hour. NoNetwork means Firestore could not be reached, for example in airplane mode, and nothing is saved. BookingChanged only comes from changing a booking from My Bookings or joining a game, when the Firestore copy was cancelled or changed on another phone since this phone last saw it. GameFull only comes from joining a game with every spot taken. The other eight each map to a message in strings.xml (NoNetwork and UnknownError reuse the sign in messages), picked by bookingMessage, and show above the booking summary and buttons. The ranked venue list follows the same null rule. Before the user's position is known it holds the filtered venues in name order with no distance, so the map and list still work when location permission is refused. If every sport is unticked the filtered list is empty, so the map shows the same empty message as when there are no venues. The Quick Book suggestion is null when there is nothing to suggest, and tapping the map's Quick Book button then shows a popup saying so instead of opening Venue Detail. Venue Detail follows the same idea with venueNotFound. While the venue is null and venueNotFound is false the screen shows loading. Once Room answers with no venue for the id, the screen shows a plain Venue not found message with a Back to map button instead of spinning forever.

The rain line on Venue Detail is the one output that comes from the weather call. It is plain text under the time chips, shown only while rainLikely is true, so an indoor venue, no hour picked, no network or a date past the forecast all show nothing and booking carries on.

### 3.5 External APIs

| Question | Weather API | Firestore | Maps |
|---|---|---|---|
| What data? | Open-Meteo hourly rain probability for one date at the venue coordinates | Users, usernames and every booking | Google map tiles, with one marker per venue drawn by the app |
| Why needed? | Rain warning at the picked hour before booking an outdoor venue | So a booking or a join on one phone shows on every other phone | To see at a glance which venues are near the user |
| If unavailable? | No rain line is shown and booking still works | The app opens from Room's cached copy. Booking, joining, changing and cancelling fail with the no network message | View all lists the same venues as text, so a venue can still be found and booked |
| Errors handled? | A failed call, a timeout after 5 seconds, a non 200 answer (including a date past the forecast range) or an answer that is not the expected shape all give null, which is logged to Logcat and shows nothing | A booking with no network returns NoNetwork, any other error returns UnknownError, and nothing is saved to Room in either case | The app does not handle map errors itself. View all is the fallback |
| Key security | Open-Meteo needs no key, so there is nothing to protect | The project key is in google-services.json, which is git ignored. What a user can read and write is set by Firebase Auth and firestore.rules, see 3.3 | MAPS_API_KEY is in local.properties, which is git ignored, and reaches the manifest at build time through manifestPlaceholders. It can still be read from the APK, so it should be restricted to the app's package name and SHA-1 in the Google Cloud console |

### 3.6 Limitations and changes from the plan

- Venue data is demo data we seeded ourselves. Names are generic and locations are approximate, because the app is the booking system and there is no real venue system to connect to.
- The milestone plan described the booking result as a simple list of outcomes. It became a sealed class so a successful result can carry the saved booking to the success message on Venue Detail.
- Booking used a fixed placeholder user, local-user, until sign in existed. It now uses the signed in user's ID. If there is none, bookSlot returns NotSignedIn and the screen shows an error, so the app never saves a booking with no host.
- Booking validation first checks Room on the phone, then saves through a Firestore transaction, so two users cannot take the same slot at once. Room holds every phone's bookings through the booking listener, so the local checks and the slot grid see other phones' bookings and a slot booked elsewhere greys out live. The transaction is still the real guard, because a booking can reach Firestore a moment before it reaches this phone.
- A booking needs the network. Firestore transactions do not queue offline, so in airplane mode the booking fails straight away with a no network message, instead of looking saved and failing later. Cancel works the same way.
- Bookings made on a test phone before Firestore was added have random IDs and no Firestore document, so they cannot be cancelled. Signing out or reinstalling the app clears them from Room.
- The slot grid works out which hours have started when the bookings change, not every minute. If Venue Detail stays open past the hour, a slot that has just started still looks free until the screen reloads. bookSlot checks the time again, so it is refused with a clear message. The current time comes from the phone clock.
- My Bookings sorts bookings into Upcoming and Past when the bookings or venues change, not on a timer. If the screen stays open as a game ends, that card moves to Past the next time the data changes or the screen is opened again.
- The plan showed open games as their own markers on the map. They were removed, because every open game is at a venue and its marker would sit on top of that venue's marker. Open games are found on the Open Games tab instead.
- The plan had a Game Detail screen for each open game, where the host approved or declined join requests and a player asked to join. It was dropped when joining became instant on 22 November, because with no approval step there was nothing left for the screen to do. Each Open Games card already shows the venue and its distance, the date and hour, the sport and how many spots are filled, and its Join button joins in one tap.
- OpenGamesViewModel works out "now" each time the bookings, venues or position change, not on a timer. If the Open Games tab stays open as a game starts, that game stays listed until the next data change or until the screen is opened again. Joining it is still refused later by the join checks.
- Firebase is added through the Firebase BoM at version 34.19.0, not the newest 35.x that the console suggests. The 35.x Auth library was built with a newer Kotlin than the project uses (2.2.10), so the build failed. Upgrading Kotlin would have affected Room, KSP and Compose, so the older BoM was chosen. The Firebase config file google-services.json holds the project API key, so it is git ignored and shared privately.
- The plan included friends, game invites and adding friends by NFC. They were cut so the time goes to the booking and open game flow, because the project is judged on a coherent app and not on the number of features. The second sensor became the accelerometer, and a shake on the Map opens Quick Book. The rain switch that moved a booking to an indoor venue became a rain warning on outdoor venues, and notifications were reduced to join requests and their decisions, then to one notification on 22 November (see below). The empty Friends tab and its screen were removed from the navigation bar on 24 November, so the bar shows only screens that work.
- Tests aim to cover each rule and its boundary once, not to reach a large count. A rule that shares a code path with another, such as Cancelled and Completed both meaning "not Confirmed", gets one test. This keeps every test small enough to explain.
- The plan had filter chips for one sport and for indoor or outdoor. The map instead has a filter sheet with a checkbox per sport, so several sports can be ticked, and a maximum distance slider, which the plan did not have. The sheet was first built with its filter logic inside VenueListViewModel. The rules were then moved into VenueFilters in util, with unit tests, and the ViewModel calls them, so the logic that runs is the logic that is tested. The single sport filter was removed because the ticked sports replace it. The indoor filter is kept but has no chip yet. The user's position is no longer held in VenueListViewModel. It moved to a shared LocationRepository, because each tab gets its own ViewModel and only the map's would otherwise know the position. The position is only written once the Map tab has opened, and it is read once, not tracked as the user moves. Until it is known, lists show venues in name order with no distance. The filter values moved out of VenueListViewModel in the same way, into a shared MapFilters object, because the View all list gets its own copy of the ViewModel and would otherwise ignore the filters picked on the map. Filters are kept in memory only, so they reset when the app restarts.

- Sign up creates the Firebase account first and then reserves the username, the reverse of the plan. The Firestore rules only let a signed in user write, so the username cannot be reserved before the account exists. If the username is taken, the new account is deleted again. If the phone loses the network between the two steps, an account with no username can be left behind. The user can sign in again, but there is no User document yet. This is rare, so it is not handled.
- Waiting for Firebase uses the kotlinx-coroutines-play-services library (1.9.0, the version already in the build), so that .await() turns a Firebase Task into a suspend fun. Without it the code would need hand written callbacks.
- The plan had separate Venue Detail, Booking and Confirmation screens. They were merged into one Venue Detail screen on 21 November, so every booking is made in one place and the checks and messages are written once. The map, View all and Quick Book all open it, and Quick Book fills in the date, hour and sport for the user. The success message shows on the same screen and the slot turns taken, so there is no Confirmation screen. The booking choices (date, time, sport, open game, spots) are kept in VenueDetailViewModel so they survive a rotation.
- On 22 November the remaining features were made simpler after rereading the brief, which rewards a coherent app that works over a large number of features. The time saved goes to testing on two phones, fixing crashes and documentation. Joining an open game is instant instead of a request the host approves, so there is no join request entity, and the Firestore transaction that stops overfilling is kept. Notifications are reduced to one, telling the host that someone joined. Quick Book gives one suggestion, the user's last booking a week later or the nearest free slot, instead of the top three from saved preferences and history. Saved preferences and the play habits card were dropped, so the preference fields on User are kept but unused. The weather check uses Open-Meteo, which needs no API key, and shows a rain warning at the picked hour instead of a note after booking.
- BookingStatus has four values, not the three in the plan, because Jonah's change booking sets the old slot of a moved booking to Moved. It is kept apart from Cancelled so Past does not list a cancelled booking the user never cancelled. Past and Quick Book's latest booking skip Moved ones, and the Firestore rules allow it only for the host.
- My Bookings was removed from the plan on 22 November, then brought back the same day when Jonah built the screen with cancel and change booking. It reads Room like every other screen and keeps only the bookings whose players include the signed in user, so it shows games they host and games they joined. A first version read the user's bookings straight from Firestore with a second listener. It was replaced so there is one listener and one data flow, Firestore to Room to the screen.
- Quick Book moves on the user's latest booking by date and hour, not the booking they made last. Storing when each booking was made would need a new field and a Room migration, which the project avoids. The two only differ when a user books a later day first and an earlier day after.
- The Firestore rules cannot see the clock, so they do not refuse a join to a game that has already started. That check is on the phone only, in joinGame. A changed app could join a started game, which does no harm because the game is already underway.
- The join notification only shows while the app is running, because it comes from the booking listener and not from a server. A join while the app is closed is not notified, and the host sees the new player the next time they open the app. Real push would need Firebase Cloud Messaging and a server to send it, which is out of scope.
- Quick Book works out its suggestion when the bookings, venues, position or filters change, not on a timer. If the map stays open as the suggested hour starts, the old suggestion stays until the next change. Tapping it still opens Venue Detail with that hour, and the slot grid drops the hour because it has started, so nothing wrong is booked.
- Quick Book only checks that the slot is free for everyone. It does not check whether the user already has another booking at that hour, for example a game they joined at another venue. That clash is still caught when they press Book, by the same local check as every booking, and the screen shows the already booked message.
- Quick Book opens Venue Detail with everything filled in rather than booking straight away, so the user sees the slot and decides. The suggestion is passed as optional route arguments (date, hour and sport), not stored, and the ViewModel fills them in only the first time, so a rotation keeps what the user changed.
- The booking listener stops itself if Firestore reports an error such as permission denied, and only starts again on the next sign in. A document that cannot be turned into a Booking is skipped, so one bad document cannot crash the app. The first copy of the bookings needs a network connection, and offline the app shows the last cached copy.


---

## 4. Code Documentation

_A high level description of every method in the Kotlin code and the data structures used. One subsection per file: file name heading, one line on what the file is for, then a table with the columns Function, What it does, Data structures. Files with no functions get the one line only. No code pasted._

_Suggested order: data classes, Room (database, DAOs), Firestore repository, auth, ViewModels, screens, navigation, notifications, weather, util._

### 4.1 Venue.kt

Data class for one pitch or court, and the Room entity for the venues table. Fields are listed in section 3.3. It has no functions.

### 4.2 Booking.kt

Data class for one booking, including the optional open game fields, and the Room entity for the bookings table. Fields are listed in section 3.3. It has no functions.

### 4.3 BookingStatus.kt

Enum with four values: CONFIRMED, CANCELLED, COMPLETED and MOVED. MOVED is the old slot of a booking that was moved to a new date or time. Used by Booking.status.

### 4.4 Converters.kt

Room TypeConverter that stores a list of strings as one text column.

| Function | What it does | Data structures |
|---|---|---|
| listToText() | Joins a list into one comma separated string for Room. | List<String>, String |
| textToList() | Splits stored text back into a list. Empty text gives an empty list. | String, List<String> |

### 4.5 ConvertersTest.kt

Unit tests for Converters.

| Function | What it does | Data structures |
|---|---|---|
| listToText_joinsWithCommas() | Checks a list becomes comma separated text. | List<String>, String |
| textToList_splitsOnCommas() | Checks text becomes the right list. | String, List<String> |
| emptyList_staysEmptyAfterRoundTrip() | Checks an empty list is still empty after saving and loading. | List<String> |

### 4.6 VenueDao.kt

Room DAO for the venues table. Room generates the code at build time.

| Function | What it does | Data structures |
|---|---|---|
| insertAll() | Saves a list of venues, replacing any with the same id. | List<Venue> |
| getAllVenues() | Returns all venues by name, and updates when the table changes. | Flow<List<Venue>> |
| getVenueById() | Returns one venue, or null if not found. | Venue? |
| countVenues() | Returns how many venues are stored, used to decide if seeding is needed. | Int |

### 4.7 BookingDao.kt

Room DAO for the bookings table. Room generates the code at build time.

| Function | What it does | Data structures |
|---|---|---|
| insert() | Saves a booking, replacing any with the same id. | Booking |
| insertAll() | Saves a whole list of bookings in one write, replacing any with the same id. The booking listener uses it. | List<Booking> |
| deleteAll() | Empties the bookings table. Sign out uses it. | None |
| getAllBookings() | Returns all bookings, soonest first, and updates when the table changes. | Flow<List<Booking>> |
| getConfirmedBookingsForVenueOnDate() | Returns confirmed bookings at a venue on a date, so taken slots can be disabled. | Flow<List<Booking>> |
| getConfirmedBookingsAtTime() | Returns confirmed bookings at a date and hour, used to stop two bookings at once. | List<Booking> |
| getBookingById() | Returns one booking by its id, or null if this phone does not have it. Joining a game uses it to look up the date and hour. | String, Booking? |
| updateStatus() | Changes one booking's status, used for cancelling and for setting the old slot of a moved booking to Moved. | String, BookingStatus |

### 4.8 AppDatabase.kt

The Room database for the whole app. It lists the venues and bookings tables, uses the Converters class, and gives out the two DAOs. Only one copy exists at a time.

| Function | What it does | Data structures |
|---|---|---|
| venueDao() | Returns the DAO for the venues table. Room generates it. | VenueDao |
| bookingDao() | Returns the DAO for the bookings table. Room generates it. | BookingDao |
| getInstance() | Returns the shared database, creating it the first time. | AppDatabase |

### 4.9 VenueSeeder.kt

Holds the 13 starter venues and adds them to Room the first time the app runs.

| Function | What it does | Data structures |
|---|---|---|
| seedIfEmpty() | Adds the starter venues only if the venues table is empty, so it is safe on every start. | VenueDao, Int |
| starterVenues() | Builds and returns the list of 13 starter venues. | List<Venue> |

### 4.10 PitchBookingApp.kt

The Application class. Android creates it once at app start. It gets the database, builds the repositories and seeds the venues in the background.

| Function | What it does | Data structures |
|---|---|---|
| onCreate() | Gets the shared database and the shared Firestore object, builds the venue, booking, location, auth and weather repositories and the shared map filters and theme settings, and starts the venue seeding on a background thread. It also builds the join notifier and creates its notification channel. The booking repository gets the booking DAO, Firestore and the join notifier, and the auth repository gets Firebase Auth and Firestore. It also adds an auth state listener, which starts the booking listener with the user's ID when a user is signed in (including at app start) and stops it and empties the cached bookings when nobody is. | AppDatabase, FirebaseFirestore, JoinNotifier, VenueRepository, BookingRepository, LocationRepository, MapFilters, ThemeSettings, WeatherRepository, AuthRepository, FirebaseAuth, FirebaseUser? |

### 4.11 VenueSeederTest.kt

Unit tests for the starter venue data.

| Function | What it does | Data structures |
|---|---|---|
| hasBetweenTenAndFifteenVenues() | Checks the list has a sensible number of venues. | List<Venue> |
| allIdsAreUnique() | Checks no two venues share an id. | Set<String> |
| openingHoursAreValid() | Checks opening and closing hours are inside the day and in order. | List<Venue> |
| everyVenueHasSportsWithoutCommas() | Checks every venue has a sport and no sport name has a comma. | List<String> |
| everyVenueIsInTheDublinArea() | Checks every venue's coordinates are around Dublin. | Double |
| everyOutdoorSportHasAnIndoorVenue() | Checks every sport played outdoors also has an indoor venue, so players always have an indoor option in bad weather. | Set<String> |

### 4.12 VenueRepository.kt

The only way the app reads venues. It wraps VenueDao.

| Function | What it does | Data structures |
|---|---|---|
| getAllVenues() | Returns a live list of all venues ordered by name. | Flow<List<Venue>> |
| getVenueById() | Returns one venue by id, or null if not found. | Venue? |

### 4.13 BookingRepository.kt

The only way the app reads and changes bookings. Reads come from Room through BookingDao. Writes go to Firestore first, then Room.

| Function | What it does | Data structures |
|---|---|---|
| getAllBookings() | Returns a live list of every stored booking. | Flow<List<Booking>> |
| getConfirmedBookingsForVenueOnDate() | Returns a live list of confirmed bookings for one venue on one date. | Flow<List<Booking>> |
| getConfirmedBookingsAtTime() | Returns confirmed bookings at a date and hour, used to stop double booking. | List<Booking> |
| createBookingOnline() | Runs a Firestore transaction on bookings/{id}. Returns SlotTaken if the document exists and is Confirmed, otherwise writes the booking, then saves it to Room and returns Success. Network and other errors return NoNetwork or UnknownError. | Booking, BookingResult |
| cancelBookingOnline() | Sets the Firestore status to CANCELLED in a transaction, then the Room row. Returns false if there is no document or the write fails. | String, Boolean |
| changeBookingOnline() | Saves a change from My Bookings in one transaction. Returns BookingChanged if the Firestore copy is no longer Confirmed or someone has joined, SlotTaken if the new slot is taken, otherwise updates the open game fields or books the new slot and sets the old one to Moved. Room is then changed the same way. | Booking, BookingResult |
| getBookingById() | Returns one booking from Room by its id, or null. Used for the local checks before a join. | String, Booking? |
| joinGameOnline() | Joins an open game in one Firestore transaction. It reads the game, asks GameJoin.checkJoin if the user can join, and if so adds the user to playerIds and one to filledSpots, then Room is changed the same way. Two phones going for the last spot cannot both win, because Firestore reruns the slower transaction, which then sees the game is full. Returns Success with the updated booking, or GameFull, AlreadyHasBooking, BookingChanged, NoNetwork or UnknownError. | String, Booking?, BookingResult |
| roomWriteScope (private property) | The coroutine scope the listener uses for Room writes. It runs on one thread, so writes happen in the order they were launched, and a failed write does not cancel later ones. | CoroutineScope |
| startBookingListener() | Starts a Firestore snapshot listener on the bookings collection, all statuses, for the signed in user. For each changed document it builds a Booking, skips any that fail or have a blank id, and saves the batch to Room. For documents that were modified it first reads the old Room row and asks JoinNotification.shouldNotify, then after the save it shows the join notification for each game that gained a player. Does nothing if a listener is already running. | String, ListenerRegistration?, List<Booking>, DocumentChange.Type |
| stopBookingListenerAndClear() | Removes the listener, then empties the bookings table on the same single thread, so it runs after any earlier write. | ListenerRegistration? |
| resultForError() | Private. Turns a Firestore UNAVAILABLE error or a network error into NoNetwork, and anything else into UnknownError. | Exception, BookingResult |

### 4.14 BookingResult.kt

A sealed class of the possible outcomes of a booking attempt: Success holding the saved Booking, SlotTaken, AlreadyHasBooking, SlotInPast, NotSignedIn, NoNetwork, UnknownError, BookingChanged and GameFull. BookingChanged is only given when changing a booking or joining a game that was cancelled or changed on another phone in the meantime. GameFull is only given when joining a game that has every spot taken. A sealed class was chosen over an enum so Success can carry data. It has no functions.

### 4.15 Slot.kt

A data class for one hourly slot, holding the hour and whether it is free. It has no functions.

### 4.16 VenueListViewModel.kt

Holds the venue list for the map and the View all list.

| Function | What it does | Data structures |
|---|---|---|
| venues (property) | Exposes all venues as a live list that the screen watches. Starts as null while Room loads, then holds the list, which may be empty. | StateFlow<List<Venue>?> |
| _selectedSports, indoorFilter, _maxDistanceKm (properties) | Private names for the three flows in the shared MapFilters, so the map and View all use the same values. The ticked sports (null means untouched, so all ticked), the indoor or outdoor choice (null means either) and the distance limit in km. | MutableStateFlow<Set<String>?>, MutableStateFlow<Boolean?>, MutableStateFlow<Int> |
| MAX_DISTANCE_KM (constant) | The top of the distance slider, 25, which means no limit. Outside the class so the screens can import it. | Int |
| setUserLocation() | Called by the map with the phone's position. Passes it to the shared LocationRepository. | Double |
| setIndoorFilter() | Stores true for indoor, false for outdoor, or null for either. No chip calls it yet. | Boolean? |
| availableSports (property) | Every sport at any venue, once each, A to Z, for the checkboxes. Read from all venues so a checkbox never disappears. | StateFlow<List<String>> |
| selectedSports (property) | The ticked sports the checkboxes show, or every sport if the user has not touched them. | StateFlow<Set<String>> |
| toggleSport() | Ticks a sport if it is not ticked and unticks it if it is. | String, Set<String> |
| maxDistanceKm (property) | Read only view of the distance limit for the slider. | StateFlow<Int> |
| setMaxDistance() | Stores the distance limit, clamped to 1 to 25 km. | Int |
| maxMetres() | Private. Turns the distance limit into metres for filteredVenues and quickBook, or null when the slider is at 25 km (no limit), so both use the same limit. | Int, Double? |
| quickBook (property) | Combines every booking, all venues, the shared position, the ticked sports, the indoor choice and the distance limit (the three filters grouped into one flow, because combine takes at most five), picks out the signed in user's bookings with BookingLists.forUser, then asks QuickBook.suggest for the one suggestion, reading the current date and hour each time. Null means the map button shows a popup instead. | StateFlow<QuickBookSuggestion?> |
| searchText (property) | Read only view of the shared search text, so the map and the View all list show the same search. | StateFlow<String> |
| setSearchText() | Stores what the user typed in the search bar. | String |
| filtersOn (property) | True once the user has unticked a sport or lowered the distance, so the filter button can show it is on. | StateFlow<Boolean> |
| hasLocation (property) | True once the position is known, so the View all list can turn the distance slider on without asking for location again. | StateFlow<Boolean> |
| searchedVenues (private property) | Combines all venues with the search text and keeps the matches through VenueFilters.filterBySearch. It is the first flow filteredVenues uses. | Flow<List<Venue>> |
| filteredVenues (property) | Combines the searched venues, the shared position and the three filters. Keeps ticked sports, ranks nearest first (or name order with no distance if the position is unknown), then removes venues past the limit. Starts as null while Room loads. | StateFlow<List<VenueWithDistance>?> |

### 4.17 VenueDetailViewModel.kt

Holds the selected venue, its slots and the booking choices for the Venue Detail screen.

| Function | What it does | Data structures |
|---|---|---|
| loadVenue() | Loads one venue by id into the venue property and sets venueNotFound from the same answer, sets the date to today if none is picked yet, then starts watching its slots. | StateFlow<Venue?>, StateFlow<Boolean> |
| venueNotFound (property) | False while loading and once the venue is found, true only when Room answered with no venue for the id. The venue property cannot tell still loading from not there, so the screen uses this to stop the spinner. | StateFlow<Boolean> |
| selectDate() | Stores the date the user is looking at, clears the selected time, then restarts the slot watch for that date. | StateFlow<String> |
| watchSlots() | Private. Once both venue and date are set, cancels any old watch and collects the confirmed bookings for that venue and date, rebuilding the slots with the current date and hour on every change. When editing, the booking's own slot does not count as taken, and hours that have started are left out. Drops the selected time if that slot is no longer free. | Job?, Flow<List<Booking>>, List<Slot> |
| startEditing() | Fills the choices in from an existing booking for the Edit booking sheet. Stops the old slot watch and clears the old slots, then loads the booking's venue. Does nothing if that booking is already being edited, so a rotation keeps what the user picked. | Booking, String?, Job? |
| startQuickBook() | Fills in the date, hour and sport from the Quick Book button, then calls loadVenue. A private flag means it only fills in the first time, so a rotation keeps what the user changed. If the hour was taken meanwhile, watchSlots drops it. | String, Int, Boolean |
| stopEditing() | Clears the booking being edited when the sheet closes, so the next one starts fresh. | String? |
| slots (property) | Live list of the hourly slots for the selected venue and date, each free or taken. | StateFlow<List<Slot>> |
| selectedHour, selectedSport, openGame, totalSpots (properties) | What the user has picked so far. The hour and sport are null until picked, the open game switch starts off and the spots start at 2. | StateFlow<Int?>, StateFlow<String?>, StateFlow<Boolean>, StateFlow<Int> |
| rainLikely (property) | True when the picked hour is at an outdoor venue and the forecast gives 60% or more. Combines the forecast list with the picked hour, so a new tap updates it with no new call. False while no hour is picked or no forecast. | StateFlow<Boolean> |
| loadRain() | Private. Called from watchSlots. Cancels the old forecast call, clears the old list, makes no call for an indoor venue, otherwise asks WeatherRepository for the date and stores the list, or an empty list if it failed. | Venue, String, Job?, MutableStateFlow<List<Int?>> |
| distanceMetres (property) | Distance from the shared user position to the venue, or null if either is unknown. | StateFlow<Double?> |
| selectSlot(), selectSport(), setOpenGame() | Store the user's pick. | Int, String, Boolean |
| increaseSpots(), decreaseSpots() | Move the total spots up or down by one, kept between 2 and 10 by BookingForm. | Int |

### 4.18 BookingViewModel.kt

Handles a booking attempt for the Venue Detail screen, the only booking screen.

| Function | What it does | Data structures |
|---|---|---|
| bookSlot() | Gets the signed in user's ID and reports NotSignedIn if there is none. That ID is the host and the first player. Runs localCheck, and if it passes builds a confirmed booking with the ID venueId_date_slotHour and saves it through createBookingOnline. Open games start with the host in one spot. Reports Success, SlotTaken, AlreadyHasBooking, SlotInPast, NotSignedIn, NoNetwork or UnknownError. | Booking, StateFlow<BookingResult?> |
| changeBooking() | Changes a booking from My Bookings. Reports NotSignedIn if there is no user, runs localCheck leaving out the booking itself, then builds the changed booking with BookingChanges and saves it through changeBookingOnline. | Booking, StateFlow<BookingResult?> |
| joinGame() | Joins an open game from the Open Games tab. Reports NotSignedIn if there is no user and BookingChanged if this phone does not have the game. Runs localCheck with the game itself left out, so a game that has started or another booking at the same date and hour is refused, then joins through joinGameOnline. | String, Booking?, StateFlow<BookingResult?> |
| localCheck() | Private. The checks bookSlot, changeBooking and joinGame share: refuses a slot that has started, then fetches the confirmed bookings at that date and hour, leaves out the booking being changed, and checks the slot and user clash rules. Returns the problem, or null if all pass. | List<Booking>, String?, BookingResult? |
| clearResult() | Resets the result after the screen has shown it. | StateFlow<BookingResult?> |

### 4.19 MyBookingsViewModel.kt

Holds the Upcoming and Past lists for the My Bookings screen, each card carrying its venue name, and the cancel and edit checks for each card.

| Function | What it does | Data structures |
|---|---|---|
| myBookings (private property) | Maps the live bookings table to only the signed in user's bookings through BookingLists.forUser. The user is read each time Room changes, so a new sign in gets their own list. | Flow<List<Booking>> |
| cards (private property) | Combines the user's bookings and the venues table and pairs each booking with its venue name. Runs again when either changes. | Flow<List<Booking>>, Flow<List<Venue>>, Flow<List<BookingWithVenueName>> |
| upcoming (property) | Maps the cards to confirmed bookings that have not ended, soonest first. Starts as null while Room loads. | StateFlow<List<BookingWithVenueName>?> |
| past (property) | Maps the cards to ended, cancelled and completed bookings, newest first. Starts as null while Room loads. | StateFlow<List<BookingWithVenueName>?> |
| cancelFailed (property) | True after a cancel did not go through, for example with no network, so the screen shows an error. | StateFlow<Boolean> |
| canCancel() | Asks BookingLists.canCancel with the signed in user and the current time, so the screen knows whether to show Cancel. | Booking, Boolean |
| canEdit() | Asks BookingLists.canEdit the same way, for the Edit button. | Booking, Boolean |
| cancelBooking() | Cancels a booking in Firestore and Room through cancelBookingOnline, so the slot is free for every phone, and sets cancelFailed if it did not work. The lists update by themselves because they read Room live. | String, Boolean |
| clearCancelError() | Hides an old cancel error when the user moves on. | Boolean |

### 4.20 SlotCalculator.kt

Works out which hours at a venue are free on one date. Pure Kotlin, so it is unit tested without a device.

| Function | What it does | Data structures |
|---|---|---|
| buildSlots() | Returns one slot per opening hour on the chosen date, not free if a confirmed booking holds it or the hour has already started. | Venue, String, List<Booking>, Set<Int>, List<Slot> |
| withoutStarted() | Returns the same slots without the hours that have already started, so the screen only shows times that could still be booked. Taken hours stay in and show greyed out. | List<Slot>, String, Int |

### 4.21 SlotCalculatorTest.kt

Unit tests for the free slot rule.

| Function | What it does | Data structures |
|---|---|---|
| noBookings_everyHourIsFree() | Checks a venue open 9 to 22 gives 13 slots, all free. | List<Slot> |
| slotsRunFromOpeningToTheHourBeforeClosing() | Checks the first slot is the opening hour and the last is the hour before closing. | List<Slot> |
| confirmedBooking_takesOnlyItsHour() | Checks a confirmed booking takes its own hour and leaves the hours either side free. | Booking, List<Slot> |
| cancelledBooking_leavesHourFree() | Checks a cancelled booking does not block its hour. | Booking, List<Slot> |
| venueWithNoOpenHours_hasNoSlots() | Checks a venue with equal opening and closing hours gives an empty list. | List<Slot> |
| today_hoursAlreadyStartedAreNotFree() | Checks that today, hours up to the current hour are not free and later hours are. | List<Slot> |
| earlierDate_noHourIsFree() | Checks every slot on a date before today is not free. | List<Slot> |
| withoutStarted_today_dropsStartedHoursKeepsTakenOnes() | Checks started hours today are dropped and a taken hour still in the future is kept. | List<Slot> |
| withoutStarted_futureDay_keepsEverything() | Checks nothing is dropped on a later date. | List<Slot> |

### 4.22 BookingValidator.kt

The two double booking rules. Pure Kotlin, so it is unit tested without a device.

| Function | What it does | Data structures |
|---|---|---|
| slotTaken() | Returns true if a confirmed booking already holds this venue at the chosen date and hour. | String, List<Booking>, Boolean |
| userAlreadyBooked() | Returns true if the user hosts or plays in a confirmed booking at the chosen date and hour, at any venue. | String, List<Booking>, Boolean |

### 4.23 BookingValidatorTest.kt

Unit tests for the double booking rules.

| Function | What it does | Data structures |
|---|---|---|
| noBookings_slotIsFree() | Checks an empty list never blocks a slot. | List<Booking> |
| confirmedBookingAtSameVenue_slotIsTaken() | Checks a confirmed booking at the same venue blocks the slot. | Booking |
| confirmedBookingAtOtherVenue_slotIsFree() | Checks a booking at a different venue does not block the slot. | Booking |
| cancelledBookingAtSameVenue_slotIsFree() | Checks a cancelled booking does not block the slot. | Booking |
| userHostsBookingElsewhere_alreadyBooked() | Checks a user hosting at another venue at that time is blocked. | Booking |
| userIsPlayerInSomeoneElsesGame_alreadyBooked() | Checks a user who joined another host's game at that time is blocked. | Booking, List<String> |
| onlyOtherUsersBookings_notAlreadyBooked() | Checks other users' bookings do not block this user. | Booking |
| userCancelledTheirBooking_notAlreadyBooked() | Checks a user's cancelled booking does not block them. | Booking |

### 4.24 DateTimeHelper.kt

Helpers for the current date and hour, and the rule for a slot that has already started. Uses SimpleDateFormat and Calendar because java.time needs API 26.

| Function | What it does | Data structures |
|---|---|---|
| todayAsText() | Returns today's date as year first text, for example 2026-11-14. | String |
| currentHour() | Returns the current hour on a 24 hour clock. | Int |
| slotHasStarted() | Returns true if the date is before today, or is today and the slot hour is not after the current hour. | String, Int, Boolean |
| dateFromPickerMillis() | Turns the date picker's midnight UTC milliseconds into year first text, formatted in UTC so the day cannot shift. | Long, String |
| pickerMillisFromDate() | The reverse of dateFromPickerMillis. Turns year first text into midnight UTC milliseconds so the date picker can highlight the chosen day. Gives null if the text is not a date. | String, Long? |
| displayDate() | Turns 2026-12-03 into 03/12/2026 for the screen. | String |
| dateIsTodayOrLater() | Returns true if the date is today or later, so the picker can grey out past days. | String, Boolean |
| dayAfter() | Returns the next day's date text, rolling over the month and year, so a card can say Tomorrow. Worked out in UTC so a clock change cannot skip a day. | String, Calendar |
| weekLater() | Returns the date seven days on, rolling over the month and year. Quick Book uses it to move the last booking a week forward. Worked out in UTC like dayAfter. | String, Calendar |

### 4.25 DateTimeHelperTest.kt

Unit tests for the started slot rule and the date format.

| Function | What it does | Data structures |
|---|---|---|
| earlierDate_hasStarted() | Checks a slot on yesterday's date has started. | String |
| laterDate_hasNotStarted() | Checks a slot on tomorrow's date has not started. | String |
| todayEarlierHour_hasStarted() | Checks an earlier hour today has started. | Int |
| todayCurrentHour_hasStarted() | Checks the hour that is in progress counts as started. | Int |
| todayLaterHour_hasNotStarted() | Checks a later hour today has not started. | Int |
| earlierDateInLaterMonth_comparesAsDateNotNumber() | Checks 31 October counts as before 1 November in text comparison. | String |
| todayAsText_isYearFirstWithDashes() | Checks today's date matches the yyyy-MM-dd pattern. | String, Regex |
| dateFromPickerMillis_midnightUtcGivesThatDate() | Checks a known midnight UTC number gives 2026-12-01. | Long, String |
| pickerMillisFromDate_givesMidnightUtc() | Checks 2026-12-01 gives the same midnight UTC number. | String, Long |
| pickerMillisFromDate_roundTrip() | Checks a date turned into milliseconds and back is unchanged, on the night the clocks go forward. | String, Long |
| pickerMillisFromDate_badTextGivesNull() | Checks empty text gives null instead of a crash. | String, Long? |
| displayDate_isDayFirstWithSlashes() | Checks 2026-12-03 shows as 03/12/2026. | String |
| dateIsTodayOrLater_todayAllowedYesterdayNot() | Checks today is allowed and yesterday is not. | String, Boolean |
| dayAfter_endOfMonth() | Checks 30 November gives 1 December. | String |
| dayAfter_endOfYear() | Checks 31 December gives 1 January of the next year. | String |
| weekLater_acrossMonthEnd() | Checks 28 November gives 5 December. | String |

### 4.26 BookingWithVenueName.kt

A data class pairing a Booking with its venue's name for the My Bookings cards, so the bookings table needs no extra column. It has no functions.

### 4.27 BookingLists.kt

Builds the Upcoming and Past lists for My Bookings. Pure Kotlin, so it is unit tested without a device.

| Function | What it does | Data structures |
|---|---|---|
| addVenueNames() | Pairs every booking with its venue's name through a lookup by venue id, falling back to the id if the venue is missing. | List<Booking>, List<Venue>, MutableMap<String, String>, List<BookingWithVenueName> |
| hasPassed() | Returns true if the date is before today, or is today and the slot hour has ended. | String, Int, Boolean |
| upcoming() | Returns the confirmed bookings that have not ended, soonest first. | List<BookingWithVenueName> |
| past() | Returns every booking that has ended or is not confirmed, newest first, leaving out Moved ones because the booking they moved to is already listed. | List<BookingWithVenueName> |
| soonestFirst() | Private. Sorts bookings by date, then by hour. | List<BookingWithVenueName>, Comparator |
| forUser() | Keeps only the bookings whose players include the user, so games they host and games they joined. No signed in user gives an empty list. | List<Booking>, String?, List<Booking> |
| canCancel() | Returns true if the user is the host, the booking is Confirmed and its hour has not started, so the Cancel button shows. | Booking, String?, Boolean |
| canEdit() | Same as canCancel, and nobody else has joined, so moving the game never changes it for players who already said yes. | Booking, String?, Boolean |
| latestBooking() | Returns the user's latest booking by latest date then latest hour, skipping Moved ones. Null if there is none. Quick Book uses it. | List<Booking>, Booking? |
| isLater() | Private. Returns true if one booking is on a later date, or the same date at a later hour. | Booking, Boolean |

### 4.28 BookingListsTest.kt

Unit tests for venue names and the Upcoming and Past rules. Every test uses a fixed "now" of 15 November 2026 at 15:30.

| Function | What it does | Data structures |
|---|---|---|
| card() | Private helper. Builds a test booking card with only the id, date, hour and status set. | Booking, BookingWithVenueName |
| addVenueNames_matchesEachBookingToItsVenue() | Checks each booking gets its own venue's name and keeps its order. | List<Venue>, List<Booking> |
| addVenueNames_missingVenue_usesVenueId() | Checks a booking whose venue is missing shows the venue id. | List<Booking> |
| addVenueNames_noBookings_givesEmptyList() | Checks no bookings gives an empty list. | List<BookingWithVenueName> |
| earlierDate_hasPassed() | Checks a slot on an earlier date has passed. | String |
| laterDate_hasNotPassed() | Checks a slot on a later date has not passed. | String |
| todayEarlierHour_hasPassed() | Checks a slot that ended earlier today has passed. | Int |
| todayCurrentHour_hasNotPassed() | Checks a game in progress has not passed, unlike the started slot rule. | Int |
| upcoming_confirmedFutureBookings_soonestFirst() | Checks future confirmed bookings come back sorted by date, then hour. | List<BookingWithVenueName> |
| upcoming_leavesOutCancelledBooking() | Checks a cancelled booking is not upcoming. | BookingWithVenueName |
| upcoming_leavesOutBookingThatHasEnded() | Checks a booking that has ended is not upcoming. | BookingWithVenueName |
| upcoming_keepsGameInProgress() | Checks a game in progress stays upcoming. | BookingWithVenueName |
| past_endedAndCancelledBookings_newestFirst() | Checks ended and cancelled bookings come back newest first. | List<BookingWithVenueName> |
| past_leavesOutConfirmedFutureBooking() | Checks a confirmed future booking is not in Past. | BookingWithVenueName |
| everyBookingLandsInExactlyOneList() | Checks a mix of five bookings splits into two upcoming and three past with no overlap. | List<BookingWithVenueName> |
| forUser_keepsHostedAndJoinedGames_leavesOutOthers() | Checks a hosted game and a joined game are kept and someone else's game is left out. | List<Booking> |
| forUser_notSignedIn_givesEmptyList() | Checks no signed in user gives an empty list. | List<Booking>, String? |
| latest_laterDateWins_evenWithEarlierHour() | Checks latestBooking picks a later date even if its hour is earlier. | List<Booking> |
| latest_sameDate_laterHourWins() | Checks the later hour wins on the same date. | List<Booking> |
| latest_skipsMoved() | Checks a Moved booking is ignored even when its date is later. | List<Booking> |
| latest_noBookings_isNull() | Checks no bookings gives null, so Quick Book falls back to the nearest free slot. | List<Booking> |
| past_leavesOutMovedBookings() | Checks the old slot of a moved booking does not show in Past. | List<BookingWithVenueName> |
| canCancel_hostBeforeStart_isTrue() | Checks the host can cancel a confirmed booking that has not started. | Booking, Boolean |
| canCancel_notTheHost_isFalse() | Checks another user cannot cancel. It also stands for no signed in user, which is the same check. | Booking, Boolean |
| canCancel_gameInProgress_isFalse() | Checks a game that has started cannot be cancelled. | Booking, Boolean |
| canCancel_alreadyCancelled_isFalse() | Checks a booking that is not Confirmed cannot be cancelled again. | Booking, Boolean |
| canEdit_hostAloneBeforeStart_isTrue() | Checks the host can edit when nobody else has joined. | Booking, Boolean |
| canEdit_someoneJoined_isFalse() | Checks editing is blocked once another player has joined. | Booking, Boolean |

### 4.29 VenueWithDistance.kt

A data class pairing a Venue with its distance from the user in metres, for the ranked venue list. The distance is null when the user's position is not known. It is never saved. It has no functions.

### 4.30 VenueRanking.kt

Filters venues and sorts them nearest first. Pure Kotlin, so it is unit tested without a device.

| Function | What it does | Data structures |
|---|---|---|
| distanceInMetres() | Returns the straight line distance between two latitude and longitude points using the haversine formula. | Double |
| filterVenues() | Keeps the venues that offer the chosen sport and match the indoor or outdoor choice. A null choice means no filter. | List<Venue>, String?, Boolean? |
| rankVenues() | Filters the venues, works out each one's distance from the user and returns them nearest first. | List<Venue>, List<VenueWithDistance>, MutableList<VenueWithDistance> |

### 4.31 VenueRankingTest.kt

Unit tests for the distance formula, the venue filters and the nearest first ranking. Three test venues sit straight north of a pretend user, so a bigger latitude always means further away. They are given in the wrong order on purpose.

| Function | What it does | Data structures |
|---|---|---|
| samePoint_distanceIsZero() | Checks two identical points are zero metres apart. | Double |
| oneDegreeOfLatitude_isAbout111Kilometres() | Checks one degree of latitude comes out close to 111,195 metres. | Double |
| distance_isTheSameInBothDirections() | Checks the distance from A to B equals the distance from B to A. | Double |
| noFilters_keepsEveryVenue() | Checks two null filters keep every venue. | List<Venue> |
| sportFilter_keepsOnlyVenuesWithThatSport() | Checks only venues that list the sport are kept. | List<Venue> |
| sportFilter_matchesAVenueThatOffersSeveralSports() | Checks a sport listed second at a venue still matches. | List<String> |
| indoorTrue_keepsOnlyIndoorVenues() | Checks the indoor filter keeps only indoor venues. | Boolean? |
| indoorFalse_keepsOnlyOutdoorVenues() | Checks the outdoor filter keeps only outdoor venues. | Boolean? |
| sportAndIndoorTogether_bothMustMatch() | Checks a venue must match the sport and the indoor choice. | List<Venue> |
| sportNobodyOffers_givesEmptyList() | Checks a sport no venue offers gives an empty list. | List<Venue> |
| rankVenues_nearestFirst() | Checks venues given out of order come back nearest first. | List<VenueWithDistance> |
| rankVenues_distancesGrowDownTheList() | Checks each distance is bigger than the one before. | Double |
| rankVenues_storesTheRealDistance() | Checks the stored distance matches the real one, about 111 metres for 0.001 degrees. | VenueWithDistance |
| rankVenues_filtersBeforeRanking() | Checks venues that fail the filter are left out of the ranked list. | List<VenueWithDistance> |
| rankVenues_sameDistance_keepsTheOrderGiven() | Checks two venues at the same distance keep their input order. | List<Venue> |
| rankVenues_noVenues_givesEmptyList() | Checks no venues gives an empty list. | List<VenueWithDistance> |

### 4.32 OpenGameWithDistance.kt

A data class pairing an open game Booking with its venue name and the venue's distance from the user in metres, for the Open Games list. The distance is null when the position or the venue is not known. It is never saved. It has no functions.

### 4.33 OpenGameRanking.kt

Picks the open games a player can still join and sorts them nearest first, then soonest first. Pure Kotlin, so it is unit tested without a device.

| Function | What it does | Data structures |
|---|---|---|
| joinableGames() | Keeps bookings that are open games, Confirmed, have a free spot and have not started. Also drops a game the signed in user is already in, whether they host it or joined it, because there is nothing left for them to join. With no signed in user nothing is dropped for that reason. | List<Booking>, String? |
| rankOpenGames() | Filters the bookings with joinableGames, passing on the signed in user, adds each venue's name and distance, and sorts by distance, then date, then hour. | List<Booking>, List<Venue>, MutableMap<String, Venue>, List<OpenGameWithDistance>, Double?, String? |

### 4.34 UserLocation.kt

A data class holding the user's latitude and longitude together, so one cannot change without the other. It is never saved. It has no functions.

### 4.35 LocationRepository.kt

Holds the user's last known position for the whole app. PitchBookingApp builds one copy, so a position written by the Map tab can be read by every ViewModel.

| Function | What it does | Data structures |
|---|---|---|
| currentLocation (property) | Private. Holds the position, null until it is known or if permission is refused. | MutableStateFlow<UserLocation?> |
| location (property) | Read only view of the position that ViewModels combine into their own flows. | StateFlow<UserLocation?> |
| setLocation() | Stores a new position from the phone. | Double, UserLocation |

### 4.36 OpenGameRankingTest.kt

Unit tests for the open game filter and the open game ranking. Every test uses a fixed "now" of 1 December 2026 at 12:30. Two test venues sit straight north of a pretend user, so a bigger latitude means further away. There is one test per rule plus its boundary.

| Function | What it does | Data structures |
|---|---|---|
| game() | Private helper. Builds a joinable test game, open, Confirmed, 1 of 4 spots filled, tomorrow at 19:00, so each test changes only one field. | Booking |
| rankedIds() | Private helper. Ranks the games and returns only their ids, so a test can compare the order in one line. | List<Booking>, List<String> |
| normalOpenGame_isKept() | Checks a normal open game passes the filter. | List<Booking> |
| gameThatIsNotOpen_isDropped() | Checks a booking that is not an open game is dropped. | List<Booking> |
| cancelledGame_isDropped() | Checks a Cancelled game is dropped. | List<Booking> |
| fullGame_isDropped() | Checks a game with no spots left is dropped. | List<Booking> |
| gameWithOneSpotLeft_isKept() | Boundary check, 3 of 4 spots filled is still joinable. | List<Booking> |
| gameThatStartedThisHour_isDropped() | Checks a game today at the current hour is dropped. | List<Booking> |
| gameStartingNextHour_isKept() | Boundary check, a game today at the next hour is still joinable. | List<Booking> |
| nearestVenueFirst_evenWhenItsDateIsLater() | Checks distance beats date, and that the venue name and distance are filled in. | List<OpenGameWithDistance>, Double? |
| sameVenue_sortsByDateThenHour() | Checks games at one venue sort by date, then hour. | List<String> |
| unknownPosition_hasNoDistancesAndSortsByDateThenHour() | Checks a null position gives null distances and a date then hour order. | List<OpenGameWithDistance>, Double? |
| gameWithMissingVenue_showsTheVenueIdAndSortsLast() | Checks a game with no venue shows its venueId, has no distance and goes last. | List<OpenGameWithDistance> |
| gameTheUserIsIn_isDropped_otherGamesKept() | Checks a game with the user in its players is dropped and another game is kept. | List<Booking> |
| rankedGames_leaveOutTheUsersOwnGames() | Checks rankOpenGames passes the user on, so the Open Games tab leaves out the user's own games. | List<OpenGameWithDistance> |

### 4.37 OpenGamesViewModel.kt

Data for the Open Games tab. It joins the bookings, the venues and the shared position, and hands the screen the joinable games nearest first. The screen only draws the list.

| Function | What it does | Data structures |
|---|---|---|
| openGames (property) | Combines all bookings, all venues and the position, then calls OpenGameRanking.rankOpenGames with today's date and hour and the signed in user's ID, so the user's own games are left out. It is null while loading and an empty list when there are no games to join. | StateFlow<List<OpenGameWithDistance>?> |

### 4.38 SignUpValidator.kt

The sign up rules that need no network. Pure Kotlin, so it is unit tested without a device. The username taken check is not here because it needs Firestore.

| Function | What it does | Data structures |
|---|---|---|
| emailLooksValid() | Returns true if the email has no spaces, text before one @, and a dot with text on both sides in the part after it. A small pre-check, Firebase makes the final decision. | String, Boolean |
| passwordLongEnough() | Returns true if the password is at least 6 characters. | String, Boolean |
| passwordsMatch() | Returns true if the password and the confirm password are identical. | String, Boolean |
| usernameValid() | Returns true if the username is 3 to 20 characters and every one is a letter or a number. | String, Char, Boolean |

### 4.39 SignUpValidatorTest.kt

Unit tests for the sign up rules, one per rule and its boundary.

| Function | What it does | Data structures |
|---|---|---|
| normalEmail_looksValid() | Checks an ordinary email is accepted. | String |
| emailWithNoAtSign_isRejected() | Checks an email with no @ is refused. | String |
| emailWithNoDotAfterAt_isRejected() | Checks an email with no dot after the @ is refused. | String |
| emailWithTwoAtSigns_isRejected() | Checks an email with a second @ is refused. | String |
| passwordOfFiveCharacters_isTooShort() | Checks 5 characters is below the minimum. | String |
| passwordOfSixCharacters_isLongEnough() | Checks 6 characters is exactly enough. | String |
| samePasswordTwice_matches() | Checks two identical passwords match. | String |
| differentPasswords_doNotMatch() | Checks two different passwords do not match. | String |
| usernameOfTwoCharacters_isTooShort() | Checks 2 characters is below the minimum. | String |
| usernameOfThreeCharacters_isValid() | Checks 3 characters is the shortest allowed. | String |
| usernameOfTwentyCharacters_isValid() | Checks 20 characters is the longest allowed. | String |
| usernameOfTwentyOneCharacters_isTooLong() | Checks 21 characters is refused. | String |
| usernameWithASymbol_isRejected() | Checks a comma in the username is refused. | String |

### 4.40 User.kt

One signed in person, stored as a Firestore document in the users collection. It has no email or password field, because Firebase Auth holds those and other users must never see them. It is a plain data class, not a Room entity, so the database version does not change.

### 4.41 AuthResult.kt

What happened when the user tried to sign up, sign in or reset a password. A sealed class, so Success can carry the user ID. The screen turns each case into a message from strings.xml. The cases are Success, EmailInUse, UsernameTaken, WrongCredentials, NoNetwork and UnknownError. The local rules are not here, they are in SignUpValidator.

### 4.42 AuthRepository.kt

Talks to Firebase Auth and Firestore for sign up, sign in, sign out and password reset. The email and password only go to Firebase Auth. They are never saved or logged by us.

| Function | What it does | Data structures |
|---|---|---|
| currentUserId() | Returns the signed in user's Firebase ID, or null if nobody is signed in. Firebase remembers the user between launches. | String? |
| signUp() | Creates the Firebase account, reserves the username in a transaction and saves the User document. If the username is taken, or the Firestore write fails, the new account is deleted so no account is left without a username. | String, AuthResult |
| signIn() | Signs in with an email and password and returns Success with the user ID, or the matching error. | String, AuthResult |
| signOut() | Signs out of Firebase. The auth state listener in PitchBookingApp then stops the booking listener and empties the cached bookings. | None |
| sendPasswordReset() | Asks Firebase to email a reset link. An email with no account also gives Success, so the answer never shows which emails have accounts. Any other failure becomes NoNetwork or UnknownError. | String, AuthResult |
| getUsername() | Reads only the username field of one users document, for the Settings header. Returns null if the document is missing or cannot be read, so the screen shows no name instead of failing. | String, String? |
| reserveUsernameAndSaveUser() | One Firestore transaction. If the lower case username document exists it returns false, otherwise it writes the usernames document and the User document and returns true. | String, Boolean, User |
| resultForError() | Turns a Firebase exception into an AuthResult. A wrong password and an unknown email give the same result. | Exception, AuthResult |

### 4.43 AuthFieldErrors.kt

Which sign up fields the local checks rejected, so the screen can show an error under each one. All false means everything passed. It lives in the viewmodel package because it is only for the screen and is never saved.

| Function | What it does | Data structures |
|---|---|---|
| hasErrors() | Returns true if any one field failed. The ViewModel uses it to decide whether to call Firebase. | Boolean |

### 4.44 AuthViewModel.kt

Data for the Sign In and Sign Up screens. It checks the form with SignUpValidator first and only then asks AuthRepository to talk to Firebase. It exposes the last result, a loading flag and the field errors.

| Function | What it does | Data structures |
|---|---|---|
| authResult (property) | The last answer from Firebase. It is null until something has been tried. | StateFlow<AuthResult?> |
| loading (property) | True while we wait for Firebase. | StateFlow<Boolean> |
| fieldErrors (property) | Which sign up fields failed the local checks. | StateFlow<AuthFieldErrors> |
| signUp() | Clears the last Firebase answer, runs the four local rules, stops with field errors if any fail, and otherwise calls the repository inside a coroutine. | String, AuthFieldErrors, AuthResult |
| signIn() | Clears the last Firebase answer, checks only the email shape locally, then calls the repository. A wrong password is only known to Firebase. | String, AuthResult |
| resetResult (property) | The last answer to a password reset, kept apart from authResult so a reset Success is never taken for a sign in. Null until a reset is tried. | StateFlow<AuthResult?> |
| sendPasswordReset() | Clears the last reset answer, checks only the email shape locally, then asks the repository to send the reset link inside a coroutine. Uses the same loading flag and email error as signIn. | String, AuthResult |
| signOut() | Signs out through the repository and clears the result. The cached bookings are cleared by the auth state listener in PitchBookingApp. | None |
| currentUserId() | Returns the signed in user's ID or null, so navigation can pick Login or the Map on start. | String? |
| clearResult() | Sets both results back to null and clears the field errors, so a message is not shown twice. | None |

### 4.45 VenueFilters.kt

The rules behind the map filter sheet. Pure Kotlin, so it is unit tested without a device. The distance limit is taken in metres so this file does not depend on the ViewModel.

| Function | What it does | Data structures |
|---|---|---|
| filterBySports() | Keeps venues that offer at least one ticked sport. null keeps every venue and an empty set keeps none. | List<Venue>, Set<String>? |
| filterByDistance() | Keeps venues within the limit, including one exactly on it. A null limit keeps all, and a venue with no distance is always kept. | List<VenueWithDistance>, Double? |
| allSports() | Lists every sport offered by any venue, once each, A to Z. | List<Venue>, List<String> |
| filterBySearch() | Keeps venues whose name, address or one of its sports contains the search text, ignoring capitals and spaces at the ends. Blank text keeps every venue. | List<Venue>, String |
| matchesSearch() | Private. Returns true if the venue's name, address or one of its sports contains the text, ignoring capitals. | Venue, String, Boolean |

### 4.46 VenueFiltersTest.kt

Unit tests for the map filter rules, one per rule plus the distance boundary. The three test venues match VenueRankingTest.

| Function | What it does | Data structures |
|---|---|---|
| sportsNull_keepsEveryVenue() | Checks untouched checkboxes remove nothing. | List<Venue> |
| severalTickedSports_keepsVenuesWithAnyOfThem() | Checks two ticked sports keep both venues, each matching only through its second sport. | Set<String> |
| emptySet_givesEmptyList() | Checks nothing ticked gives no venues. | Set<String> |
| noLimit_keepsEveryVenue() | Checks a null limit keeps even a venue 50 km away. | List<VenueWithDistance> |
| exactlyOnTheLimit_isKept_andJustOver_isRemoved() | Checks 1000 m is kept and 1000.1 m is removed with a 1000 m limit. | List<VenueWithDistance> |
| unknownDistance_isKept() | Checks a venue with no distance stays when there is a limit. | VenueWithDistance |
| allSports_eachSportOnce_inAToZOrder() | Checks a sport at two venues appears once and the list is A to Z. | List<String> |
| search_blank_keepsEveryVenue() | Checks a blank search keeps every venue. | List<Venue> |
| search_matchesNameIgnoringCapitals() | Checks a search matches a venue name whatever the capitals. It also stands for the address, which is checked the same way. | List<Venue> |
| search_noMatch_givesEmptyList() | Checks a search that matches nothing gives an empty list. | List<Venue> |
| search_matchesAnySport() | Checks a search matches a venue by one of its sports. | List<Venue> |

### 4.47 AuthMessages.kt

Picks the strings.xml message the Register and Login screens show for a Firebase answer. It returns a string ID rather than text, so it runs in a plain unit test.

| Function | What it does | Data structures |
|---|---|---|
| authErrorMessage() | Returns the string ID for EmailInUse, UsernameTaken, WrongCredentials, NoNetwork or UnknownError, and null for Success or when nothing has been tried. The sealed class means every case must be covered. | AuthResult?, Int? |

### 4.48 AuthMessagesTest.kt

Unit tests for authErrorMessage. The Firebase error cases share one code path, so one of them stands for the rest.

| Function | What it does | Data structures |
|---|---|---|
| nothingTriedYet_hasNoMessage() | Checks null gives no message. | AuthResult? |
| success_hasNoMessage() | Checks Success gives no message. | AuthResult.Success |
| usernameTaken_givesUsernameTakenMessage() | Checks UsernameTaken gives the username taken string. | Int? |

### 4.49 BookingForm.kt

The small rules behind the booking form on Venue Detail, with no Android code so they run in a plain unit test.

| Function | What it does | Data structures |
|---|---|---|
| MIN_SPOTS, MAX_SPOTS (constants) | The lowest and highest total spots for an open game, 2 and 10. | Int |
| changeSpots() | Adds a change of 1 or -1 to the spots and keeps the result between 2 and 10. | Int |
| keepSelectionIfFree() | Returns the selected hour if that slot is still free, otherwise null. Stops a slot someone else just took staying selected. | Int?, List<Slot> |
| readyToBook() | Returns true only when both a time and a sport are picked, which is when Book is enabled. | Int?, String?, Boolean |

### 4.50 BookingFormTest.kt

Unit tests for the booking form rules.

| Function | What it does | Data structures |
|---|---|---|
| changeSpots_stopsAtTheLowestAndHighest() | Checks minus at 2 and plus at 10 change nothing. | Int |
| changeSpots_movesByOneInTheMiddle() | Checks plus from 4 gives 5. | Int |
| keepSelectionIfFree_keepsAFreeSlot() | Checks a free selected hour is kept. | Int?, List<Slot> |
| keepSelectionIfFree_dropsATakenSlot() | Checks a taken selected hour becomes null. | Int?, List<Slot> |
| keepSelectionIfFree_nothingSelectedStaysNull() | Checks null in gives null out. | Int?, List<Slot> |
| readyToBook_needsBothASlotAndASport() | Checks Book is only ready with both a time and a sport. | Int?, String?, Boolean |

### 4.51 BookingMessages.kt

Picks the strings.xml message Venue Detail shows under the Book button for a booking result. It returns a string ID, so it runs in a plain unit test, the same as AuthMessages.

| Function | What it does | Data structures |
|---|---|---|
| bookingMessage() | Returns the string ID for SlotTaken, AlreadyHasBooking, SlotInPast, NotSignedIn, NoNetwork, UnknownError, BookingChanged or GameFull, and null for Success or when nothing has been tried. The sealed class means every case must be covered. | BookingResult?, Int? |

### 4.52 BookingMessagesTest.kt

Unit tests for bookingMessage. The error cases share one code path, so a few of them stand for the rest.

| Function | What it does | Data structures |
|---|---|---|
| nothingTriedYet_hasNoMessage() | Checks null gives no message. | BookingResult? |
| success_hasNoErrorMessage() | Checks Success gives no error message. | BookingResult.Success |
| slotTaken_givesSlotTakenMessage() | Checks SlotTaken gives the slot taken string. | Int? |
| notSignedIn_givesNotSignedInMessage() | Checks NotSignedIn gives the sign in string. | Int? |
| noNetwork_givesNoNetworkMessage() | Checks NoNetwork gives the no network string. It stands for UnknownError too. | Int? |
| bookingChanged_givesBookingChangedMessage() | Checks BookingChanged gives its own new string. | Int? |
| gameFull_givesGameFullMessage() | Checks GameFull gives its own new string. | Int? |

### 4.53 BookingIds.kt

Builds the ID a booking is saved under in both Room and Firestore.

| Function | What it does | Data structures |
|---|---|---|
| bookingDocId() | Joins the venue ID, date and hour with underscores, for example stoneybatter-astro_2026-12-03_19. One ID per slot is what lets the transaction refuse a second booking. | String, Int |

### 4.54 BookingIdsTest.kt

Unit test for the booking ID.

| Function | What it does | Data structures |
|---|---|---|
| bookingDocId_joinsVenueDateAndHourWithUnderscores() | Checks the ID is venue, date and hour joined with underscores, the form the Firestore rules expect. | String |

### 4.55 MapFilters.kt

Holds the map filters for the whole app. PitchBookingApp builds one copy, so the map and the View all list read and change the same values. It has no functions, only four properties: selectedSports (MutableStateFlow<Set<String>?>, null means every sport), indoor (MutableStateFlow<Boolean?>, null means either), maxDistanceKm (MutableStateFlow<Int>, starting at 25 which means no limit) and searchText (MutableStateFlow<String>, empty means no search).

### 4.56 BookingChanges.kt

The rules for changing a booking from My Bookings. The host can move it to another date or time and make a private game open, but an open game never goes back to private. Pure Kotlin, so it is unit tested without a device.

| Function | What it does | Data structures |
|---|---|---|
| hasChanges() | Returns true if the user picked a different date or time, or turned the open game switch on for a private game. | Booking, String, Int, Boolean |
| changedBooking() | Builds the booking as it will be after the change, with a new id from the venue, date and hour. An open game keeps its spots, and a private game made open takes the picked spots with the host in the first one. | Booking, String, Int, Boolean |

### 4.57 BookingChangesTest.kt

Unit tests for the change booking rules, one per rule.

| Function | What it does | Data structures |
|---|---|---|
| hasChanges_sameEverything_isFalse() | Checks nothing picked differently is not a change. | Booking, Boolean |
| hasChanges_newTime_isTrue() | Checks a new time is a change. It also stands for a new date, which is the same rule. | Booking, Boolean |
| hasChanges_privateMadeOpen_isTrue() | Checks turning a private game open is a change. | Booking, Boolean |
| hasChanges_openGameSwitchOn_isFalse() | Checks the switch on for a game that is already open is not a change. | Booking, Boolean |
| changedBooking_newTime_getsNewIdAndKeepsTheRest() | Checks a moved booking gets the new id and keeps its venue, sport, host and players. | Booking |
| changedBooking_privateMadeOpen_takesPickedSpotsAndHostFillsOne() | Checks a private game made open takes the picked spots with one filled. | Booking |
| changedBooking_openGame_neverGoesPrivate() | Checks an open game stays open even with the switch off. | Booking |

### 4.58 GameJoin.kt

The rules for joining an open game. Pure Kotlin, so it is unit tested without a device. The Firestore transaction in BookingRepository reads the game and asks this what to do with it.

| Function | What it does | Data structures |
|---|---|---|
| checkJoin() | Returns the reason the user cannot join, or null if they can. A missing game, or one that is cancelled, moved or not open, gives BookingChanged. A user already in the game, which includes the host, gives AlreadyHasBooking. A game with every spot taken gives GameFull. | Booking?, String, BookingResult? |
| withPlayer() | Returns the game as it is once the user has joined, the same booking with the user added to the end of playerIds and one more spot filled. | Booking, String, List<String> |

### 4.59 GameJoinTest.kt

Unit tests for the join rules, one per rule and boundary. Every test starts from an open game with 4 spots and 2 filled.

| Function | What it does | Data structures |
|---|---|---|
| missingGame_isBookingChanged() | Checks a game that is not in Firestore gives BookingChanged. | Booking? |
| cancelledGame_isBookingChanged() | Checks a cancelled game gives BookingChanged. It also stands for a game that is not open, which is the same check. | Booking |
| alreadyInTheGame_isAlreadyHasBooking() | Checks a user who is already a player is refused. | Booking |
| everySpotTaken_isGameFull() | Checks 4 of 4 spots is refused, right on the limit. | Booking |
| oneSpotLeft_canJoin() | Checks 3 of 4 spots can still be joined, one under the limit. | Booking |
| withPlayer_addsTheUserAndOneSpot() | Checks the user is added to the end of the players, one spot more is filled and nothing else on the booking changes. | Booking, List<String> |

### 4.60 JoinNotification.kt

The rule for when the host is told that someone joined their game. Pure Kotlin, so it is unit tested without a device. The booking listener asks it for each booking that changed.

| Function | What it does | Data structures |
|---|---|---|
| shouldNotify() | Returns true if the signed in user hosts the game and more players are in it than in the row Room had before. It uses the players and not the filled spots, because the host making a private game open also changes the filled spots and that is not a join. No signed in user, a game someone else hosts, or no old row all give false. | Booking?, Booking, String?, Boolean |

### 4.61 JoinNotificationTest.kt

Unit tests for when the host is told someone joined, one per rule and boundary. Every test is from the point of view of the user "me".

| Function | What it does | Data structures |
|---|---|---|
| someoneJoinedMyGame_notifies() | Checks a new player in the host's own game gives true. | Booking |
| gameSomeoneElseHosts_doesNotNotify() | Checks a game another user hosts gives false. It also stands for no signed in user, which is the same check. | Booking |
| hostMakingTheGameOpen_doesNotNotify() | Checks turning a private game open, where the filled spots go from 0 to 1 but no player is added, gives false. | Booking |
| noOldRow_doesNotNotify() | Checks a game Room had no row for gives false. | Booking? |

### 4.62 JoinNotifier.kt

Shows the "Someone joined your game" notification. The rule for when is in JoinNotification, so this class only does the Android part.

| Function | What it does | Data structures |
|---|---|---|
| createChannel() | Creates the notification channel on Android 8 and later, where a notification must belong to one. Older phones skip it. Called once at app start. | NotificationChannel, NotificationManager |
| showJoined() | Shows the notification for one game with the filled and total spots, and opens the app when tapped. Does nothing if notifications are off or the permission was refused. The notification ID comes from the booking ID, so a second join on the same game replaces the first. | Booking, Intent, PendingIntent, NotificationCompat |

### 4.63 ThemeSettings.kt

Holds the ThemeMode enum (System, Light or Dark) and remembers the user's choice in SharedPreferences, so it stays after the app closes. Written by Jonah, tidied by Seamus with every name unchanged.

| Function | What it does | Data structures |
|---|---|---|
| themeMode (property) | The current choice as a live value. MainActivity watches it and recolours the app when it changes. | StateFlow<ThemeMode> |
| setThemeMode() | Saves the new choice to SharedPreferences and updates themeMode. | ThemeMode, SharedPreferences |
| loadSavedThemeMode() | Private. Reads the saved name and turns it back into a ThemeMode, falling back to System if nothing is saved or the value is unknown. | String, ThemeMode |

### 4.64 SettingsViewModel.kt

Data for the Settings screen: the signed in user's name and the theme choice.

| Function | What it does | Data structures |
|---|---|---|
| themeMode (property) | Passes on the saved theme choice from ThemeSettings. | StateFlow<ThemeMode> |
| username (property) | The signed in user's username for the Settings header. Null while it loads, when nobody is signed in or when it cannot be read. | StateFlow<String?> |
| setThemeMode() | Saves a new theme choice through ThemeSettings. | ThemeMode |
| loadUsername() | Private. Runs once when the ViewModel is made. Gets the signed in user's ID and, if there is one, reads their username through AuthRepository in viewModelScope. | String?, StateFlow<String?> |

### 4.65 QuickBookSuggestion.kt

A data class for the one slot Quick Book suggests: venue ID and name, date, slot hour and sport. It is never saved, it is worked out again when the bookings or filters change. It has no functions.

### 4.66 QuickBook.kt

Works out the one slot Quick Book suggests. Pure Kotlin, so it is unit tested without a device. It reuses the slot, filter and ranking rules instead of repeating them.

| Function | What it does | Data structures |
|---|---|---|
| firstFreeHour() | Private. Returns the first free hour at one venue on one date from a given hour on, using SlotCalculator. Null if the rest of the day is taken or started. | Venue, List<Booking>, Int? |
| fromLastBooking() | Skips the user's latest booking if its sport is not ticked, its venue fails the indoor choice, or, when the position is known, its venue is past the distance limit. Otherwise moves it forward a week at a time until it is after today, then picks the same hour or the next free one, same venue and sport. Null if there is no booking, it is filtered out, the venue is gone or nothing is free that day. | Booking?, List<Venue>, Set<String>?, Double?, QuickBookSuggestion? |
| nearestFreeSlot() | Filters venues by the ticked sports and indoor choice, sorts them nearest first and drops any past the distance limit when the position is known, and returns the first one with a free hour today. | List<Venue>, Set<String>?, Double?, QuickBookSuggestion? |
| sportToSuggest() | Private. Picks the venue's first ticked sport, or its first sport if no sport filter is on. | Venue, Set<String>?, String |
| suggest() | The one function the ViewModel calls. Tries fromLastBooking first and falls back to nearestFreeSlot. Null means nothing to suggest, so the map button shows a popup. | List<Booking>, List<Venue>, QuickBookSuggestion? |

### 4.67 QuickBookTest.kt

Unit tests for Quick Book, one per rule and boundary. Every test uses the same fixed time, 24 November 2026 at 14:00, and two venues open 9 to 22.

| Function | What it does | Data structures |
|---|---|---|
| booking() | Private helper. Builds a confirmed booking from only the venue, date and hour a test needs. | Booking |
| lastBooking_movesAWeekOn() | Checks a booking from last Friday at 19:00 is suggested this Friday at 19:00, same venue and sport. | Booking, QuickBookSuggestion |
| oldBooking_jumpsWholeWeeksPastToday() | Checks a booking from four weeks ago jumps whole weeks to the first matching day after today. | Booking, String |
| bookingToday_goesToNextWeek() | Checks a booking dated today goes to next week, across the month end, because today is not after today. | Booking, String |
| sameHourTaken_givesNextHour() | Checks that when another user has the same hour, the next hour that day is suggested. | List<Booking>, Int |
| everyLaterHourTaken_fallsBackToNearestFree() | Checks that when every hour from the last booking's hour on is taken, suggest falls back to the nearest free slot today. | MutableList<Booking>, QuickBookSuggestion |
| noHistory_givesNearestVenueWithTickedSport() | Checks a user with no bookings gets the nearest venue with a ticked sport, at the first hour that has not started, with the ticked sport rather than the venue's first one. | Set<String>, QuickBookSuggestion |
| nearestVenueFull_movesToNextVenue() | Checks that when the nearest venue has nothing left today, the next nearest is suggested. | MutableList<Booking>, String |
| nothingFreeAnywhere_givesNull() | Checks that at 21:00, when the last slot has started everywhere, there is no suggestion. | QuickBookSuggestion? |
| lastBookingSportUnticked_fallsBackToNearestFree() | Checks a football last booking is skipped when only basketball is ticked, and the nearest basketball venue today is suggested instead. | Set<String>, QuickBookSuggestion |
| lastBookingVenueFilteredOut_fallsBackToNearestFree() | Checks a last booking at an outdoor venue is skipped when indoor only is chosen, and an indoor venue today is suggested instead. | Boolean?, QuickBookSuggestion |
| lastBookingVenueTooFar_fallsBackToNearestFree() | Checks a last booking about 7 km away is skipped with a 1 km limit, and the venue the user is standing on is suggested today instead. | Double?, QuickBookSuggestion |
| onlyFreeVenueTooFar_givesNull() | Checks that when the close venue is full and the only free one is past the limit, there is no suggestion. | MutableList<Booking>, QuickBookSuggestion? |
| noPosition_ignoresDistanceLimit() | Checks the distance limit is ignored with no position, so the last booking is still suggested, the same as the map. | QuickBookSuggestion |
| noSportsTicked_givesNull_evenWithLastBooking() | Checks that with every sport unticked there is no suggestion, even with a last booking, so the map shows the popup. | Set<String>, QuickBookSuggestion? |

### 4.68 RainCheck.kt

The rain rule for outdoor bookings. Pure Kotlin, so it is unit tested without a device or network.

| Function | What it does | Data structures |
|---|---|---|
| rainLikely() | True if the rain chance is 60 or more. A missing number gives false, so a gap in the forecast shows no warning. | Int?, Boolean |
| rainLikelyAtHour() | Reads the entry for the booked hour from the 24 entry list for one date (hour 19 is index 19) and passes it to rainLikely. An empty or short list gives false. | List<Int?>, Int, Boolean |

### 4.69 RainCheckTest.kt

Unit tests for the rain rule, one per rule and boundary.

| Function | What it does | Data structures |
|---|---|---|
| rainLikely_warnsAtSixtyButNotFiftyNine() | Checks 59 gives no warning and 60 does. | Int |
| rainLikely_nullIsNoWarning() | Checks a gap in the forecast gives no warning. | Int? |
| rainLikelyAtHour_readsTheBookedHour() | Checks the list is read at the booked hour, so 19 warns and 18 does not. | List<Int?> |
| rainLikelyAtHour_emptyOrShortListIsNoWarning() | Checks an empty list and an hour past the end give no warning and no crash. | List<Int?> |

### 4.70 WeatherRepository.kt

Asks Open-Meteo for the hourly rain chance at a venue on one date. The only file that touches the network for weather. It uses HttpURLConnection and org.json, so no new library and no key.

| Function | What it does | Data structures |
|---|---|---|
| getHourlyRain() | Suspend function that runs on the IO threads. Builds the forecast address for one date at the venue coordinates, with a 5 second timeout, and reads the precipitation probability list. A json null becomes a null entry. Returns null if the answer is not 200, the call fails or the answer is not the expected shape, and logs the failure to Logcat. | Double, String, List<Int?>? |

### 4.71 notifications.kt

Asks for the notification permission once after sign in, on Android 13 and later. It copies the shape of the location permission in location.kt. It lives in components/ (Jonah's folder), the item was moved to Seamus.

| Function | What it does | Data structures |
|---|---|---|
| AskNotificationPermission() | Composable that draws nothing. Does nothing before Android 13. Otherwise, when MainMenuScreen first appears, it checks if POST_NOTIFICATIONS is already granted and if not shows the system popup once. A remembered flag that survives rotation stops it asking again. The answer is ignored, because JoinNotifier checks areNotificationsEnabled every time it shows a notification. | Boolean |

### 4.72 ShakeDetector.kt

The shake rule. Pure Kotlin with no Android, so it is unit tested without a device. It only looks at the numbers it is given.

| Function | What it does | Data structures |
|---|---|---|
| isShake() | Takes the total size of the three accelerometer readings, divides by 9.81 to get g (a still phone reads 1 g from gravity) and returns true at 2.5 g or more. | Float, Boolean |
| cooledDown() | True if at least one second has passed since the last shake. One shake sends many readings, so without this it would open Quick Book several times. | Long, Boolean |

### 4.73 ShakeDetectorTest.kt

Unit tests for the shake rule, one rule each.

| Function | What it does | Data structures |
|---|---|---|
| isShake_stillPhoneNoButHardShakeYes() | Checks a still phone (1 g) is not a shake and 2.5 g is. | Float |
| cooledDown_trueAtOneSecondNotBefore() | Checks 999 millis after the last shake is too soon and 1000 is enough. | Long |

### 4.74 shake.kt

Reads the accelerometer while a screen is open and calls a function once per shake. It copies the shape of UserLocationEffect in location.kt. It lives in components/ (Jonah's folder), the item was moved to Seamus.

| Function | What it does | Data structures |
|---|---|---|
| ShakeEffect() | Composable that draws nothing. When it appears it registers a listener on the accelerometer, and the listener passes each reading to ShakeDetector. On a shake it calls the newest onShake, kept fresh with rememberUpdatedState. When the screen goes away onDispose unregisters the listener, so the sensor is never left running. A phone with no accelerometer registers nothing. | () -> Unit, FloatArray, Long |

### 4.75 MainActivity.kt

The one activity. It reads the saved theme choice and wraps the whole app in AppTheme with light or dark colours.

| Function | What it does | Data structures |
|---|---|---|
| onCreate() | Collects the theme choice from ThemeSettings, turns System, Light or Dark into a dark or light flag (System asks the phone), and shows AppNavigation inside AppTheme. The app recolours as soon as the choice changes. | StateFlow<ThemeMode>, Boolean |

### 4.76 AppNavigation.kt

The outer navigation, between Sign In, Sign Up and the main screen with the tabs.

| Function | What it does | Data structures |
|---|---|---|
| AppNavigation() | Starts on the main screen if Firebase still has a signed in user and on Sign In otherwise, worked out once with remember. Holds the three routes, and pops Sign In and Sign Up off the back stack once signed in, and the main screen once logged out, so Back never returns to them. | NavController, String routes |
| Routes (object) | The three route names, register, login and menu, kept in one place so they are never mistyped. | String constants |

### 4.77 TabNavigation.kt

How a tab is opened from the bottom bar.

| Function | What it does | Data structures |
|---|---|---|
| navigateToTab() | Extension on NavController. Goes back to the start tab saving the state of the tab being left, opens the new one restoring its saved state, and never stacks a second copy of the same tab. So each tab keeps its scroll position and tapping a tab twice does nothing. | NavController, String route |

### 4.78 MainMenuScreen.kt

The main screen once signed in: the top bar, the bottom bar and the tab navigation between them.

| Function | What it does | Data structures |
|---|---|---|
| MainMenuScreen() | Asks for the notification permission once, picks the top bar title from the current route, and draws the Settings cog and the three bottom tabs. The Map tab stays lit on View all and Venue Detail. The inner NavHost holds the Map, View all, Venue Detail, Open Games, My Bookings and Settings routes, and reads the venueId, the Quick Book date, hour and sport, and View all's focusSearch flag back out of the route. | NavController, NavBackStackEntry, String, Int, Boolean |
| TabRoutes (object) | The route names for the tabs and screens inside the main screen. VENUE_DETAIL has the venueId in the path and the Quick Book extras as optional arguments after the ?, and VENUE_LIST has the optional focusSearch. | String constants |
| TabRoutes.venueList() | Builds the View all route with focusSearch true or false. | Boolean, String |
| TabRoutes.venueDetail() | Builds the Venue Detail route for one venue, leaving the Quick Book extras out so they take their defaults. | String |
| TabRoutes.quickBook() | Builds the Venue Detail route with the date, hour and sport filled in, for the Quick Book button and the shake. | String, Int |

### 4.79 LoginScreen.kt

The Sign In screen, with the Forgot password link.

| Function | What it does | Data structures |
|---|---|---|
| LoginScreen() | Holds the typed email and password, and shows the email error, any Firebase error above the button, a spinner while loading and the reset link message. Log in calls signIn and goes to the main screen once the result is Success. Forgot password calls sendPasswordReset with the typed email, whose answer is read from resetResult so it never counts as a sign in. All messages are cleared when the screen closes. | String, StateFlow<AuthResult?>, AuthFieldErrors |

### 4.80 RegisterScreen.kt

The Sign Up screen.

| Function | What it does | Data structures |
|---|---|---|
| RegisterScreen() | Holds the four typed fields and shows each local error under its own field. Email in use and username taken also show under their field, and no network or an unknown error show above the button. Register is turned off while loading so it cannot be pressed twice, and Success goes to the main screen. | String, StateFlow<AuthResult?>, AuthFieldErrors |

### 4.81 MapScreen.kt

The Map tab: the Google map with a marker per venue, the search bar, filters, Quick Book and the bottom button.

| Function | What it does | Data structures |
|---|---|---|
| MapScreen() | Collects the filtered venues, filters, search text and Quick Book suggestion from VenueListViewModel. Asks for location, hands the first position to the ViewModel and centres the camera on it once, starting from Dublin. Draws the markers, the loading and empty states, the search bar that opens View all, the filter sheet, and one bottom button that says Open venue while a marker is selected and View all otherwise. The Quick Book button and ShakeEffect share one lambda that opens Venue Detail with the suggestion or the nothing to suggest popup. The map uses Google's dark style when the app's background is dark. | List<VenueWithDistance>?, QuickBookSuggestion?, Set<String>, CameraPositionState, String? |

### 4.82 VenueListScreen.kt

View all, the text version of the map.

| Function | What it does | Data structures |
|---|---|---|
| VenueListScreen() | Shows the same filtered venues as the map as cards in a LazyColumn keyed by venue ID, under a bar with the filter button, a search box that filters as the user types, and Back to map. When opened from the map's search bar it puts the cursor in the search box once, remembered so coming back from a venue does not open the keyboard again. Uses the same filter sheet and loading and empty states as the map. | List<VenueWithDistance>?, String, FocusRequester |

### 4.83 VenueDetailScreen.kt

The one booking screen, for a normal venue tap and for Quick Book.

| Function | What it does | Data structures |
|---|---|---|
| VenueDetailScreen() | Loads the venue once, through startQuickBook if Quick Book sent a date, hour and sport and loadVenue otherwise. Shows Venue not found or a spinner until the venue is ready. Then shows the venue card, time chips with taken hours greyed out, the rain line, sport chips, the open game switch and spots stepper, with the result, the booking summary and the Back to map and Book buttons pinned at the bottom. Book stays off until a time and a sport are picked. Any change clears the last result. | Venue?, List<Slot>, Int?, String?, Boolean, BookingResult? |

### 4.84 OpenGamesScreen.kt

The Open Games tab.

| Function | What it does | Data structures |
|---|---|---|
| OpenGamesScreen() | Shows the joinable games from OpenGamesViewModel as cards, with a spinner while loading and No open games to join when empty. Join calls joinGame. A failed join shows its message above the list. A successful join shows nothing, the game leaves the list and appears in My Bookings. | List<OpenGameWithDistance>?, BookingResult? |

### 4.85 MyBookingsScreen.kt

The My Bookings tab, with Upcoming and Past.

| Function | What it does | Data structures |
|---|---|---|
| MyBookingsScreen() | Switches between the Upcoming and Past lists with two tabs, and shows Edit and Cancel only on Upcoming cards the ViewModel allows. Keeps only the ID of the booking being edited or cancelled, in rememberSaveable, so a rotation keeps the sheet or popup open, and forgets an ID that has left the list. Cancel opens a confirm popup with a stronger warning for an open game. A failed cancel shows an error above the list. | List<BookingWithVenueName>?, Int, String? |

### 4.86 EditBookingSheet.kt

The sheet that slides up from My Bookings to change a booking.

| Function | What it does | Data structures |
|---|---|---|
| EditBookingSheet() | Fills the form with the booking through startEditing, then shows the date, the time chips and, for a private game, the open game switch and spots. An open game shows that it stays open. Save changes stays off until a time is picked and something differs from the booking, then calls changeBooking. Success closes the sheet, an error shows under the button, and the result is cleared when the sheet closes. | Booking, List<Slot>, Int?, Boolean, BookingResult? |

### 4.87 SettingsScreen.kt

The Settings screen.

| Function | What it does | Data structures |
|---|---|---|
| SettingsScreen() | Shows who is signed in, the theme chips (System, Light, Dark), the language picker and Log out at the bottom. Picking a theme saves it at once. Log out signs out of Firebase and then goes back to Sign In. | ThemeMode, String? |

### 4.88 bars.kt

The top bar, the bottom bar and the tabs inside a page.

| Function | What it does | Data structures |
|---|---|---|
| AppTopBar() | The bar along the top of the main screen, with the page title in the middle, the app name on the left and any buttons on the right, and a line in the primary colour along its bottom edge. | String, composable slots |
| AppNameText() | The small Kickabout text on the left of the top bar. | String |
| AppTabs() | Tabs along the top of a page, like Upcoming and Past. Takes the titles and the open tab's position and hands back the tapped one. | List<String>, Int |
| AppBottomBar() | The bottom navigation bar with a line along its top edge, holding the AppNavBarItems. | composable slot |
| AppNavBarItem() | One bottom bar tab. Its label is also the icon's content description for TalkBack. | String, ImageVector, Boolean |

### 4.89 buttons.kt

The buttons used across the app, so they all look the same.

| Function | What it does | Data structures |
|---|---|---|
| AppButton() | The main filled button. | String, () -> Unit, Boolean |
| AppTextButton() | A text only button, like Forgot password. | String, () -> Unit |
| AppIconButton() | A button that is only an icon, with a description for TalkBack. Filled gives it the primary colour behind it. | ImageVector, String, Boolean |
| actionButtonWidth() | The width of the main buttons, the screen width minus 240dp but never under 160dp, so they are the same size on every screen. | Dp |
| BottomActionButton() | The main button floating at the bottom of the map. When its text changes the old button drops away and the new one rises in its place. | String |
| FilterButton() | The filter icon button, filled while a filter is on. | Boolean |
| ActionButton() (Row) | A main button in a row, like Back to map and Book. It can shrink to its share of the row if two do not fit, for example in landscape. | String, Boolean |
| ActionButton() (Column) | A main button centred in a column, like Log in and Register. | String, Boolean |

### 4.90 cards.kt

The card, page title and small layout pieces shared by several screens.

| Function | What it does | Data structures |
|---|---|---|
| AppCard() | The card used everywhere. Highlighted gives it the primaryContainer colour, as on the summary once booked. In dark mode it gets a thin border, because the card is the same colour as the background. | Boolean, composable slot |
| PageTitle() | Centred page heading, like the venue name. | String |
| friendlyDate() | Turns a stored date into Today, Tomorrow, or the date as 03/12/2026 for any other day. | String |
| InfoRow() (text) | One line of a two column card, the left text on the left and the right text lined up on the right. Each side gets half the width, so rows line up. | String |
| InfoRow() (slot) | The same, but the right side can be any composable, like the editable date. | String, composable slot |
| EditableText() | Underlined text with a pencil in the primary colour, tappable as a button with a description for TalkBack, like the date on Venue Detail. | String, () -> Unit |

### 4.91 dialogs.kt

The popups and bottom sheets.

| Function | What it does | Data structures |
|---|---|---|
| ConfirmDialog() | A yes or no popup for things that cannot be undone, like cancelling a booking. Pressing outside or Back counts as no. | String, () -> Unit |
| InfoDialog() | A popup with one OK button, like Quick Book having nothing to suggest. | String, () -> Unit |
| AppSheet() | The sliding panel under every bottom sheet. In dark mode it draws a thin border inside a transparent Material sheet, because Material's sheet cannot take a border itself. | composable slot |
| AppBottomSheet() | A sheet whose content scrolls and is spaced like Venue Detail, used for Edit booking. | composable slot |

### 4.92 states.kt

Loading and empty states.

| Function | What it does | Data structures |
|---|---|---|
| LoadingScreen() | A spinner in the middle of the whole screen, for a page with nothing to show until it loads. | None |
| LoadingOrEmpty() | Drawn over a list or the map. A spinner while the list is null, the empty message when it is empty, and nothing once there are items. | List<*>?, String |

### 4.93 theme.kt

The colours for light and dark mode.

| Function | What it does | Data structures |
|---|---|---|
| AppTheme() | Gives every screen the light or dark colour set, both built from the same five colours plus a red for errors, and paints the background so screens with no Scaffold still get the right text colour. Follows the phone unless told otherwise. | Boolean, ColorScheme |

### 4.94 booking.kt

The pieces of the booking form on Venue Detail and the Edit booking sheet.

| Function | What it does | Data structures |
|---|---|---|
| PinnedButtonsScreen() | A page whose content scrolls while a row of buttons, with anything above them, stays pinned at the bottom. It scrolls, so long pages fit in landscape. | composable slots |
| SectionTitle() | A small heading above a group of controls, like Select a time. | String |
| VenueInfo() | The venue card under the name: address, sports and indoor or outdoor on the left, opening hours, distance and the tappable date on the right. Distance is left blank when the position is unknown. | Venue, Double?, String |
| BookingSummary() | What the user is about to book, pinned above the buttons: private or open with the spots, the time, the sport, the date and the address. Once booked it is highlighted and says Booked. | Venue, String, Int?, String?, Boolean, Int |
| ChipPicker() | A row of chips that wraps onto the next line, where one can be picked. Generic, so it is used for hours, sports, the theme and the language. isEnabled greys out a chip, like a taken hour. | List<T>, T? |
| SwitchRow() | Text on the left and a switch on the right, like Open game. | String, Boolean |
| NumberStepper() | Minus, the number and plus, with descriptions for TalkBack, for the open game spots. | Int, String |
| FutureDatePickerDialog() | The date picker popup with past days greyed out and the chosen date already highlighted, handing back the picked day as year first text. | SelectableDates, Long, String |
| BookingResultText() | The message for a failed booking, join, change or cancel, or nothing while there is no result or on success. | BookingResult? |

### 4.95 bookings.kt

The booking cards on My Bookings.

| Function | What it does | Data structures |
|---|---|---|
| BookingCardList() | A LazyColumn of booking cards keyed by booking ID. canEdit and canCancel decide which cards get those buttons. | List<BookingWithVenueName>?, (Booking) -> Boolean |
| BookingCard() | One booking: the venue, when, the sport, private or open with the players, and its status, with Edit and Cancel stacked on the right when they are allowed. | BookingWithVenueName, (() -> Unit)? |
| BookingStatusText() | Shows Cancelled in the error colour or Completed, and nothing for a confirmed booking. Moved never reaches a card. | BookingStatus |

### 4.96 games.kt

The cards on Open Games.

| Function | What it does | Data structures |
|---|---|---|
| OpenGameCardList() | A LazyColumn of open game cards keyed by booking ID. | List<OpenGameWithDistance>? |
| OpenGameCard() | One game: the venue and distance, when, the sport and how many spots are filled, with a Join button on the right. | OpenGameWithDistance |

### 4.97 venues.kt

The cards on View all.

| Function | What it does | Data structures |
|---|---|---|
| VenueCard() | One venue: the name, the address and distance, and its sports, with an Open venue button on the right. | VenueWithDistance |

### 4.98 map.kt

The venue markers on the map.

| Function | What it does | Data structures |
|---|---|---|
| venueAddressWithDistance() | The address with the distance after it, or only the address when the distance is unknown. Used on the marker and the View all card so both say the same. | VenueWithDistance, String |
| VenueMarkers() | One marker per venue, keyed by venue ID, with the name as its title and content description and the address and distance as its snippet. Tapping one hands its ID back. | List<VenueWithDistance>?, LatLng |

### 4.99 fields.kt

The text fields, the search bar and the filter sheet.

| Function | What it does | Data structures |
|---|---|---|
| PasswordField() | A single line field that hides what is typed. The label defaults to Password, Confirm password passes its own. | String |
| EmailField() | The email field. | String |
| UsernameField() | The username field. | String |
| SearchField() | The search box on View all, thinner than a normal field, with a clear button once something is typed. The keyboard's search key closes the keyboard, because the list already updates while typing. | String, FocusRequester |
| SearchButton() | Looks like the search box but cannot be typed in. Used on the map, where tapping it opens View all. | String |
| CompactNumberField() | A small number box with a suffix, for the km box in the filter sheet. | String |
| VenueSearchBar() | The bar along the top of the map and View all: the filter button, the search and an optional button on the right. | Boolean, composable slots |
| FieldError() | Error text under a field, only drawn when show is true. | Boolean, String |
| FieldsColumn() | The centred column the Sign In and Sign Up fields sit in. It scrolls, so the fields and the button can still be reached in landscape. | composable slot |
| FilterField() | The filter sheet: a checkbox per sport, three to a row, and the distance filter. | List<String>, Set<String>, Int |
| SportCheckbox() | One sport's checkbox, with the whole row tappable. | String, Boolean |
| DistanceFilter() | The distance slider with arrows and a km box. A typed number is kept between 1 and 25 and saved when the box loses focus, and 25 means any distance. It is greyed out with a note when there is no location. | Int, String, Boolean |

### 4.100 sports.kt

Sport names for display.

| Function | What it does | Data structures |
|---|---|---|
| sportLabel() | Turns a stored English sport name into the text for the phone's language. An unknown name shows as it is. | String |
| sportListLabel() | Translates each sport in a list and joins them with commas. | List<String>, String |

### 4.101 location.kt

The location permission and the user's position.

| Function | What it does | Data structures |
|---|---|---|
| hasLocationPermission() | True if fine or coarse location is already allowed. | Context, Boolean |
| rememberLocationPermission() | Asks for location once when the screen first opens and returns whether it is allowed. A remembered flag that survives rotation stops it asking again. Either fine or coarse is enough. | Boolean, Array<String> |
| UserLocationEffect() | Once permission is granted, reads the phone's current position once and hands it on. A null position, when the phone has no fix yet, is ignored. | LatLng |

### 4.102 language.kt

The language choice in Settings.

| Function | What it does | Data structures |
|---|---|---|
| AppLanguage (enum) | System, English and Irish, each with the language tag Android uses. An empty tag means follow the phone. | String |
| LanguagePicker() | Shows the language chips on Android 13 and later, and nothing on older phones, where the phone's own language still works. | None |
| LanguagePickerApi33() | Reads and saves the choice through Android's LocaleManager, which remembers it for the app, so no ViewModel is needed. Android then reloads the screen in the new language. English and Gaeilge are written in their own language. | LocaleManager, LocaleList |

### 4.103 settings.kt

Pieces of the Settings screen.

| Function | What it does | Data structures |
|---|---|---|
| ProfileHeader() | A small Signed in as label with the username under it, or nothing while the username is loading. | String? |
| SettingsDivider() | A thin line between two sections of Settings. | None |
