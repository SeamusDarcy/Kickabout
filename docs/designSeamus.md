# Design Document: Pitch and Court Booking App

Jonah Cran and Seamus D'Arcy, Group 24
Mobile Software Development, TU Dublin, December 2026

_Rules for this file: short sentences, plain English, no instructions on how to use the app, no large code blocks (2 to 3 line snippets only). Every function in the code gets one line in section 13._

---

## 1. Overview

_What goes here: the idea, the problem it solves and the objectives. Must match Milestone 1. Earns marks for Novelty and Added Value (10%) and Usefulness (15%)._

### 1.1 The idea

_Two or three sentences: a mobile app for booking sports pitches and courts, with a map, open games and friends._

### 1.2 The problem

_Two or three sentences: players check many websites, cannot see what is nearby, and struggle to fill a slot._

### 1.3 Objectives

_Bullet list of the five objectives from Milestone 1: Quick booking, Map, Open bookings, Friends, Alerts. One line each._

### 1.4 Why someone would keep this app

_One paragraph: the added value. Quick Book in four taps, open games to find players, rain switch, play habits card._

---

## 2. Input, Processing, Storage, Output

_What goes here: the four part model from the brief. Shows the parts work together. Earns marks for Integration and Technical Understanding (10%)._

| Aspect | How the app handles it |
|---|---|
| Input | _One or two lines: GPS, NFC, user preferences, booking and join requests, weather API._ |
| Processing | _One or two lines: ranking by distance and time, Quick Book suggestions, filters, validation._ |
| Storage | _One or two lines: Firestore for shared data, Room for offline cache and preferences._ |
| Output | _One or two lines: map markers, ranked cards, notifications, confirmations, play habits card._ |

_One sentence: how a booking flows through all four stages._

---

## 3. Minimum Requirements Coverage

_What goes here: the eight minimum requirements from the brief and how each is met. The marker checks these first._

| Requirement | How the app meets it |
|---|---|
| Navigation with shared data | _One line: Navigation Compose, IDs passed between screens (venueId, bookingId, friendId)._ |
| Local database (Room) | _One line: Room caches venues, own bookings, preferences and history._ |
| Multiple sensors | _One line: GPS for distance and ranking, NFC for adding friends (or backup sensor)._ |
| Continuous GitHub use | _One line: both members commit throughout, see section 14._ |
| Dark mode and accessibility | _One line: light and dark themes, content descriptions, scalable text, 48dp targets._ |
| State management | _One line: ViewModel and StateFlow, state survives rotation._ |
| Notifications, security, performance | _One line: local notifications, Firestore rules, cached lists._ |
| Multilanguage | _One line: English and Irish in strings.xml._ |

---

## 4. Screens and Navigation

_What goes here: why the UI is designed the way it is. Wireframes, screenshots, and reasons for layout, widget position and navigation. This is most of the Documentation mark (15%) and feeds Design and User Experience (25%). Do not describe how to operate the app._

### 4.1 Navigation flow

_Short text flow, for example: Map -> Venue Detail (venueId) -> Booking (venueId, slot) -> Confirmation. Open Bookings -> Game Detail (bookingId). Friends -> Invite (friendId) -> Booking._

_One paragraph: why a bottom navigation bar with four tabs, and why Settings sits outside it._

![Navigation diagram](images/navigation.png)

### 4.2 Map (home)

![Map wireframe](images/map-wireframe.png)
![Map screenshot](images/map-screenshot.png)

_One paragraph: why the map is the home screen, why filter chips are at the top, why the Quick Book card is at the bottom, what the marker colours mean._

### 4.3 Venue Detail

![Venue Detail wireframe](images/venue-detail-wireframe.png)
![Venue Detail screenshot](images/venue-detail-screenshot.png)

_One paragraph: why slots are a grid, why taken slots are disabled rather than hidden, why the date picker is where it is._

### 4.4 Booking

![Booking wireframe](images/booking-wireframe.png)
![Booking screenshot](images/booking-screenshot.png)

_One paragraph: why toggles for open game and invite friends, why Confirm is at the bottom within thumb reach._

### 4.5 Confirmation

![Confirmation wireframe](images/confirmation-wireframe.png)
![Confirmation screenshot](images/confirmation-screenshot.png)

_One paragraph: why a summary with weather note, why Add to Calendar, Share and Done buttons._

### 4.6 Open Bookings

![Open Bookings wireframe](images/open-bookings-wireframe.png)
![Open Bookings screenshot](images/open-bookings-screenshot.png)

_One paragraph: why cards, why sorted nearest and soonest, why the same filters as the map._

### 4.7 Game Detail

![Game Detail wireframe](images/game-detail-wireframe.png)
![Game Detail screenshot](images/game-detail-screenshot.png)

_One paragraph: why one screen serves both the host (approve and decline) and a player (request to join)._

### 4.8 My Bookings

![My Bookings wireframe](images/my-bookings-wireframe.png)
![My Bookings screenshot](images/my-bookings-screenshot.png)

_One paragraph: why two tabs (Upcoming and Past), why Cancel and Invite are on the card, where the play habits card sits and why._

### 4.9 Friends

![Friends wireframe](images/friends-wireframe.png)
![Friends screenshot](images/friends-screenshot.png)

_One paragraph: why pending requests and invites are at the top, why Add Friend is a sheet with two options._

### 4.10 Settings

![Settings wireframe](images/settings-wireframe.png)
![Settings screenshot](images/settings-screenshot.png)

_One paragraph: why preferences live here and how they power Quick Book._

### 4.11 Common design choices

_Short bullets: consistent card style, main actions within thumb reach, lists as an accessible alternative to the map, loading and empty states on every screen._

---

## 5. Data Design

_What goes here: the entities, their fields, how they connect, and where each is stored. Earns marks for Storage and Technical Understanding._

### 5.1 Entities

| Entity | Fields | Stored in |
|---|---|---|
| User | _id, username, preferred sports, preferred times, indoor or outdoor preference_ | _Firestore, cached in Room_ |
| Venue | id, name, sports (list), indoor, latitude, longitude, address, openingHour, closingHour | Firestore (seeded), cached in Room |
| Booking | id, venueId, hostId, sport, date, slotHour, status, openGame, totalSpots, filledSpots, playerIds | Firestore, own bookings cached in Room |
| JoinRequest | _id, bookingId, userId, status (Pending, Approved, Declined)_ | _Firestore_ |
| Friendship | _id, userA, userB, status (Pending, Accepted)_ | _Firestore_ |
| Invite | _id, bookingId, fromUserId, toUserId, status (Pending, Accepted, Declined)_ | _Firestore_ |

Dates are stored as text in the form 2026-12-03. This works on Android 7 (API 24), sorts in date order and is easy to query. Booking keeps its own sport because one venue can host several sports.

### 5.2 Relationships

_Short bullets: a Venue has many Bookings. A Booking has one host and many players. An open Booking has many Join Requests. Users connect through Friendships. Invites link a friend to a Booking._

### 5.3 Slots

Each venue has one opening hour and one closing hour, the same every day. Every whole hour in between is a one hour slot, stored as slotHour (19 means 19:00 to 20:00). A slot is free if no Confirmed booking exists for that venue, date and slot.

### 5.4 Why Room and Firestore together

_One paragraph: Firestore holds anything shared between users and gives live updates. Room holds an offline cache and local preferences so the app opens with no signal. The UI reads Room, Firestore keeps Room up to date. Neither alone would give both sharing and offline use._

### 5.5 Data flow

_One line: Firestore listener -> write to Room -> screens read Room through Flow._

![Data flow diagram](images/data-flow.png)

---

## 6. Processing Logic

_What goes here: each rule that turns data into value, in a few plain sentences. This is where Novelty and Integration marks come from. Each rule should be explainable in one sentence at the demo._

### 6.1 Venue ranking

_Two or three sentences: filter by sport and indoor or outdoor, sort by GPS distance, small bonus for preferred sports and slots free soon._

### 6.2 Open game ranking

_Two sentences: sort by distance then start time. Hide full and past games._

### 6.3 Quick Book suggestions

_Three sentences: combine preferences, booking history (most common venue and time) and the next free matching slot. Return the top three. Each suggestion shows its reason, for example "your usual slot, 10 minutes away"._

### 6.4 Double booking prevention

_Two sentences: block a slot already taken at that venue. Block a user holding two bookings at the same time._

### 6.5 Overfill prevention

_Two sentences: block approvals once spots are full. A Firestore transaction stops two users taking the last spot at once._

### 6.6 Weather decision

_Three sentences: the day before an outdoor booking, fetch the forecast at the venue coordinates. If rain probability is above about 60%, send an alert and find the nearest indoor venue for the same sport with a free slot at the same time. One tap moves the booking._

### 6.7 Play habits

_Two sentences: most played sport, most used venue and most common slot, calculated from booking history in Room. Shown as a card on My Bookings._

---

## 7. Sensors

_What goes here: each sensor, what it is used for, and why that use is practical and matches the app objectives. Required by the brief._

### 7.1 GPS

_Two or three sentences: used for the map, distance to venues and ranking. Requested at runtime with a reason. App still works if refused._

### 7.2 NFC

_Two or three sentences: tap two phones to swap usernames and add a friend with no accept step. Host Card Emulation on one phone, reader on the other. If NFC was replaced by the backup sensor, say so here and why._

### 7.3 Backup sensor (if used)

_Delete this subsection if NFC works. Otherwise two sentences: accelerometer shake to refresh nearby venues._

---

## 8. Notifications

_What goes here: every notification, its trigger and who gets it, plus an honest note on how they are delivered. Encouraged by the brief._

| Notification | Trigger | Who receives it |
|---|---|---|
| Booking reminder | One hour before the booking | All players |
| Join request | A user requests to join an open game | Host |
| Request decision | Host approves or declines | Requester |
| Invite | Host invites a friend | Invited friend |
| Cancellation | Host cancels a booking | All players |
| Rain warning | Day before an outdoor booking, rain likely | All players |

_One paragraph: notifications caused by another user come from a Firestore listener that raises a local notification while the app is running. Real push would need Firebase Cloud Messaging and a server. This covers every case above for the demo and we are clear about the limit._

---

## 9. Security and Privacy

_What goes here: the answers to the brief's security questions. Who can access data, are credentials protected, is sensitive data stored unnecessarily, are permissions requested properly._

### 9.1 Firestore rules

_Two or three sentences: firestore.rules is in the repository. Every read and write needs an authenticated user. A user can only write their own user document, their own join requests and bookings they host._

### 9.2 API key handling

_Two sentences: the weather key lives in local.properties, which git ignores, and reaches the app through a buildConfigField. It is never in a Kotlin file._

### 9.3 No passwords

_Two sentences: Firebase Anonymous Auth gives each user a stable ID with no password. The only personal data held is a chosen username and booking history._

### 9.4 Permissions

_Two sentences: location, NFC and notifications are requested at runtime with a clear reason. The app stays usable when any is refused._

---

## 10. Robustness

_What goes here: how the app avoids crashes and blank screens. Earns marks under Functionality and Robustness (25%)._

### 10.1 Loading, empty and error states

| Screen | States handled |
|---|---|
| Map | _Location refused, location unavailable, no venues nearby_ |
| Venue Detail | _No free slots on the chosen date_ |
| Open Bookings | _No open games nearby, none matching filters_ |
| My Bookings | _No upcoming bookings, no past bookings_ |
| Friends | _No friends yet, no pending requests or invites_ |
| Booking | _Slot taken while deciding, no network on confirm_ |

_One line: every screen shows a progress indicator while loading._

### 10.2 Weather API unavailable

_Two sentences: if the forecast call fails, the booking still succeeds and the rain check is skipped. The weather note is simply absent._

### 10.3 Offline

_Two sentences: screens read from Room so the app opens with cached venues and bookings with no signal. Actions that need the network show a snackbar._

### 10.4 Rotation

_Two sentences: state lives in ViewModels so nothing is lost on rotation. Every screen was checked in landscape._

### 10.5 Input validation

_Two or three sentences: what is validated on Booking (slot still free, no clash) and on Settings and Add Friend (username rules), and how the user corrects it._

---

## 11. Performance

_What goes here: the measures taken and one sentence on why each helps. Encouraged by the brief._

- _Stable keys in every LazyColumn and LazyRow so Compose reuses rows._
- _Firestore listeners are removed when a screen leaves composition._
- _Room queries select only needed columns, and all database work runs off the main thread through coroutines and Flow._

---

## 12. Dark Mode, Accessibility and Languages

_What goes here: how the required dark mode, accessibility and multilanguage support are done._

### 12.1 Dark mode

_Two sentences: a Material theme with light and dark colour sets, following the system setting, with a manual override in Settings._

![Dark mode screenshot](images/dark-mode-screenshot.png)

### 12.2 Accessibility

_Short bullets: content descriptions on icons and markers, scalable text, 48dp touch targets, lists as an alternative to the map for TalkBack users, colour is never the only signal (marker colours also have labels)._

### 12.3 Languages

_Two sentences: all text is in strings.xml. English is the default, Irish is in values-ga._

![Irish language screenshot](images/irish-screenshot.png)

---

## 13. Code Documentation

_What goes here: a high level description of every method in the Kotlin code and the data structures used. Required by the brief. One subsection per file, one line per function. No code pasted._

_Add a subsection each time a file is finished. Format: a heading with the file name, one line on what the file is for, then a table with the columns Function, What it does, Data structures. Files with no functions get the one line only._

_Suggested order: data classes, Room (database, DAOs), Firestore repository, auth, ViewModels, screens, navigation, notifications, weather, util._

### 13.1 Venue.kt

Data class for one pitch or court, and the Room entity for the venues table. Fields are listed in section 5.1. It has no functions.

### 13.2 Booking.kt

Data class for one booking, including the optional open game fields. Fields are listed in section 5.1. It has no functions.

### 13.3 BookingStatus.kt

Enum with three values: CONFIRMED, CANCELLED and COMPLETED. Used by Booking.status.

---

## 14. Version Control and Roles

_What goes here: proof of continuous GitHub use by both members, and who built what. A project with few commits is not marked._

### 14.1 Roles

_Short bullets. Seamus: Room, Firestore, auth, booking validation, ranking, Quick Book, weather API, Firestore rules, play habits logic. Jonah: screens, map, navigation, theme, accessibility, NFC, wireframes, empty and error composables. Both: testing, notifications, documentation._

### 14.2 Branches and commits

_Two or three sentences: feature branches merged to main, small frequent commits from the first week, both members committing throughout. Include the commit count per member at submission._

![Commit history screenshot](images/commits.png)

---

## 15. Limitations and Out of Scope

_What goes here: what was left out on purpose and why. Shows technical understanding and gives honest answers for the demo._

- _AI features: left out because the brief warns against AI for its own sake. Ranking and suggestion logic gives the added value without a model or an extra key._
- _Firebase Cloud Messaging: real push needs a server. A Firestore listener with local notifications covers every case while the app is running._
- _Password accounts: login earns no marks. Anonymous auth already gives a stable ID._
- _Anything dropped from the plan during the build: add it here with one line on why._